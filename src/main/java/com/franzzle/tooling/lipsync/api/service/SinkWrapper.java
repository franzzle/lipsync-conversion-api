package com.franzzle.tooling.lipsync.api.service;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.subscription.MultiEmitter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SinkWrapper {
    private final List<MultiEmitter<? super String>> emitters = new CopyOnWriteArrayList<>();

    public SinkWrapper(String uuid) {
        // state is keyed externally; the wrapper only manages active subscribers
    }

    public Multi<String> asMulti() {
        return Multi.createFrom().emitter(emitter -> {
            emitters.add(emitter);
            emitter.onTermination(() -> emitters.remove(emitter));
        });
    }

    public void emit(String value) {
        emitters.forEach(emitter -> emitter.emit(value));
    }

    public void fail(Throwable throwable) {
        emitters.forEach(emitter -> emitter.fail(throwable));
        emitters.clear();
    }

    public void complete() {
        emitters.forEach(MultiEmitter::complete);
        emitters.clear();
    }
}
