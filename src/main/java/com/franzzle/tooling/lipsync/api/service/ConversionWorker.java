package com.franzzle.tooling.lipsync.api.service;

import io.quarkus.vertx.ConsumeEvent;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ConversionWorker {
    @Inject
    LipsyncConversionService lipsyncConversionService;

    @ConsumeEvent(value = ConversionEventAddresses.CONVERSION_START, blocking = true)
    @Blocking
    public void convert(String uuid) {
        lipsyncConversionService.convert(uuid);
    }
}
