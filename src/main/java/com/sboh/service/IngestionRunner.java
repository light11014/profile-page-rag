package com.sboh.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class IngestionRunner implements ApplicationRunner {

    private final IngestionService ingestionService;

    @Value("${ingestion.enabled:false}")
    private boolean ingestionEnabled;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!ingestionEnabled) {
            System.out.println("Ingestion 비활성화. 스킵");
            return;
        }
        ingestionService.ingest();
    }
}