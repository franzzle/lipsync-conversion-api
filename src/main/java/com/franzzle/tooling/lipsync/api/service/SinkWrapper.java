package com.franzzle.tooling.lipsync.api.service;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;

public class SinkWrapper {
    private final BroadcastProcessor<String> processor = BroadcastProcessor.create();

    public SinkWrapper(String uuid) {
        // state is keyed externally; the wrapper only manages active subscribers
    }

    public Multi<String> asMulti() {
        return processor;
    }

    public void emit(String value) {
        processor.onNext(value);
    }

    public void fail(Throwable throwable) {
        processor.onError(throwable);
    }

    public void complete() {
        processor.onComplete();
    }
}
