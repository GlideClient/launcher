package com.glideclient.launcher.types.json.mojang;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Rule(
        String action,
        OS os
) {}
