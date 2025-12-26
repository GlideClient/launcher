package com.glideclient.launcher.types.json.mojang;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GameManifest(
        String id,
        String type,
        String mainClass,
        String minecraftArguments,
        int minimumLauncherVersion,
        AssetIndexJson assetIndex,
        Map<String, DownloadInfo> downloads,
        List<Library> libraries,
        Logging logging
) {}
