package com.franzzle.tooling.lipsync.api.service.model;

public record ConversionEvent(String uuid, ConversionEventType type, String value, String message) {
    public static ConversionEvent progress(String uuid, String value) {
        return new ConversionEvent(uuid, ConversionEventType.PROGRESS, value, null);
    }

    public static ConversionEvent completed(String uuid) {
        return new ConversionEvent(uuid, ConversionEventType.COMPLETED, null, null);
    }

    public static ConversionEvent failed(String uuid, Throwable throwable) {
        return new ConversionEvent(uuid, ConversionEventType.FAILED, null, throwable.getMessage());
    }
}
