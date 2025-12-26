package com.glideclient.launcher.types.json;

public record DownloadNamed(String name, String url, String sha256, long size) {
}
