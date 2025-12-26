package com.glideclient.launcher.game;

import com.glideclient.launcher.files.Files;
import com.glideclient.launcher.types.json.ClientVersion;
import com.glideclient.launcher.types.json.Download;
import com.glideclient.launcher.types.json.DownloadNamed;
import com.glideclient.launcher.types.json.JavaManifest;
import com.glideclient.launcher.types.json.mojang.*;
import com.glideclient.launcher.util.Json;
import com.glideclient.launcher.util.OS;
import com.glideclient.launcher.web.AssetDownloader;
import com.glideclient.launcher.web.Web;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.LongStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class GameLauncher {

    private final ClientVersion clientVersion;
    private final JavaManifest javaManifest;
    private final MojangVersionJson versionManifest;

    private final Path libsDir = Files.LIBS_DIR.toPath();
    private final Path nativesDir;

    public GameLauncher(
            ClientVersion clientVersion,
            JavaManifest javaManifest,
            MojangVersionJson versionManifest
    ) {
        this.clientVersion = clientVersion;
        this.javaManifest = javaManifest;
        this.versionManifest = versionManifest;
        this.nativesDir = Files.NATIVES_DIR.toPath().resolve(versionManifest.id());
    }

    public void launch() {
        Launcher.getInstance().reportProgress("Preparing runtime", 0, 1);

        setupRuntime()
                .thenCompose(v -> {
                    Launcher.getInstance().reportProgress("Downloading game", 0, 1);
                    return downloadGame();
                })
                .thenCompose(v -> {
                    Launcher.getInstance().reportProgress("Downloading libraries", 0, 1);
                    return downloadLibraries();
                })
                .thenRun(() -> {
                    Launcher.getInstance().reportProgress("Preparing natives", 0, 1);
                    prepareNativesDir();
                })
                .thenCompose(v -> {
                    Launcher.getInstance().reportProgress("Downloading natives", 0, 1);
                    return downloadNatives();
                })
                .thenCompose(v -> {
                    Launcher.getInstance().reportProgress("Downloading assets", 0, 1);
                    AssetIndex index = Web.fetchJson(
                            versionManifest.assetIndex().url(),
                            AssetIndex.class
                    );
                    Path indexPath = Files.ASSETS_DIR.toPath()
                            .resolve("indexes")
                            .resolve(versionManifest.assetIndex().id() + ".json");

                    try {
                        java.nio.file.Files.createDirectories(indexPath.getParent());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        java.nio.file.Files.writeString(indexPath, Json.getMapper().writeValueAsString(index));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    return AssetDownloader.downloadAssets(index);
                })
                .thenCompose(v -> {
                    Launcher.getInstance().reportProgress("Downloading client", 0, 1);
                    return downloadClient();
                })
                .thenCompose(v -> {
                    Launcher.getInstance().reportProgress("Downloading client libraries", 0, 1);
                    return downloadClientLibraries();
                })
                .thenRun(() -> {
                    Launcher.getInstance().reportProgress("Launching game", 1, 1);
                    launchGame();
                    Launcher.getInstance().reportProgress(null, 0, 0);
                })
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    Launcher.getInstance().reportProgress(null, 0, 0);
                    return null;
                });
    }

    private void makeJavaExecutable(File runtimeDir) {
        File binDir = new File(runtimeDir, "bin");
        File[] files = binDir.listFiles();
        if (files == null) return;
        for (File f : files) f.setExecutable(true, false);
    }

    private CompletableFuture<Void> setupRuntime() {
        File runtimeDir = new File(Files.JAVA_DIR, clientVersion.java().component());
        if (runtimeDir.exists()) {
            return CompletableFuture.completedFuture(null);
        }

        Download dl = javaManifest.forPlatform()
                .forComponent(clientVersion.java().component());

        Path zip = Files.JAVA_DIR.toPath()
                .resolve(clientVersion.java().component() + ".zip");

        return Web.downloadAsync(URI.create(dl.url()), zip, l ->
                Launcher.getInstance().reportProgress("Downloading Java", l, dl.size())
        ).thenRun(() -> {
            try {
                Files.unzip(zip.toFile(), runtimeDir);
                Files.deleteFile(zip.toFile());
                makeJavaExecutable(runtimeDir);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private CompletableFuture<Void> downloadGame() {
        DownloadInfo gameArtifact = versionManifest.downloads().get("client");
        Path target = new File(Files.VERSIONS_DIR, "game.jar").toPath();

        if (java.nio.file.Files.exists(target)) {
            return CompletableFuture.completedFuture(null);
        }

        return Web.downloadAsync(
                URI.create(gameArtifact.url()),
                target,
                l -> Launcher.getInstance().reportProgress(
                        "Downloading game jar", l, gameArtifact.size()
                )
        );
    }

    private CompletableFuture<Void> downloadLibraries() {
        List<CompletableFuture<Void>> tasks = new ArrayList<>();
        int total = versionManifest.libraries().size();
        int[] done = {0};

        for (Library lib : versionManifest.libraries()) {
            if (lib.downloads() == null || lib.downloads().artifact() == null) continue;

            Artifact a = lib.downloads().artifact();
            Path target = libsDir.resolve(a.path());
            if (java.nio.file.Files.exists(target)) continue;

            tasks.add(
                    Web.downloadAsync(
                            URI.create(a.url()),
                            target,
                            l -> Launcher.getInstance().reportProgress(
                                    "Downloading libraries",
                                    done[0],
                                    total
                            )
                    ).thenRun(() -> done[0]++)
            );
        }

        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private void prepareNativesDir() {
        try {
            if (java.nio.file.Files.exists(nativesDir)) {
                try (var walk = java.nio.file.Files.walk(nativesDir)) {
                    walk.sorted(Comparator.reverseOrder())
                            .forEach(p -> {
                                try {
                                    java.nio.file.Files.delete(p);
                                } catch (Exception ignored) {
                                }
                            });
                }
            }
            java.nio.file.Files.createDirectories(nativesDir);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private CompletableFuture<Void> downloadNatives() {
        List<CompletableFuture<Void>> tasks = new ArrayList<>();
        int total = versionManifest.libraries().size();
        int[] done = {0};

        for (Library lib : versionManifest.libraries()) {
            if (lib.natives() == null || lib.downloads() == null) continue;

            String key = switch (OS.current()) {
                case WINDOWS -> lib.natives().get("windows");
                case LINUX -> lib.natives().get("linux");
                case OSX -> lib.natives().get("osx");
            };

            if (key == null) continue;
            key = key.replace("${arch}", OS.arch());

            Artifact nativeJar = lib.downloads().classifiers().get(key);
            if (nativeJar == null) continue;

            Path jarPath = libsDir.resolve(nativeJar.path());

            tasks.add(
                    Web.downloadAsync(
                            URI.create(nativeJar.url()),
                            jarPath,
                            l -> Launcher.getInstance().reportProgress(
                                    "Downloading natives",
                                    done[0],
                                    total
                            )
                    ).thenRun(() -> {
                        extractNatives(jarPath);
                        done[0]++;
                    })
            );
        }

        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private void extractNatives(Path jar) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();

            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                if (e.isDirectory()) continue;
                if (e.getName().startsWith("META-INF/")) continue;

                Path out = nativesDir.resolve(e.getName());
                java.nio.file.Files.createDirectories(out.getParent());

                try (InputStream in = zip.getInputStream(e)) {
                    java.nio.file.Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private CompletableFuture<Void> downloadClient() {
        Download artifact = clientVersion.download();
        Path target = Files.VERSIONS_DIR.toPath().resolve(clientVersion.id() + ".jar");

        if (java.nio.file.Files.exists(target)) {
            return CompletableFuture.completedFuture(null);
        }

        return Web.downloadAsync(
                URI.create(artifact.url()),
                target,
                l -> Launcher.getInstance().reportProgress(
                        "Downloading Glide Client", l, artifact.size()
                )
        );
    }

    private CompletableFuture<Void> downloadClientLibraries() {
        List<CompletableFuture<Void>> tasks = new ArrayList<>();
        int total = Math.toIntExact(Arrays.stream(clientVersion.libraries()).map(DownloadNamed::size).flatMapToLong(LongStream::of).sum());
        int[] done = {0};

        for (DownloadNamed lib : clientVersion.libraries()) {
            if (lib.url() == null) continue;

            Path target = libsDir.resolve(lib.name());
            if (java.nio.file.Files.exists(target)) continue;

            tasks.add(
                    Web.downloadAsync(
                            URI.create(lib.url()),
                            target,
                            l -> Launcher.getInstance().reportProgress(
                                    "Downloading libraries",
                                    done[0],
                                    total
                            )
                    ).thenRun(() -> done[0]++)
            );
        }

        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private void launchGame() {
        try {
            File javaBin = new File(
                    new File(Files.JAVA_DIR, clientVersion.java().component()),
                    "bin/java"
            );

            List<String> cmd = new ArrayList<>();
            cmd.add(javaBin.getAbsolutePath());

            /*
        launchCommands.add("-Xmx" + memory + "G");
        launchCommands.add("-Xms" + memory + "G");
        launchCommands.add("-XX:+DisableExplicitGC");
        launchCommands.add("-XX:+UseConcMarkSweepGC");
        launchCommands.add("-XX:+UseParNewGC");
        launchCommands.add("-XX:+UseNUMA");
        launchCommands.add("-XX:+CMSParallelRemarkEnabled");
        launchCommands.add("-XX:MaxTenuringThreshold=15");
        launchCommands.add("-XX:MaxGCPauseMillis=30");
        launchCommands.add("-XX:GCPauseIntervalMillis=150");
        launchCommands.add("-XX:+UseAdaptiveGCBoundary");
        launchCommands.add("-XX:-UseGCOverheadLimit");
        launchCommands.add("-XX:+UseBiasedLocking");
        launchCommands.add("-XX:SurvivorRatio=8");
        launchCommands.add("-XX:TargetSurvivorRatio=90");
        launchCommands.add("-XX:MaxTenuringThreshold=15");
        launchCommands.add("-Dfml.ignorePatchDiscrepancies=true");
        launchCommands.add("-Dfml.ignoreInvalidMinecraftCertificates=true");
        launchCommands.add("-XX:+UseFastAccessorMethods");
        launchCommands.add("-XX:+UseCompressedOops");
        launchCommands.add("-XX:+OptimizeStringConcat");
        launchCommands.add("-XX:+AggressiveOpts");
        launchCommands.add("-XX:ReservedCodeCacheSize=2048m");
        launchCommands.add("-XX:+UseCodeCacheFlushing");
        launchCommands.add("-XX:SoftRefLRUPolicyMSPerMB=10000");
        launchCommands.add("-XX:ParallelGCThreads=10");
             */

            cmd.add("-Djava.library.path=" + nativesDir.toAbsolutePath());
            cmd.add("-cp");
            cmd.add(buildClasspath());
            cmd.add("net.minecraft.launchwrapper.Launch");
            cmd.addAll(Arrays.asList(
                    "--username", "Player",
                    "--version", versionManifest.id(),
                    "--gameDir", Files.GAME_DIR.getAbsolutePath(),
                    "--assetsDir", Files.ASSETS_DIR.getAbsolutePath(),
                    "--assetIndex", versionManifest.assetIndex().id(),
                    "--uuid", UUID.randomUUID().toString(),
                    "--accessToken", "0",
                    "--userProperties", "{}",
                    "--userType", "legacy"
            ));

            if (Arrays.stream(clientVersion.libraries()).anyMatch(d -> d.name().toLowerCase().contains("optifine"))) {
                cmd.add("--tweakClass");
                cmd.add("optifine.OptiFineForgeTweaker");
            }

            cmd.add("--tweakClass");
            cmd.add(clientVersion.tweakClass());

            new ProcessBuilder(cmd)
                    .directory(Files.GAME_DIR)
                    .inheritIO()
                    .start();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String buildClasspath() {
        StringJoiner cp = new StringJoiner(File.pathSeparator);

        for (Library lib : versionManifest.libraries()) {
            if (lib.downloads() == null || lib.downloads().artifact() == null) continue;
            cp.add(libsDir.resolve(lib.downloads().artifact().path()).toString());
        }

        for (DownloadNamed lib : clientVersion.libraries()) {
            cp.add(libsDir.resolve(lib.name()).toString());
        }

        cp.add(new File(Files.VERSIONS_DIR, "game.jar").toPath().toString());
        cp.add(Files.VERSIONS_DIR.toPath().resolve(clientVersion.id() + ".jar").toString());
        return cp.toString();
    }
}
