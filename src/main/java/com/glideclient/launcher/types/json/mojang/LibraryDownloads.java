package com.glideclient.launcher.types.json.mojang;

import java.util.Map;

public record LibraryDownloads(
        Artifact artifact,
        Map<String, Artifact> classifiers
) {}
