package com.mq.indexreport.service;


import com.mq.indexreport.model.ClientProduct;
import com.mq.indexreport.model.Event;
import com.mq.indexreport.repository.ClientRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class ErrorMetricsService {

    private final ClientRepository repository;
    private final MeterRegistry meterRegistry;
    private final Map<String, Counter> counterCache = new ConcurrentHashMap<>();

    public void incrementError(Event event) {
        List<ClientProduct> clientIdList = repository.findByProductId(event.getProductId());

        for (ClientProduct clientProduct : clientIdList) {
            String key = String.join(":",
                    clientProduct.getClientId().toString(),
                    event.getProductId(),
                    event.getIndexId().toString(),
                    event.getErrorType(),
                    event.getCronStep()
            );

            Counter counter = counterCache.computeIfAbsent(key, k ->
                    Counter.builder("index_error_count")
                            .tags(
                                    "clientId", clientProduct.getClientId().toString(),
                                    "productId", event.getProductId(),
                                    "indexId", event.getIndexId().toString(),
                                    "errorType", event.getErrorType()
                            )
                            .description("Tracks number of index errors by client, product, index and type")
                            .register(meterRegistry)
            );

            counter.increment();
        }
    }


}
