package com.mq.indexreport.consumer;


import com.mq.indexreport.model.ErrorEvent;
import com.mq.indexreport.model.Event;
import com.mq.indexreport.repository.ErrorRepository;
import com.mq.indexreport.service.ErrorMetricsService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ErrorListener {

    private final ErrorRepository repository;

    private final ErrorMetricsService metricsService;

    @RabbitListener(queues = {"${rabbitmq.queue.name.first}"}, ackMode = "MANUAL")
    public void consume(Event event, Channel channel, Message message) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            if(event == null){
                log.error("Received null event, skipping message with deliveryTag={}", deliveryTag);
                channel.basicAck(deliveryTag, false);
                return;
            }

            ErrorEvent errorEvent = new ErrorEvent();
            errorEvent.setProductId(event.getProductId());
            errorEvent.setErrorType(event.getErrorType());
            errorEvent.setCronStep(event.getCronStep());
            errorEvent.setIndexId(event.getIndexId());
            errorEvent.setMessage(event.getMessage());
            errorEvent.setTimestamp(event.getTimestamp());

            repository.save(errorEvent);
//            xlsx report creation
//            throw new IOException("Simulated error for testing purposes"); // Simulate an error for testing dlq
            metricsService.incrementError(event);
            channel.basicAck(deliveryTag, false);
            log.info("Successfully processed error event with deliveryTag={}", deliveryTag);
        }catch (Exception ex){
            log.error("Error processing message with deliveryTag={}: {}", deliveryTag, ex.getMessage());
            try {
                if (channel.isOpen()) {
                    log.info("Error processing message with deliveryTag={}. Nacking the message to requeue.", deliveryTag);
                    channel.basicNack(deliveryTag, false, false); // requeue the message
                }
            } catch (Exception nackEx) {
                log.error("Failed to nack message with deliveryTag={}: {}", deliveryTag, nackEx.getMessage(), nackEx);
            }
        }
    }
}
