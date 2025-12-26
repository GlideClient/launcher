package com.glideclient.launcher.res;

import io.github.humbleui.skija.Data;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontEdging;
import io.github.humbleui.skija.FontHinting;
import io.github.humbleui.skija.FontMgr;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class Fonts {
    private static final Map<String, FontStore> FONTS = new HashMap<>();

    public static FontStore
            Regular = newFont("/assets/fonts/InterTight-Regular.ttf"),
            SemiBold = newFont("/assets/fonts/InterTight-SemiBold.ttf"),
            Bold = newFont("/assets/fonts/InterTight-Bold.ttf"),
            FluentFilled = newFont("/assets/fonts/FluentSystemIcons-Filled.ttf"),
            FluentRegular = newFont("/assets/fonts/FluentSystemIcons-Regular.ttf"),
            GlIconic = newFont("/assets/fonts/Gliconic.ttf");

    public static void cleanup() {
        for (FontStore store : FONTS.values()) {
            store.close();
        }
        FONTS.clear();
    }

    private static FontStore newFont(String path) {
        ByteBuffer fontBuffer;
        try {
            fontBuffer = Res.resourceBuffer(path, 1024 * 1024);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load font resource: " + path, e);
        }

        byte[] fontBytes = new byte[fontBuffer.remaining()];
        fontBuffer.get(fontBytes);

        try (Data fontData = Data.makeFromBytes(fontBytes)) {
            var typeface = FontMgr.getDefault().makeFromData(fontData);
            if (typeface == null) {
                throw new RuntimeException("Failed to create typeface from font data: " + path);
            }
            Font font = new Font(typeface);
            font.setHinting(FontHinting.NONE);
            font.setEdging(FontEdging.ANTI_ALIAS);
            font.setSubpixel(false);
            return FONTS.computeIfAbsent(path, p -> new FontStore(font, new HashMap<>()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to create typeface from font data: " + path, e);
        }
    }

    public record FontStore(Font skiaFont, Map<Float, Font> sizeToFontMap) {
        public Font forSize(float size) {
            return sizeToFontMap.computeIfAbsent(size, s -> {
                Font sized = skiaFont.makeWithSize(size);

                sized.setHinting(skiaFont.getHinting());
                sized.setEdging(skiaFont.getEdging());
                sized.setSubpixel(skiaFont.isSubpixel());
                return sized;
            });
        }

        public void close() {
            skiaFont.close();
            sizeToFontMap.values().forEach(Font::close);
            sizeToFontMap.clear();
        }
    }
}