package com.glideclient.launcher.types.json.mojang;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MojangVersionJson(
        String id,
        String type,
        String mainClass,
        AssetIndexJson assetIndex,
        String minecraftArguments,
        Map<String, DownloadInfo> downloads,
        List<Library> libraries
) {}
