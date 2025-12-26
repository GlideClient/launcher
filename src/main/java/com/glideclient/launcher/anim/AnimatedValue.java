package com.glideclient.launcher.anim;

import com.glideclient.launcher.types.Color;

public class AnimatedValue {
    private float value;
    private float target;
    private float velocity = 0;
    private Easing easing = Easing.QUAD_OUT;
    private float duration = 0.2f; // default 200ms
    private float elapsed = 0;
    private float startValue;
    private boolean animating = false;

    public AnimatedValue(float initialValue) {
        this.value = initialValue;
        this.target = initialValue;
        this.startValue = initialValue;
    }

    public static AnimatedValue of(float value) {
        return new AnimatedValue(value);
    }

    public void update(float delta) {
        if (!animating) return;

        elapsed += delta;
        float progress = Math.min(elapsed / duration, 1.0f);
        float easedProgress = easing.apply(progress);

        value = startValue + (target - startValue) * easedProgress;

        if (progress >= 1.0f) {
            value = target;
            animating = false;
        }
    }

    public AnimatedValue animateTo(float newTarget) {
        if (Math.abs(newTarget - target) < 0.0001f) return this;

        startValue = value;
        target = newTarget;
        elapsed = 0;
        animating = true;
        return this;
    }

    public AnimatedValue animateTo(float newTarget, float duration) {
        this.duration = duration;
        return animateTo(newTarget);
    }

    public AnimatedValue animateTo(float newTarget, float duration, Easing easing) {
        this.duration = duration;
        this.easing = easing;
        return animateTo(newTarget);
    }

    public AnimatedValue set(float value) {
        this.value = value;
        this.target = value;
        this.startValue = value;
        this.animating = false;
        return this;
    }

    public AnimatedValue duration(float duration) {
        this.duration = duration;
        return this;
    }

    public AnimatedValue easing(Easing easing) {
        this.easing = easing;
        return this;
    }

    public float get() {
        return value;
    }

    public float getTarget() {
        return target;
    }

    public boolean isAnimating() {
        return animating;
    }

    // Utility for color interpolation
    public static Color lerpColor(Color from, Color to, float t) {
        return new Color(
                from.r() + (to.r() - from.r()) * t,
                from.g() + (to.g() - from.g()) * t,
                from.b() + (to.b() - from.b()) * t,
                from.a() + (to.a() - from.a()) * t
        );
    }
}

