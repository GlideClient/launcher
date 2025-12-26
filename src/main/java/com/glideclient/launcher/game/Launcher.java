package com.glideclient.launcher.game;

import com.glideclient.launcher.files.Files;
import com.glideclient.launcher.types.json.ClientVersion;
import com.glideclient.launcher.types.json.JavaManifest;
import com.glideclient.launcher.types.json.LauncherConfig;
import com.glideclient.launcher.types.json.VersionManifest;
import com.glideclient.launcher.types.json.mojang.MojangVersionEntry;
import com.glideclient.launcher.types.json.mojang.MojangVersionJson;
import com.glideclient.launcher.types.json.mojang.MojangVersionManifest;
import com.glideclient.launcher.web.DownloadProgress;
import com.glideclient.launcher.web.Web;

import java.io.File;
import java.util.Arrays;

public class Launcher {
    private static final Launcher INSTANCE = new Launcher();

    private VersionManifest versionManifest = null;
    private JavaManifest javaManifest = null;
    private String selectedVersion = null;
    private LauncherConfig launcherConfig = new LauncherConfig(null);
    private DownloadProgress progress = null;
    private MojangVersionJson mojangClientVersion = null;

    private final Thread manifestThread = Thread.ofVirtual().unstarted(() -> {
        versionManifest = Web.fetchJson("https://api.glideclient.com/api/v1/client/manifest.json", VersionManifest.class);
        try {
            Files.writeJson(new File(Files.DIR, "version_manifest.json"), versionManifest);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        javaManifest = Web.fetchJson("https://api.glideclient.com/api/v1/shared/java/all.json", JavaManifest.class);
        var mojangVersionManifest = Web.fetchJson("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json", MojangVersionManifest.class);
        for (int i = mojangVersionManifest.versions().length - 1; i >= 0; i--) {
            if (mojangVersionManifest.versions()[i].id().equals("1.8.9")) {
                MojangVersionEntry entry = mojangVersionManifest.versions()[i];

                mojangClientVersion =
                        Web.fetchJson(entry.url(), MojangVersionJson.class);

                break;
            }
        }
    });

    static {
        INSTANCE.manifestThread.start();
        Files.init();
        try {
            Files.readJson(new File(Files.DIR, "config.json"), INSTANCE.launcherConfig);

            INSTANCE.selectedVersion = INSTANCE.launcherConfig.selectedVersion();
        } catch (Exception e) {
            // file doesnt exist yet, make a new one
            try {
                Files.writeJson(new File(Files.DIR, "config.json"), INSTANCE.launcherConfig);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    public void selectVersion(String version) {
        if (versionManifest == null) {
            throw new IllegalStateException("Version manifest not loaded yet");
        }

        selectedVersion = Arrays.stream(versionManifest.versions()).filter(s -> s.equalsIgnoreCase(version)).findFirst().orElse(null);
    }

    public VersionManifest getVersionManifest() {
        return versionManifest;
    }

    public JavaManifest getJavaManifest() {
        return javaManifest;
    }

    public MojangVersionJson getMojangClientVersion() {
        return mojangClientVersion;
    }

    public DownloadProgress getProgress() {
        return progress;
    }

    public void launch() {
        if (selectedVersion == null) {
            throw new IllegalStateException("No version selected");
        }

        ClientVersion clientVersion = Web.fetchJson("https://api.glideclient.com/api/v1/client/" + selectedVersion + ".json", ClientVersion.class);
        if (clientVersion == null) {
            throw new IllegalStateException("Failed to fetch client version data for " + selectedVersion);
        }

        new GameLauncher(clientVersion, javaManifest, mojangClientVersion).launch();
    }

    public void reportProgress(String status, long downloaded, long tota) {
        progress = new DownloadProgress(status, downloaded, tota);
    }

    public static Launcher getInstance() {
        return INSTANCE;
    }
}
