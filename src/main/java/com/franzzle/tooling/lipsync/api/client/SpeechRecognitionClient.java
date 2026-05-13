package com.franzzle.tooling.lipsync.api.client;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestForm;

import java.io.File;

@Path("/")
@RegisterRestClient(configKey = "speech-recognition-api")
public interface SpeechRecognitionClient {

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_PLAIN)
    Uni<String> transcribe(@RestForm("audio_file") File audioFile,
                           @QueryParam("task") String task,
                           @QueryParam("language") String language,
                           @QueryParam("encode") boolean encode,
                           @QueryParam("output") String output);
}
