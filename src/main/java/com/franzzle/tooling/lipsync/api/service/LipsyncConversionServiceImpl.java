package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.service.model.ProgressLine;
import com.franzzle.tooling.lipsync.api.service.model.RhubarbDTO;
import com.franzzle.tooling.lipsync.api.sink.SinkWrapperRegistry;
import com.franzzle.tooling.lipsync.api.util.ProgressLineParser;
import com.franzzle.tooling.lipsync.api.validator.ValidUuid;
import io.smallrye.mutiny.subscription.Cancellable;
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

    @Inject
    SinkWrapperRegistry sinkWrapperRegistry;

    @ConfigProperty(name = "wav.storage.dir", defaultValue = "${java.io.tmpdir}/wavStorageDir")
    String wavInputDir;

    @ConfigProperty(name = "lipsync.storage.dir", defaultValue = "${java.io.tmpdir}/jsonStorageDir")
    String jsonOutputDir;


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
                        sinkWrapperRegistry.getOrCreateSink(uuid).emit(progressLine.getValue().toString());
                    }
                    if ("success".equals(progressLine.getType())) {
                        sinkWrapperRegistry.getOrCreateSink(uuid).emit("1.0");
                    }

                },
                throwable -> {
                    sinkWrapperRegistry.getOrCreateSink(uuid).fail(throwable);
                    sinkWrapperRegistry.removeSink(uuid);
                },
                () -> {
                    sinkWrapperRegistry.getOrCreateSink(uuid).complete();
                    sinkWrapperRegistry.removeSink(uuid);
                });
        if (cancellable == null) {
            throw new IllegalStateException("Unable to subscribe to Rhubarb process");
        }
    }

}
