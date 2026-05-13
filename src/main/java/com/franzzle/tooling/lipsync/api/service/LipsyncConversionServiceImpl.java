package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.service.model.ProgressLine;
import com.franzzle.tooling.lipsync.api.service.model.ConversionEvent;
import com.franzzle.tooling.lipsync.api.service.model.RhubarbDTO;
import com.franzzle.tooling.lipsync.api.util.ProgressLineParser;
import com.franzzle.tooling.lipsync.api.validator.ValidUuid;
import io.smallrye.mutiny.subscription.Cancellable;
import io.vertx.mutiny.core.eventbus.EventBus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.executable.ValidateOnExecution;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@ValidateOnExecution
public class LipsyncConversionServiceImpl implements LipsyncConversionService {
    @Inject
    RhubarbService rhubarbService;

    @Inject
    ProgressLineParser progressLineParser;

    @ConfigProperty(name = "wav.storage.dir", defaultValue = "${java.io.tmpdir}/wavStorageDir")
    String wavInputDir;

    @ConfigProperty(name = "lipsync.storage.dir", defaultValue = "${java.io.tmpdir}/jsonStorageDir")
    String jsonOutputDir;

    @Inject
    EventBus eventBus;

    @Override
    public void convert(@ValidUuid String uuid) {
        final RhubarbDTO rhubarbDTO = new RhubarbDTO();
        rhubarbDTO.setSourceUuid(uuid);
        rhubarbDTO.setSourceInputPath(wavInputDir);
        rhubarbDTO.setDestinationOuputPath(jsonOutputDir);

        final Cancellable cancellable = this.rhubarbService.wavTolipSync(rhubarbDTO).subscribe().with(
                progressStatusLine -> {
                    System.out.println(progressStatusLine);
                    final ProgressLine progressLine = progressLineParser.parse(progressStatusLine);
                    if ("progress".equals(progressLine.getType()) && progressLine.getValue() != null) {
                        eventBus.publish(ConversionEventAddresses.CONVERSION_EVENTS,
                                ConversionEvent.progress(uuid, progressLine.getValue().toString()));
                    }
                    if ("success".equals(progressLine.getType())) {
                        eventBus.publish(ConversionEventAddresses.CONVERSION_EVENTS,
                                ConversionEvent.progress(uuid, "1.0"));
                    }

                },
                throwable -> {
                    eventBus.publish(ConversionEventAddresses.CONVERSION_EVENTS, ConversionEvent.failed(uuid, throwable));
                },
                () -> {
                    eventBus.publish(ConversionEventAddresses.CONVERSION_EVENTS, ConversionEvent.completed(uuid));
                });
        if (cancellable == null) {
            throw new IllegalStateException("Unable to subscribe to Rhubarb process");
        }
    }

}
