package com.glideclient.launcher.types.json.mojang;

import java.util.Map;

public record AssetIndex(
        Map<String, AssetObject> objects
) {}
