package com.glideclient.launcher.anim;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Animations {
    private static final List<Animation> animations = new ArrayList<>();
    private static final List<AnimatedValue> animatedValues = new ArrayList<>();
    private static final List<AnimatedColor> animatedColors = new ArrayList<>();

    public static void update(float delta) {
        Iterator<Animation> animIt = animations.iterator();
        while (animIt.hasNext()) {
            Animation anim = animIt.next();
            anim.update(delta);
            if (anim.isFinished() && !anim.isRunning()) {
                animIt.remove();
            }
        }

        for (AnimatedValue value : animatedValues) {
            value.update(delta);
        }

        for (AnimatedColor color : animatedColors) {
            color.update(delta);
        }
    }

    public static Animation add(Animation animation) {
        animations.add(animation);
        return animation;
    }

    public static Animation animate(float from, float to, float duration) {
        Animation anim = new Animation(from, to, duration);
        animations.add(anim);
        return anim.start();
    }

    public static AnimatedValue register(AnimatedValue value) {
        if (!animatedValues.contains(value)) {
            animatedValues.add(value);
        }
        return value;
    }

    public static AnimatedColor register(AnimatedColor color) {
        if (!animatedColors.contains(color)) {
            animatedColors.add(color);
        }
        return color;
    }

    public static void unregister(AnimatedValue value) {
        animatedValues.remove(value);
    }

    public static void unregister(AnimatedColor color) {
        animatedColors.remove(color);
    }

    public static void clear() {
        animations.clear();
        animatedValues.clear();
        animatedColors.clear();
    }

    public static int getActiveCount() {
        return animations.size();
    }
}

