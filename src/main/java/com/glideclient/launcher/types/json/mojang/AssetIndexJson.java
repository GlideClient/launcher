package com.glideclient.launcher.types.json.mojang;

public record AssetIndexJson(
        String id,
        String sha1,
        long size,
        long totalSize,
        String url
) {}
