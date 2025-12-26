package com.glideclient.launcher.types.json;

public record ClientVersion(String id, String name, Java java, DownloadNamed[] libraries, Download download, String manifest_url, String tweakClass) {
    public record Java(String component, String version){}
}
