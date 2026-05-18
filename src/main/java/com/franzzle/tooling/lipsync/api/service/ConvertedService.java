package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.model.Convertables;

import java.nio.file.Path;

public interface ConvertedService {
    Convertables listConverted();

    Path getResultingLipSyncOutput(String uuid);

    Path getResultingWavInput(String uuid);

    void deleteResourcesForUuid(String uuid);

    void deleteLipSyncOutputForUuid(String uuid);

}
