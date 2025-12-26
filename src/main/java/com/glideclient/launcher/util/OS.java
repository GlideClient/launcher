package com.glideclient.launcher.util;

public enum OS {
    WINDOWS, LINUX, OSX;

    public static OS current() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) return WINDOWS;
        if (os.contains("mac")) return OSX;
        return LINUX;
    }

    public static String arch() {
        return System.getProperty("os.arch").contains("64") ? "64" : "32";
    }
}
