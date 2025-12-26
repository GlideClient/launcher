package com.glideclient.launcher.view.widgets;

import com.glideclient.launcher.res.Fonts;
import com.glideclient.launcher.types.Alignment;
import com.glideclient.launcher.types.Color;

public class ButtonStyle {
    // Background colors
    public Color backgroundColor = Color.fromHex(0xFF333333);
    public Color backgroundColorHovered = Color.fromHex(0xFF444444);
    public Color backgroundColorPressed = Color.fromHex(0xFF393939);
    public Color backgroundColorDisabled = Color.fromHex(0xFF1A1A1A);

    // Border
    public Color borderColor = Color.fromHex(0xFF555555);
    public Color borderColorHovered = Color.fromHex(0xFF666666);
    public float borderWidth = 0f;
    public float cornerRadius = 6f;

    // Text
    public Color textColor = Color.fromHex(0xFFFFFFFF);
    public Color textColorHovered = Color.fromHex(0xFFFFFFFF);
    public Color textColorPressed = Color.fromHex(0xFFCCCCCC);
    public Color textColorDisabled = Color.fromHex(0xFF666666);
    public Fonts.FontStore font = Fonts.Regular;
    public float fontSize = 14f;
    public Alignment textHorizontalAlign = Alignment.CENTER;
    public Alignment textVerticalAlign = Alignment.CENTER;

    // Icon
    public Color iconColor = Color.fromHex(0xFFFFFFFF);
    public Color iconColorHovered = Color.fromHex(0xFFFFFFFF);
    public Color iconColorPressed = Color.fromHex(0xFFCCCCCC);
    public Color iconColorDisabled = Color.fromHex(0xFF666666);
    public Fonts.FontStore iconFont = Fonts.FluentFilled;
    public float iconSize = 18f;
    public Alignment iconAlignment = Alignment.START; // START = left, END = right

    // Padding
    public float paddingLeft = 12f;
    public float paddingRight = 12f;
    public float paddingTop = 8f;
    public float paddingBottom = 8f;
    public float iconTextGap = 8f;

    public ButtonStyle() {}

    // Fluent setters for easy chaining
    public ButtonStyle backgroundColor(Color color) { this.backgroundColor = color; return this; }
    public ButtonStyle backgroundColorHovered(Color color) { this.backgroundColorHovered = color; return this; }
    public ButtonStyle backgroundColorPressed(Color color) { this.backgroundColorPressed = color; return this; }
    public ButtonStyle backgroundColorDisabled(Color color) { this.backgroundColorDisabled = color; return this; }

    public ButtonStyle borderColor(Color color) { this.borderColor = color; return this; }
    public ButtonStyle borderColorHovered(Color color) { this.borderColorHovered = color; return this; }
    public ButtonStyle borderWidth(float width) { this.borderWidth = width; return this; }
    public ButtonStyle cornerRadius(float radius) { this.cornerRadius = radius; return this; }

    public ButtonStyle textColor(Color color) { this.textColor = color; return this; }
    public ButtonStyle textColorHovered(Color color) { this.textColorHovered = color; return this; }
    public ButtonStyle textColorPressed(Color color) { this.textColorPressed = color; return this; }
    public ButtonStyle textColorDisabled(Color color) { this.textColorDisabled = color; return this; }
    public ButtonStyle font(Fonts.FontStore font) { this.font = font; return this; }
    public ButtonStyle fontSize(float size) { this.fontSize = size; return this; }
    public ButtonStyle textAlign(Alignment horizontal, Alignment vertical) {
        this.textHorizontalAlign = horizontal;
        this.textVerticalAlign = vertical;
        return this;
    }

    public ButtonStyle iconColor(Color color) { this.iconColor = color; return this; }
    public ButtonStyle iconColorHovered(Color color) { this.iconColorHovered = color; return this; }
    public ButtonStyle iconColorPressed(Color color) { this.iconColorPressed = color; return this; }
    public ButtonStyle iconColorDisabled(Color color) { this.iconColorDisabled = color; return this; }
    public ButtonStyle iconFont(Fonts.FontStore font) { this.iconFont = font; return this; }
    public ButtonStyle iconSize(float size) { this.iconSize = size; return this; }
    public ButtonStyle iconAlignment(Alignment alignment) { this.iconAlignment = alignment; return this; }

    public ButtonStyle padding(float all) {
        this.paddingLeft = this.paddingRight = this.paddingTop = this.paddingBottom = all;
        return this;
    }
    public ButtonStyle padding(float horizontal, float vertical) {
        this.paddingLeft = this.paddingRight = horizontal;
        this.paddingTop = this.paddingBottom = vertical;
        return this;
    }
    public ButtonStyle padding(float left, float top, float right, float bottom) {
        this.paddingLeft = left;
        this.paddingTop = top;
        this.paddingRight = right;
        this.paddingBottom = bottom;
        return this;
    }
    public ButtonStyle iconTextGap(float gap) { this.iconTextGap = gap; return this; }

    // Preset styles
    public static ButtonStyle primary() {
        return new ButtonStyle()
                .backgroundColor(Color.fromHex(0xFF2563EB))
                .backgroundColorHovered(Color.fromHex(0xFF3B82F6))
                .backgroundColorPressed(Color.fromHex(0xFF1D4ED8))
                .cornerRadius(8f);
    }

    public static ButtonStyle secondary() {
        return new ButtonStyle()
                .backgroundColor(Color.fromHex(0xFF374151))
                .backgroundColorHovered(Color.fromHex(0xFF4B5563))
                .backgroundColorPressed(Color.fromHex(0xFF1F2937))
                .cornerRadius(8f);
    }

    public static ButtonStyle ghost() {
        return new ButtonStyle()
                .backgroundColor(Color.fromHex(0x00000000))
                .backgroundColorHovered(Color.fromHex(0x20FFFFFF))
                .backgroundColorPressed(Color.fromHex(0x10FFFFFF))
                .cornerRadius(8f);
    }

    public static ButtonStyle outline() {
        return new ButtonStyle()
                .backgroundColor(Color.fromHex(0x00000000))
                .backgroundColorHovered(Color.fromHex(0x10FFFFFF))
                .backgroundColorPressed(Color.fromHex(0x05FFFFFF))
                .borderWidth(1f)
                .borderColor(Color.fromHex(0xFF555555))
                .borderColorHovered(Color.fromHex(0xFF777777))
                .cornerRadius(8f);
    }
}

