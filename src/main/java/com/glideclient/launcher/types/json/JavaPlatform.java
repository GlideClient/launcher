package com.glideclient.launcher.types.json;

import com.fasterxml.jackson.annotation.JsonProperty;

public record JavaPlatform(@JsonProperty("zulu-8") Download zulu_8) {
    public Download forComponent(String component) {
        // if we ever have more java components, add them here
        return switch (component) {
            case "zulu-8" -> zulu_8;
            default -> null;
        };
    }
}
