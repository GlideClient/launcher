package com.glideclient.launcher.types.json.mojang;

public record DownloadInfo(
        String sha1,
        long size,
        String url
) {}
