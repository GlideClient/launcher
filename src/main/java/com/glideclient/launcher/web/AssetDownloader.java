package com.glideclient.launcher.web;

import com.glideclient.launcher.files.Files;
import com.glideclient.launcher.game.Launcher;
import com.glideclient.launcher.types.json.mojang.AssetIndex;
import com.glideclient.launcher.web.Web;

import java.net.URI;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class AssetDownloader {

    private static final String BASE_URL =
            "https://resources.download.minecraft.net/";

    public static CompletableFuture<Void> downloadAssets(
            AssetIndex index
    ) {
        List<CompletableFuture<Void>> tasks = new ArrayList<>();

        int total = index.objects().size();
        int[] done = {0};

        for (var entry : index.objects().values()) {
            String hash = entry.hash();
            String prefix = hash.substring(0, 2);

            Path target = Files.ASSETS_DIR.toPath()
                    .resolve("objects")
                    .resolve(prefix)
                    .resolve(hash);

            if (java.nio.file.Files.exists(target)) {
                done[0]++;
                continue;
            }

            String url = BASE_URL + prefix + "/" + hash;

            tasks.add(
                    Web.downloadAsync(
                            URI.create(url),
                            target,
                            l -> Launcher.getInstance().reportProgress(
                                    "Downloading assets",
                                    done[0],
                                    total
                            )
                    ).thenRun(() -> done[0]++)
            );
        }

        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }
}
