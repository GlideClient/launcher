package com.glideclient.launcher.types;

import io.github.humbleui.skija.BlendMode;
import io.github.humbleui.skija.Paint;

public record Color(float r, float g, float b, float a) {
    public Color(float r, float g, float b) {
        this(r, g, b, 1.0f);
    }

    public Color(int r, int g, int b, int a) {
        this(r / 255.0f, g / 255.0f, b / 255.0f, a / 255.0f);
    }

    public Color(int r, int g, int b) {
        this(r, g, b, 255);
    }

    public Color {
        r = Math.min(Math.max(r, 0.0f), 1.0f);
        g = Math.min(Math.max(g, 0.0f), 1.0f);
        b = Math.min(Math.max(b, 0.0f), 1.0f);
        a = Math.min(Math.max(a, 0.0f), 1.0f);
    }

    public static Color fromHex(int hex) {
        float a = ((hex >> 24) & 0xFF) / 255.0f;
        float r = ((hex >> 16) & 0xFF) / 255.0f;
        float g = ((hex >> 8) & 0xFF) / 255.0f;
        float b = (hex & 0xFF) / 255.0f;
        return new Color(r, g, b, a);
    }

    public static Color gray(int value) {
        return new Color(value, value, value);
    }

    public static Color gray(int value, int alpha) {
        return new Color(value, value, value, alpha);
    }

    public static Color gray(float value) {
        return new Color(value, value, value);
    }

    public static Color gray(float value, float alpha) {
        return new Color(value, value, value, alpha);
    }

    public int toHex() {
        int ia = Math.round(a * 255.0f) & 0xFF;
        int ir = Math.round(r * 255.0f) & 0xFF;
        int ig = Math.round(g * 255.0f) & 0xFF;
        int ib = Math.round(b * 255.0f) & 0xFF;
        return (ia << 24) | (ir << 16) | (ig << 8) | ib;
    }

    public Paint toPaint() {
        Paint paint = new Paint();
        paint.setARGB(
            Math.round(a * 255.0f),
            Math.round(r * 255.0f),
            Math.round(g * 255.0f),
            Math.round(b * 255.0f)
        );
        paint.setAntiAlias(true);
        paint.setStroke(false);
        return paint;
    }
}
