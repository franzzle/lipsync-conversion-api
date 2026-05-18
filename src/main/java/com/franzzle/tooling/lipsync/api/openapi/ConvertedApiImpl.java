package com.franzzle.tooling.lipsync.api.openapi;

import com.franzzle.tooling.lipsync.api.model.Convertables;
import com.franzzle.tooling.lipsync.api.service.ConvertedService;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.io.IOException;
import java.nio.file.Files;

@Path("/converted")
@ApplicationScoped
@Tag(name = "converted", description = "API to handle and manage results of the converted resources")
@Produces(MediaType.APPLICATION_JSON)
public class ConvertedApiImpl {
    @Inject
    ConvertedService convertedService;

    @GET
    @Operation(summary = "Get a list of converted")
    @Blocking
    public Convertables listConverted() {
        return convertedService.listConverted();
    }

    @GET
    @Path("/lipsync/{uuidFilename:.+}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Download Lipsync File")
    @Blocking
    public Response downloadLipsyncFile(@PathParam("uuidFilename") String uuidFilename) throws IOException {
        return getResourceLipsyncResponseEntity(uuidFilename);
    }

    @GET
    @Path("/wav/{uuidFilename:.+}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @Operation(summary = "Download WAV File")
    @Blocking
    public Response downloadWavsyncFile(@PathParam("uuidFilename") String uuidFilename) throws IOException {
        return getResourceWaveFileResponseEntity(uuidFilename);
    }

    @DELETE
    @Path("/{uuid}")
    @Operation(summary = "Remove WAV and json File")
    @Blocking
    public void delete(@PathParam("uuid") String uuid) {
        convertedService.deleteResourcesForUuid(uuid);
    }

    private Response getResourceLipsyncResponseEntity(String uuidFilename) throws IOException {
        final var lipsyncOutput = convertedService.getResultingLipSyncOutput(uuidFilename);
        if (Files.notExists(lipsyncOutput)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(Files.readAllBytes(lipsyncOutput))
                .type(MediaType.APPLICATION_JSON)
                .header("Content-Disposition", String.format("attachment; filename=%s", uuidFilename))
                .build();
    }

    private Response getResourceWaveFileResponseEntity(String uuidFilename) throws IOException {
        final var wavInput = convertedService.getResultingWavInput(uuidFilename);
        if (Files.notExists(wavInput)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(Files.readAllBytes(wavInput))
                .type(MediaType.APPLICATION_OCTET_STREAM)
                .header("Content-Disposition", String.format("attachment; filename=%s", uuidFilename))
                .build();
    }
}
