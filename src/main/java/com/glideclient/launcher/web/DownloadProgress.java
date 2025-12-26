package com.glideclient.launcher.web;

import java.util.function.LongConsumer;

public record DownloadProgress(String message, long downloaded, long total) {
}
