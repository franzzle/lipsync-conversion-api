package com.franzzle.tooling.lipsync.api.openapi;

import com.franzzle.tooling.lipsync.api.error.ApiException;
import com.franzzle.tooling.lipsync.api.error.UuidConversionException;
import com.franzzle.tooling.lipsync.api.model.Convertable;
import com.franzzle.tooling.lipsync.api.model.Convertables;
import com.franzzle.tooling.lipsync.api.service.ConvertedService;
import com.franzzle.tooling.lipsync.api.service.ConversionEventAddresses;
import com.franzzle.tooling.lipsync.api.sink.SinkWrapperRegistry;
import com.franzzle.tooling.lipsync.api.util.FileUtilities;
import com.franzzle.tooling.lipsync.api.validator.ValidUuid;
import io.smallrye.common.annotation.Blocking;
import io.vertx.mutiny.core.eventbus.EventBus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Path("/conversion")
@ApplicationScoped
@Tag(name = "convertable", description = "File upload and management")
@Produces(MediaType.APPLICATION_JSON)
public class ConvertableApiImpl {

    @ConfigProperty(name = "wav.storage.dir", defaultValue = "${java.io.tmpdir}/wavStorageDir")
    String storageDir;

    @Inject
    FileUtilities fileUtilities;

    @Inject
    SinkWrapperRegistry sinkWrapperRegistry;

    @Inject
    ConvertedService convertedService;

    @Inject
    EventBus eventBus;

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Upload a .wav file")
    @Blocking
    public Convertable postFile(@RestForm("file") FileUpload fileUpload,
                                @RestForm("uuid") String uuid) throws IOException {
        return storeUploadedFile(fileUpload, resolveUuid(uuid));
    }

    @POST
    @Path("/{uuid}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Upload a .wav file for an existing UUID")
    @Blocking
    public Convertable postFileWithUuid(@RestForm("file") FileUpload fileUpload,
                                        @Valid @ValidUuid @PathParam("uuid") String uuid) throws IOException {
        return storeUploadedFile(fileUpload, uuid);
    }

    private Convertable storeUploadedFile(FileUpload fileUpload, String uuid) throws IOException {
        final File wavStorageDir = getWavStorageDir();
        final var dest = new File(wavStorageDir, String.format("%s.wav", uuid)).toPath();
        final var temporaryUpload = Files.createTempFile(wavStorageDir.toPath(), uuid, ".wav");
        try {
            Files.copy(fileUpload.uploadedFile(), temporaryUpload, StandardCopyOption.REPLACE_EXISTING);
            convertedService.deleteLipSyncOutputForUuid(uuid);
            Files.move(temporaryUpload, dest, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryUpload);
        }
        return new Convertable(uuid);
    }

    private static String resolveUuid(String uuid) {
        if (uuid == null || uuid.isBlank()) {
            return UUID.randomUUID().toString().toUpperCase();
        }

        checkIfUuidIsGenuine(uuid);
        return uuid;
    }

    private File getWavStorageDir() {
        final File wavStorageDir = new File(storageDir);
        if(!wavStorageDir.exists()) {
            boolean mkdirs = wavStorageDir.mkdirs();
            if(!mkdirs){
                System.out.println(String.format("Could not create directory %s", wavStorageDir.getAbsolutePath()));
            }
        }
        return wavStorageDir;
    }


    @DELETE
    @Path("/{uuid}")
    @Operation(summary = "Remove lipsync artifacts, wav and json")
    @Blocking
    public void deleteLipsyncArtifacts(@Valid @ValidUuid @PathParam("uuid") String uuid) {
        convertedService.deleteResourcesForUuid(uuid);
    }


    @PUT
    @Path("/{uuid}")
    @Operation(summary = "Start the conversion")
    public Convertable putConversion(@Valid @ValidUuid @PathParam("uuid") String uuid) {
        checkIfFileExists(uuid);
        sinkWrapperRegistry.getOrCreateSink(uuid);
        eventBus.send(ConversionEventAddresses.CONVERSION_START, uuid);

        return new Convertable(uuid);
    }

    private static void checkIfUuidIsGenuine(String uuid) {
        if (!isUUID(uuid)) {
            throw new UuidConversionException(String.format("%s is not a valid UUID and this conversion cannot start", uuid));
        }
    }

    private void checkIfFileExists(String uuid) {
        final String uuidFileNameFormatted = getUuidFileNameFormatted(uuid);
        final File wavFile = new File(storageDir, uuidFileNameFormatted);
        if (!wavFile.exists()) {
            throw new ApiException(String.format("%s is not existent on the filesystem", uuidFileNameFormatted));
        }
    }

    public static boolean isUUID(String input) {
        try {
            UUID.fromString(input);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @GET
    @Operation(summary = "Get a list of convertables")
    @Blocking
    public Convertables list() {
        return getConvertables();
    }

    private Convertables getConvertables() {
        final File wavStorageDir = new File(storageDir);
        if(!wavStorageDir.exists()){
            final Convertables convertables = new Convertables();
            convertables.setConvertables(new ArrayList<>());
            return convertables;
        }

        final List<String> filenames =
                Arrays.stream(Objects.requireNonNull(wavStorageDir
                                .list((dir, name) -> name.endsWith("wav")))).collect(Collectors.toList());

        final Convertables convertables = new Convertables();
        convertables.setConvertables(new ArrayList<>());

        for (String uuidFileName : filenames) {
            final String uuidFromFile = fileUtilities.getFileNameWithoutExtension(uuidFileName);
            Convertable convertable = new Convertable(uuidFromFile);
            convertables.getConvertables().add(convertable);
        }
        return convertables;
    }

    private static String getUuidFileNameFormatted(String filename) {
        return String.format("%s.wav", filename);
    }
}
