package com.glideclient.launcher.types.json;

import com.fasterxml.jackson.annotation.JsonProperty;

public record JavaManifest(
    JavaPlatform linux,
    @JsonProperty("linux-i386") JavaPlatform linux_i386,
    JavaPlatform macos,
    @JsonProperty("macos-arm64") JavaPlatform macos_arm64,
    @JsonProperty("windows-x64") JavaPlatform windows_x64,
    @JsonProperty("windows-x86") JavaPlatform windows_x86
) {
    public JavaPlatform forPlatform() {
        String os = System.getProperty("os.name").toLowerCase();
        String arch = System.getProperty("os.arch").toLowerCase();

        if (os.contains("win")) {
            if (arch.contains("64")) {
                return windows_x64;
            } else {
                return windows_x86;
            }
        } else if (os.contains("mac")) {
            if (arch.contains("arm") || arch.contains("aarch64")) {
                return macos_arm64;
            } else {
                return macos;
            }
        } else if (os.contains("nix") || os.contains("nux") || os.contains("aix")) {
            if (arch.contains("64")) {
                return linux;
            } else {
                return linux_i386;
            }
        }

        return null; // Unsupported platform
    }
}
