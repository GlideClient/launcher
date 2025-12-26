package com.glideclient.launcher.res;

import io.github.humbleui.skija.Image;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class Images {
    private static final Map<String, Image> IMAGES = new HashMap<>();

    public static Image Background = newImage("/assets/images/bg.png");

    private static Image newImage(String path) {
        ByteBuffer imageBuffer;
        try {
            imageBuffer = Res.resourceBuffer(path, 8 * 1024);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load image: " + path, e);
        }

        byte[] imageData = new byte[imageBuffer.limit()];
        imageBuffer.get(imageData);
        return IMAGES.computeIfAbsent(path, k -> Image.makeDeferredFromEncodedBytes(imageData));
    }

    public static void cleanup() {
        for (Image image : IMAGES.values()) {
            image.close();
        }
        IMAGES.clear();
    }
}
