package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.sink.SinkWrapperRegistry;
import com.franzzle.tooling.lipsync.api.service.model.ConversionEvent;
import io.quarkus.vertx.ConsumeEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ConversionEventHandler {
    @Inject
    SinkWrapperRegistry sinkWrapperRegistry;

    @ConsumeEvent(ConversionEventAddresses.CONVERSION_EVENTS)
    public void handle(ConversionEvent event) {
        final SinkWrapper sink = sinkWrapperRegistry.getOrCreateSink(event.uuid());
        switch (event.type()) {
            case PROGRESS -> sink.emit(event.value());
            case COMPLETED -> {
                sink.complete();
                sinkWrapperRegistry.removeSink(event.uuid());
            }
            case FAILED -> {
                sink.fail(new RuntimeException(event.message()));
                sinkWrapperRegistry.removeSink(event.uuid());
            }
        }
    }
}
