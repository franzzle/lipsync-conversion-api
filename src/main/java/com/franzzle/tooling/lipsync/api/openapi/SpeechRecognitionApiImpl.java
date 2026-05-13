package com.franzzle.tooling.lipsync.api.openapi;

import com.franzzle.tooling.lipsync.api.client.SpeechRecognitionClient;
import com.franzzle.tooling.lipsync.api.service.ConvertedService;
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
    public Response transcribeAudio(@PathParam("uuid") String uuid) {
        try {
            String response = speechRecognitionClient.transcribe(
                    convertedService.getResultingWavInput(String.format("%s.wav", uuid)).toFile(),
                    "transcribe",
                    "en",
                    true,
                    "txt"
            );
            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error processing the request.")
                    .build();
        }
    }
}
