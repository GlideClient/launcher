package com.glideclient.launcher.types.json.mojang;

public record Artifact(
        String path,
        String sha1,
        long size,
        String url
) {}
