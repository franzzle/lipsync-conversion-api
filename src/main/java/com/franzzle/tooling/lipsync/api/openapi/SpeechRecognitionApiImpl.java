package com.franzzle.tooling.lipsync.api.openapi;

import com.franzzle.tooling.lipsync.api.client.SpeechRecognitionClient;
import com.franzzle.tooling.lipsync.api.service.ConvertedService;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/asr")
@ApplicationScoped
@Tag(name = "transcribing", description = "Handles transcribing")
public class SpeechRecognitionApiImpl {
    @Inject
    ConvertedService convertedService;

    @Inject
    @RestClient
    SpeechRecognitionClient speechRecognitionClient;

    @POST
    @Path("/transcribe/{uuid}")
    @Operation(summary = "Transcribe")
    public Uni<Response> transcribeAudio(@PathParam("uuid") String uuid) {
        return speechRecognitionClient.transcribe(
                    convertedService.getResultingWavInput(String.format("%s.wav", uuid)).toFile(),
                    "transcribe",
                    "en",
                    true,
                    "txt"
            )
            .onItem().transform(response -> Response.ok(response).build())
            .onFailure().recoverWithItem(() -> Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error processing the request.")
                    .build());
    }
}
