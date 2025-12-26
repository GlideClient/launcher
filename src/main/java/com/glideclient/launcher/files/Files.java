package com.glideclient.launcher.files;

import java.io.File;
import java.security.MessageDigest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Files {
    public static final File DIR = new File(System.getProperty("user.home"), ".glide");
    public static final File JAVA_DIR = new File(DIR, "runtime");
    public static final File VERSIONS_DIR = new File(DIR, "versions");
    public static final File LIBS_DIR = new File(DIR, "libs");
    public static final File NATIVES_DIR = new File(DIR, "natives");
    public static final File ASSETS_DIR = new File(DIR, "assets");
    public static final File GAME_DIR = new File(DIR, "game");

    public static void init() {
        if (!DIR.exists()) {
            DIR.mkdirs();
        }
        if (!JAVA_DIR.exists()) {
            JAVA_DIR.mkdirs();
        }
        if (!VERSIONS_DIR.exists()) {
            VERSIONS_DIR.mkdirs();
        }
        if (!LIBS_DIR.exists()) {
            LIBS_DIR.mkdirs();
        }
        if (!NATIVES_DIR.exists()) {
            NATIVES_DIR.mkdirs();
        }
        if (!ASSETS_DIR.exists()) {
            ASSETS_DIR.mkdirs();
        }
        if (!GAME_DIR.exists()) {
            GAME_DIR.mkdirs();
        }
    }

    public static void readJson(File file, Object obj) throws Exception {
        com.glideclient.launcher.util.Json.getMapper().readerForUpdating(obj).readValue(file);
    }

    public static void writeFile(File file, byte[] data) throws Exception {
        java.nio.file.Files.write(file.toPath(), data);
    }

    public static void writeFile(File file, String data) throws Exception {
        java.nio.file.Files.writeString(file.toPath(), data);
    }

    public static void writeJson(File file, Object obj) throws Exception {
        String json = com.glideclient.launcher.util.Json.getMapper().writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        writeFile(file, json);
    }

    public static void deleteFile(File file) throws Exception {
        java.nio.file.Files.deleteIfExists(file.toPath());
    }

    public static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = java.nio.file.Files.readAllBytes(file.toPath());
        byte[] hashBytes = digest.digest(fileBytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static long size(File file) throws Exception {
        return java.nio.file.Files.size(file.toPath());
    }

    public static void unzip(File zipFile, File targetDir) throws Exception {
        try (ZipInputStream zis = new ZipInputStream(new java.io.FileInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File newFile = new File(targetDir, entry.getName());
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    new File(newFile.getParent()).mkdirs();
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(newFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }
}
