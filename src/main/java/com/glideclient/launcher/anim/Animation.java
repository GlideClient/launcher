package com.glideclient.launcher.anim;

import java.util.function.Consumer;

public class Animation {
    private float from;
    private float to;
    private float current;
    private float duration; // in seconds
    private float elapsed = 0;
    private float delay = 0;
    private Easing easing = Easing.QUAD_OUT;

    private boolean running = false;
    private boolean finished = false;
    private boolean reversed = false;
    private boolean loop = false;
    private boolean yoyo = false; // ping-pong looping

    private Consumer<Float> onUpdate;
    private Runnable onComplete;
    private Runnable onStart;

    public Animation(float from, float to, float duration) {
        this.from = from;
        this.to = to;
        this.current = from;
        this.duration = duration;
    }

    public static Animation of(float from, float to, float duration) {
        return new Animation(from, to, duration);
    }

    public static Animation to(float to, float duration) {
        return new Animation(0, to, duration);
    }

    public void update(float delta) {
        if (!running || finished) return;

        // Handle delay
        if (delay > 0) {
            delay -= delta;
            if (delay > 0) return;
            delta = -delay; // remaining delta after delay
            delay = 0;
            if (onStart != null) onStart.run();
        }

        elapsed += delta;
        float progress = Math.min(elapsed / duration, 1.0f);

        if (reversed) {
            progress = 1.0f - progress;
        }

        float easedProgress = easing.apply(progress);

        if (reversed) {
            current = to + (from - to) * (1.0f - easedProgress);
        } else {
            current = from + (to - from) * easedProgress;
        }

        if (onUpdate != null) {
            onUpdate.accept(current);
        }

        if (elapsed >= duration) {
            if (loop) {
                elapsed = 0;
                if (yoyo) {
                    reversed = !reversed;
                }
            } else {
                finished = true;
                running = false;
                current = reversed ? from : to;
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        }
    }

    // Control methods
    public Animation start() {
        running = true;
        finished = false;
        elapsed = 0;
        current = from;
        if (delay <= 0 && onStart != null) {
            onStart.run();
        }
        return this;
    }

    public Animation stop() {
        running = false;
        return this;
    }

    public Animation reset() {
        elapsed = 0;
        current = from;
        finished = false;
        reversed = false;
        return this;
    }

    public Animation pause() {
        running = false;
        return this;
    }

    public Animation resume() {
        if (!finished) {
            running = true;
        }
        return this;
    }

    public Animation reverse() {
        reversed = !reversed;
        return this;
    }

    // Configuration (fluent API)
    public Animation from(float from) {
        this.from = from;
        this.current = from;
        return this;
    }

    public Animation to(float to) {
        this.to = to;
        return this;
    }

    public Animation duration(float duration) {
        this.duration = duration;
        return this;
    }

    public Animation delay(float delay) {
        this.delay = delay;
        return this;
    }

    public Animation easing(Easing easing) {
        this.easing = easing;
        return this;
    }

    public Animation loop(boolean loop) {
        this.loop = loop;
        return this;
    }

    public Animation yoyo(boolean yoyo) {
        this.yoyo = yoyo;
        if (yoyo) this.loop = true;
        return this;
    }

    // Callbacks
    public Animation onUpdate(Consumer<Float> onUpdate) {
        this.onUpdate = onUpdate;
        return this;
    }

    public Animation onComplete(Runnable onComplete) {
        this.onComplete = onComplete;
        return this;
    }

    public Animation onStart(Runnable onStart) {
        this.onStart = onStart;
        return this;
    }

    // Getters
    public float getValue() {
        return current;
    }

    public float getProgress() {
        return Math.min(elapsed / duration, 1.0f);
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isFinished() {
        return finished;
    }

    public float getFrom() {
        return from;
    }

    public float getTo() {
        return to;
    }
}

