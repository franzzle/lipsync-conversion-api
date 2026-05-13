package com.franzzle.tooling.lipsync.api.sink;

import com.franzzle.tooling.lipsync.api.service.SinkWrapper;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class SinkWrapperRegistryImpl implements SinkWrapperRegistry {
    private final Map<String, SinkWrapper> sinkWrapperRegistry = new ConcurrentHashMap<>();

    @Override
    public SinkWrapper addSink(String uuid){
        final SinkWrapper sinkWrapper = new SinkWrapper(uuid);
        sinkWrapperRegistry.put(uuid, sinkWrapper);
        return sinkWrapper;
    }

    @Override
    public SinkWrapper getOrCreateSink(String uuid) {
        return sinkWrapperRegistry.computeIfAbsent(uuid, SinkWrapper::new);
    }

    @Override
    public SinkWrapper getSink(String uuid){
        return sinkWrapperRegistry.get(uuid);
    }

    @Override
    public void removeSink(String uuid) {
        if(sinkWrapperRegistry.containsKey(uuid)){
            sinkWrapperRegistry.remove(uuid);
        }
    }
}
