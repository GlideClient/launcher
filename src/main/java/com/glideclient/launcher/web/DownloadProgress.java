package com.glideclient.launcher.web;

public record DownloadProgress(String message, long downloaded, long total) {
}
