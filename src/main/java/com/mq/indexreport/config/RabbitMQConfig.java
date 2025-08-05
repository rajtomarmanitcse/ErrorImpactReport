package com.mq.indexreport.config;

import com.mq.indexreport.model.Event;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    public static final String DLQ_QUEUE = "error.main.queue.dlq";
    public static final String DLQ_EXCHANGE = "error.main.exchange.dlq";
    public static final String ROUTING_KEY = "error.routing.key.dlq";
    @Value("${rabbitmq.queue.name.first}")
    private String errorQueueName;
    @Value("${rabbitmq.queue.name.second}")
    private String successQueueName;
    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;
    @Value("${rabbitmq.routing.errorkey}")
    private String errorRoutingKey;
    @Value("${rabbitmq.routing.successkey}")
    private String successRoutingKey;

    @Bean
    public DirectExchange dlqExchange() {
        return new DirectExchange(DLQ_EXCHANGE, true, false);
    }

    @Bean
    public Queue dlqQueue() {
        return new Queue(DLQ_QUEUE, true, false, false);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlqQueue())
                .to(dlqExchange())
                .with(ROUTING_KEY);
    }

    @Bean
    public Queue errorQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", DLQ_EXCHANGE);
        args.put("x-dead-letter-routing-key", ROUTING_KEY);
        return new Queue(errorQueueName, true, false, false, args);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Binding Binding(Queue errorQueue, TopicExchange exchange) {
        return BindingBuilder.bind(errorQueue).to(exchange).with(errorRoutingKey);
    }

    @Bean
    public Queue successQueue() {
        return new Queue(successQueueName, true);
    }

    @Bean
    public Binding successBinding(Queue successQueue, TopicExchange exchange) {
        return BindingBuilder.bind(successQueue).to(exchange).with(successRoutingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        Map<String, Class<?>> typeMapper = new HashMap<>();
        typeMapper.put("com.mq.producer.model.Event", Event.class);  // map producer's type to your class
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setIdClassMapping(typeMapper);
        converter.setClassMapper(classMapper);
        return converter;
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
