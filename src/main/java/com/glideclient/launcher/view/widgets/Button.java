package com.glideclient.launcher.view.widgets;

import com.glideclient.launcher.anim.AnimatedColor;
import com.glideclient.launcher.anim.Easing;
import com.glideclient.launcher.event.MouseEvent;
import com.glideclient.launcher.types.Alignment;
import com.glideclient.launcher.types.Color;
import com.glideclient.launcher.types.MouseAction;
import com.glideclient.launcher.types.Rect;
import com.glideclient.launcher.ui.Graphics;
import com.glideclient.launcher.view.Widget;
import io.github.humbleui.skija.Paint;

public class Button extends Widget {
    private String text = "";
    private String icon = null;
    private ButtonStyle style = new ButtonStyle();
    private boolean pressed = false;
    private Runnable onClick = null;

    // Animated colors
    private final AnimatedColor bgColor;
    private final AnimatedColor textColor;
    private final AnimatedColor iconColor;
    private final AnimatedColor borderColor;

    private static final float ANIM_DURATION = 0.15f;
    private static final Easing ANIM_EASING = Easing.QUAD_OUT;

    public Button(Rect bounds) {
        super(bounds);
        bgColor = new AnimatedColor(style.backgroundColor).duration(ANIM_DURATION).easing(ANIM_EASING);
        textColor = new AnimatedColor(style.textColor).duration(ANIM_DURATION).easing(ANIM_EASING);
        iconColor = new AnimatedColor(style.iconColor).duration(ANIM_DURATION).easing(ANIM_EASING);
        borderColor = new AnimatedColor(style.borderColor).duration(ANIM_DURATION).easing(ANIM_EASING);
    }

    public Button(Rect bounds, String text) {
        this(bounds);
        this.text = text;
    }

    public Button(Rect bounds, String text, String icon) {
        this(bounds);
        this.text = text;
        this.icon = icon;
    }

    private void updateAnimatedColors() {
        Color targetBg, targetText, targetIcon, targetBorder;

        if (!enabled) {
            targetBg = style.backgroundColorDisabled;
            targetText = style.textColorDisabled;
            targetIcon = style.iconColorDisabled;
            targetBorder = style.borderColor;
        } else if (pressed) {
            targetBg = style.backgroundColorPressed;
            targetText = style.textColorPressed;
            targetIcon = style.iconColorPressed;
            targetBorder = style.borderColor;
        } else if (hovered) {
            targetBg = style.backgroundColorHovered;
            targetText = style.textColorHovered;
            targetIcon = style.iconColorHovered;
            targetBorder = style.borderColorHovered;
        } else {
            targetBg = style.backgroundColor;
            targetText = style.textColor;
            targetIcon = style.iconColor;
            targetBorder = style.borderColor;
        }

        bgColor.animateTo(targetBg);
        textColor.animateTo(targetText);
        iconColor.animateTo(targetIcon);
        borderColor.animateTo(targetBorder);
    }

    @Override
    public void render(float delta) {
        bgColor.update(delta);
        textColor.update(delta);
        iconColor.update(delta);
        borderColor.update(delta);

        updateAnimatedColors();

        try (Paint bgPaint = bgColor.get().toPaint()) {
            if (style.cornerRadius > 0) {
                Graphics.roundedRect(bounds, style.cornerRadius, bgPaint);
            } else {
                Graphics.rect(bounds, bgPaint);
            }
        }

        if (style.borderWidth > 0) {
            try (Paint borderPaint = borderColor.get().toPaint()) {
                borderPaint.setStroke(true);
                borderPaint.setStrokeWidth(style.borderWidth);
                if (style.cornerRadius > 0) {
                    Graphics.roundedRect(bounds, style.cornerRadius, borderPaint);
                } else {
                    Graphics.rect(bounds, borderPaint);
                }
            }
        }

        Rect contentArea = new Rect(
                bounds.x() + style.paddingLeft,
                bounds.y() + style.paddingTop,
                bounds.width() - style.paddingLeft - style.paddingRight,
                bounds.height() - style.paddingTop - style.paddingBottom
        );

        if (icon != null && !icon.isEmpty()) {
            float iconWidth = Graphics.measureTextWidth(icon, style.iconFont, style.iconSize);

            Rect iconRect, textRect;

            if (style.iconAlignment == Alignment.START) {
                iconRect = new Rect(
                        contentArea.x(),
                        contentArea.y(),
                        iconWidth,
                        contentArea.height()
                );
                textRect = new Rect(
                        contentArea.x() + iconWidth + style.iconTextGap,
                        contentArea.y(),
                        contentArea.width() - iconWidth - style.iconTextGap,
                        contentArea.height()
                );
            } else {
                textRect = new Rect(
                        contentArea.x(),
                        contentArea.y(),
                        contentArea.width() - iconWidth - style.iconTextGap,
                        contentArea.height()
                );
                iconRect = new Rect(
                        contentArea.x() + contentArea.width() - iconWidth,
                        contentArea.y(),
                        iconWidth,
                        contentArea.height()
                );
            }

            try (Paint iconPaint = iconColor.get().toPaint()) {
                Graphics.text(icon, iconRect, iconPaint, style.iconFont, style.iconSize,
                        Alignment.CENTER, Alignment.CENTER);
            }

            if (text != null && !text.isEmpty()) {
                try (Paint textPaint = textColor.get().toPaint()) {
                    Graphics.text(text, textRect, textPaint, style.font, style.fontSize,
                            style.textHorizontalAlign, style.textVerticalAlign);
                }
            }
        } else if (text != null && !text.isEmpty()) {
            try (Paint textPaint = textColor.get().toPaint()) {
                Graphics.text(text, contentArea, textPaint, style.font, style.fontSize,
                        style.textHorizontalAlign, style.textVerticalAlign);
            }
        }
    }

    @Override
    public void onMouseClick(MouseEvent.Button event) {
        if (event.state == MouseAction.PRESS) {
            pressed = true;
        } else if (event.state == MouseAction.RELEASE) {
            if (pressed && hovered && onClick != null) {
                onClick.run();
            }
            pressed = false;
        }
    }

    @Override
    public void onMouseExit() {
        pressed = false;
    }

    public Button text(String text) { this.text = text; return this; }
    public Button icon(String icon) { this.icon = icon; return this; }
    public Button style(ButtonStyle style) { this.style = style; return this; }
    public Button onClick(Runnable onClick) { this.onClick = onClick; return this; }

    public String getText() { return text; }
    public String getIcon() { return icon; }
    public ButtonStyle getStyle() { return style; }
}
