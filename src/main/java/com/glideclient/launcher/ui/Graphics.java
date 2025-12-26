package com.glideclient.launcher.ui;

import com.glideclient.launcher.render.Skia;
import com.glideclient.launcher.res.Fonts;
import com.glideclient.launcher.res.Images;
import com.glideclient.launcher.types.Alignment;
import com.glideclient.launcher.types.Rect;
import io.github.humbleui.skija.Image;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.TextLine;

import java.util.Map;

public class Graphics {
    private static final Map<String, TextLine> textLineCache = new java.util.HashMap<>();

    public static void init() {
        Skia.init();
    }

    public static void cleanup() {
        Fonts.cleanup();
        Images.cleanup();
        Skia.cleanup();
    }

    public static void rect(Rect rect, Paint paint) {
        Skia.getCanvas().drawRect(io.github.humbleui.types.Rect.makeXYWH(
                rect.x(),
                rect.y(),
                rect.width(),
                rect.height()
        ), paint);
    }

    public static void roundedRect(Rect rect, float radius, Paint paint) {
        Skia.getCanvas().drawRRect(io.github.humbleui.types.RRect.makeXYWH(
                rect.x(),
                rect.y(),
                rect.width(),
                rect.height(),
                radius
        ), paint);
    }

    public static void image(Rect rect, Image image, float alpha) {
        try (Paint paint = new Paint()) {
            paint.setAlphaf(alpha);
            Skia.getCanvas().drawImageRect(image, io.github.humbleui.types.Rect.makeXYWH(
                    rect.x(),
                    rect.y(),
                    rect.width(),
                    rect.height()
            ), paint);
        }
    }

    public static void text(String text, float x, float y, Paint paint, Fonts.FontStore font, float size) {
        text(text, x, y, paint, font, size, Alignment.START, Alignment.START);
    }

    public static void text(String text, Rect bounds, Paint paint, Fonts.FontStore font, float size,
                            Alignment horizontalAlign, Alignment verticalAlign) {
        TextLine textLine = textLineCache.computeIfAbsent(
                String.valueOf((size + ":" + text).hashCode()),
                t -> TextLine.make(text, font.forSize(size))
        );

        float textWidth = textLine.getWidth();
        float ascent = -textLine.getAscent();
        float descent = textLine.getDescent();
        float textHeight = ascent + descent;

        float x = switch (horizontalAlign) {
            case START -> bounds.x();
            case CENTER -> bounds.x() + (bounds.width() - textWidth) / 2;
            case END -> bounds.x() + bounds.width() - textWidth;
        };

        float y = switch (verticalAlign) {
            case START -> bounds.y() + ascent;
            case CENTER -> bounds.y() + (bounds.height() - textHeight) / 2 + ascent;
            case END -> bounds.y() + bounds.height() - descent;
        };

        Skia.getCanvas().drawTextLine(textLine, x, y, paint);
    }

    public static void text(String text, float x, float y, Paint paint, Fonts.FontStore font, float size,
                            Alignment horizontalAlign, Alignment verticalAlign) {
        TextLine textLine = textLineCache.computeIfAbsent(
                String.valueOf((size + ":" + text).hashCode()),
                t -> TextLine.make(text, font.forSize(size))
        );

        float textWidth = textLine.getWidth();
        float ascent = -textLine.getAscent();
        float descent = textLine.getDescent();

        float drawX = switch (horizontalAlign) {
            case START -> x;
            case CENTER -> x - textWidth / 2;
            case END -> x - textWidth;
        };

        float drawY = switch (verticalAlign) {
            case START -> y + ascent;
            case CENTER -> y + (ascent - descent) / 2;
            case END -> y - descent;
        };

        Skia.getCanvas().translate(drawX, drawY);
        Skia.getCanvas().drawTextLine(textLine, 0, 0, paint);
        Skia.getCanvas().translate(-drawX, -drawY);
    }

    public static float measureTextWidth(String text, Fonts.FontStore font, float size) {
        TextLine textLine = textLineCache.computeIfAbsent(
                String.valueOf((size + ":" + text).hashCode()),
                t -> TextLine.make(text, font.forSize(size))
        );
        return textLine.getWidth();
    }

    public static void save() {
        Skia.getCanvas().save();
    }

    public static void saveAlpha(float alpha) {
        try (Paint paint = new Paint()) {
            paint.setAlphaf(alpha);
            Skia.getCanvas().saveLayer(null, paint);
        }
    }

    public static void translate(float x, float y) {
        Skia.getCanvas().translate(x, y);
    }

    public static void scale(float sx, float sy) {
        Skia.getCanvas().scale(sx, sy);
    }

    public static void rotate(float degrees) {
        Skia.getCanvas().rotate(degrees);
    }

    public static void restore() {
        Skia.getCanvas().restore();
    }
}
