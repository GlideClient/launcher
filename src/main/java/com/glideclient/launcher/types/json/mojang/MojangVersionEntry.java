package com.glideclient.launcher.types.json.mojang;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MojangVersionEntry(
        String id,
        String type,
        String url,
        String time,
        String releaseTime,
        String sha1,
        int complianceLevel
) {}
