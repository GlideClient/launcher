package com.glideclient.launcher.types.json.mojang;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Library(
        String name,
        LibraryDownloads downloads,
        Map<String, String> natives,
        Extract extract,
        List<Rule> rules
) {}
