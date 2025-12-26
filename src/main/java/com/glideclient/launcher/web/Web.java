package com.glideclient.launcher.web;

import com.glideclient.launcher.util.Json;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.function.LongConsumer;

public class Web {

    public static <T> T fetchJson(String url, Class<T> clazz) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("fetchJson called with null/blank url");
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("User-Agent", "GlideLauncher/1.0")
                    .GET()
                    .build();

            HttpResponse<InputStream> response =
                    client.send(request, HttpResponse.BodyHandlers.ofInputStream());

            try (InputStream in = response.body()) {
                return Json.getMapper().readValue(in, clazz);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch JSON from " + url, e);
        }
    }

    public static CompletableFuture<Void> downloadAsync(
            URI uri,
            Path target,
            LongConsumer progressCallback
    ) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(uri).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                .thenAccept(response -> {
                    try {
                        Files.createDirectories(target.getParent());

                        try (InputStream in = response.body();
                             OutputStream out = Files.newOutputStream(target)) {

                            byte[] buffer = new byte[8192];
                            long downloaded = 0;
                            int read;

                            while ((read = in.read(buffer)) != -1) {
                                out.write(buffer, 0, read);
                                downloaded += read;
                                progressCallback.accept(downloaded);
                            }
                        }
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
    }
}
