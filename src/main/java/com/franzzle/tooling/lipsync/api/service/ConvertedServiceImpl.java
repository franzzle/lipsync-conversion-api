package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.model.Convertable;
import com.franzzle.tooling.lipsync.api.model.Convertables;
import com.franzzle.tooling.lipsync.api.util.FileUtilities;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class ConvertedServiceImpl implements ConvertedService {
    @ConfigProperty(name = "lipsync.storage.dir", defaultValue = "${java.io.tmpdir}/jsonStorageDir")
    String jsonOutputDir;

    @ConfigProperty(name = "wav.storage.dir", defaultValue = "${java.io.tmpdir}/wavStorageDir")
    String wavInputDir;


    @Inject
    FileUtilities fileUtilities;

    @Override
    public Convertables listConverted() {
        final File jsonStorageDir = new File(jsonOutputDir);
        if(!jsonStorageDir.exists()) {
            jsonStorageDir.mkdirs();
        }

        final List<String> filenames =
                Arrays.stream(Objects.requireNonNull(jsonStorageDir
                                .list((dir, name) -> name.endsWith("json"))))
                        .collect(Collectors.toList());


        final Convertables convertables = new Convertables();
        convertables.setConvertables(new ArrayList<>());

        for (String uuidFileName : filenames) {
            final String uuidFromFile = fileUtilities.getFileNameWithoutExtension(uuidFileName);
            Convertable convertable = new Convertable(uuidFromFile);
            convertables.getConvertables().add(convertable);
        }
        return convertables;
    }

    @Override
    public Path getResultingLipSyncOutput(String uuid) {
        return new File(new File(jsonOutputDir), uuid).toPath();
    }


    @Override
    public Path getResultingWavInput(String uuid) {
        return new File(new File(wavInputDir), uuid).toPath();
    }

    @Override
    public void deleteResourcesForUuid(String uuid) {
        deleteLipSyncOutputForUuid(uuid);
        final File wavFile = new File(wavInputDir, String.format("%s.wav", uuid));
        if(wavFile.exists()){
            wavFile.delete();
        }
    }

    @Override
    public void deleteLipSyncOutputForUuid(String uuid) {
        final File jsonFile = new File(new File(jsonOutputDir), String.format("%s.json", uuid));
        if(jsonFile.exists()){
            jsonFile.delete();
        }
    }
}
