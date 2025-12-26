package com.glideclient.launcher.types.json.mojang;

public record LoggingFile(
        String id,
        String sha1,
        long size,
        String url
) {}
