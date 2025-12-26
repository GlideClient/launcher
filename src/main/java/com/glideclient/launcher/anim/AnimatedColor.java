package com.glideclient.launcher.anim;

import com.glideclient.launcher.types.Color;

public class AnimatedColor {
    private Color value;
    private Color target;
    private Color startValue;
    private Easing easing = Easing.QUAD_OUT;
    private float duration = 0.2f;
    private float elapsed = 0;
    private boolean animating = false;

    public AnimatedColor(Color initialValue) {
        this.value = initialValue;
        this.target = initialValue;
        this.startValue = initialValue;
    }

    public static AnimatedColor of(Color color) {
        return new AnimatedColor(color);
    }

    public static AnimatedColor of(int hex) {
        return new AnimatedColor(Color.fromHex(hex));
    }

    public void update(float delta) {
        if (!animating) return;

        elapsed += delta;
        float progress = Math.min(elapsed / duration, 1.0f);
        float easedProgress = easing.apply(progress);

        value = new Color(
                startValue.r() + (target.r() - startValue.r()) * easedProgress,
                startValue.g() + (target.g() - startValue.g()) * easedProgress,
                startValue.b() + (target.b() - startValue.b()) * easedProgress,
                startValue.a() + (target.a() - startValue.a()) * easedProgress
        );

        if (progress >= 1.0f) {
            value = target;
            animating = false;
        }
    }

    public AnimatedColor animateTo(Color newTarget) {
        if (target.equals(newTarget)) return this;

        startValue = value;
        target = newTarget;
        elapsed = 0;
        animating = true;
        return this;
    }

    public AnimatedColor animateTo(Color newTarget, float duration) {
        this.duration = duration;
        return animateTo(newTarget);
    }

    public AnimatedColor animateTo(Color newTarget, float duration, Easing easing) {
        this.duration = duration;
        this.easing = easing;
        return animateTo(newTarget);
    }

    public AnimatedColor animateTo(int hex) {
        return animateTo(Color.fromHex(hex));
    }

    public AnimatedColor set(Color color) {
        this.value = color;
        this.target = color;
        this.startValue = color;
        this.animating = false;
        return this;
    }

    public AnimatedColor duration(float duration) {
        this.duration = duration;
        return this;
    }

    public AnimatedColor easing(Easing easing) {
        this.easing = easing;
        return this;
    }

    public Color get() {
        return value;
    }

    public Color getTarget() {
        return target;
    }

    public boolean isAnimating() {
        return animating;
    }
}

