package com.glideclient.launcher.anim;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages multiple animations and updates them each frame.
 * Use this for fire-and-forget animations that need automatic cleanup.
 */
public class Animations {
    private static final List<Animation> animations = new ArrayList<>();
    private static final List<AnimatedValue> animatedValues = new ArrayList<>();
    private static final List<AnimatedColor> animatedColors = new ArrayList<>();

    /**
     * Update all managed animations. Call this once per frame.
     */
    public static void update(float delta) {
        // Update and remove finished animations
        Iterator<Animation> animIt = animations.iterator();
        while (animIt.hasNext()) {
            Animation anim = animIt.next();
            anim.update(delta);
            if (anim.isFinished() && !anim.isRunning()) {
                animIt.remove();
            }
        }

        // Update animated values
        for (AnimatedValue value : animatedValues) {
            value.update(delta);
        }

        // Update animated colors
        for (AnimatedColor color : animatedColors) {
            color.update(delta);
        }
    }

    /**
     * Add an animation to be managed. It will be automatically removed when finished.
     */
    public static Animation add(Animation animation) {
        animations.add(animation);
        return animation;
    }

    /**
     * Create and start a new animation.
     */
    public static Animation animate(float from, float to, float duration) {
        Animation anim = new Animation(from, to, duration);
        animations.add(anim);
        return anim.start();
    }

    /**
     * Register an AnimatedValue for automatic updates.
     */
    public static AnimatedValue register(AnimatedValue value) {
        if (!animatedValues.contains(value)) {
            animatedValues.add(value);
        }
        return value;
    }

    /**
     * Register an AnimatedColor for automatic updates.
     */
    public static AnimatedColor register(AnimatedColor color) {
        if (!animatedColors.contains(color)) {
            animatedColors.add(color);
        }
        return color;
    }

    /**
     * Unregister an AnimatedValue from automatic updates.
     */
    public static void unregister(AnimatedValue value) {
        animatedValues.remove(value);
    }

    /**
     * Unregister an AnimatedColor from automatic updates.
     */
    public static void unregister(AnimatedColor color) {
        animatedColors.remove(color);
    }

    /**
     * Stop and remove all animations.
     */
    public static void clear() {
        animations.clear();
        animatedValues.clear();
        animatedColors.clear();
    }

    /**
     * Get count of active animations.
     */
    public static int getActiveCount() {
        return animations.size();
    }
}

