package com.franzzle.tooling.lipsync.api.openapi;

import com.franzzle.tooling.lipsync.api.sink.SinkWrapperRegistry;
import com.franzzle.tooling.lipsync.api.service.SinkWrapper;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestStreamElementType;

@Path("/conversion")
@ApplicationScoped
@Tag(name = "conversion-events", description = "Handles conversion events to track progress")
public class ConversionEventsApiImpl {
    @Inject
    SinkWrapperRegistry sinkWrapperRegistry;

    @GET
    @Path("/{uuid}/events")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.TEXT_PLAIN)
    @Operation(summary = "Handles text events indicating the status of the lipsync conversion")
    public Multi<String> getEventsAsTheyHappen(@PathParam("uuid") String uuid) {
        final SinkWrapper sink = sinkWrapperRegistry.getOrCreateSink(uuid);
        return sink.asMulti();
    }
}
