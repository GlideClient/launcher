package com.glideclient.launcher.types.json.mojang;

public record LoggingClient(
        String argument,
        LoggingFile file,
        String type
) {}
