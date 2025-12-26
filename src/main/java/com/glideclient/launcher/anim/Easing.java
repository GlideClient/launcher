package com.glideclient.launcher.anim;

public enum Easing {
    LINEAR(t -> t),

    // Sine
    SINE_IN(t -> 1 - Math.cos((t * Math.PI) / 2)),
    SINE_OUT(t -> Math.sin((t * Math.PI) / 2)),
    SINE_IN_OUT(t -> -(Math.cos(Math.PI * t) - 1) / 2),

    // Quad
    QUAD_IN(t -> t * t),
    QUAD_OUT(t -> 1 - (1 - t) * (1 - t)),
    QUAD_IN_OUT(t -> t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2),

    // Cubic
    CUBIC_IN(t -> t * t * t),
    CUBIC_OUT(t -> 1 - Math.pow(1 - t, 3)),
    CUBIC_IN_OUT(t -> t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2),

    // Quart
    QUART_IN(t -> t * t * t * t),
    QUART_OUT(t -> 1 - Math.pow(1 - t, 4)),
    QUART_IN_OUT(t -> t < 0.5 ? 8 * t * t * t * t : 1 - Math.pow(-2 * t + 2, 4) / 2),

    // Quint
    QUINT_IN(t -> t * t * t * t * t),
    QUINT_OUT(t -> 1 - Math.pow(1 - t, 5)),
    QUINT_IN_OUT(t -> t < 0.5 ? 16 * t * t * t * t * t : 1 - Math.pow(-2 * t + 2, 5) / 2),

    // Expo
    EXPO_IN(t -> t == 0 ? 0 : Math.pow(2, 10 * t - 10)),
    EXPO_OUT(t -> t == 1 ? 1 : 1 - Math.pow(2, -10 * t)),
    EXPO_IN_OUT(t -> t == 0 ? 0 : t == 1 ? 1 : t < 0.5
            ? Math.pow(2, 20 * t - 10) / 2
            : (2 - Math.pow(2, -20 * t + 10)) / 2),

    // Circ
    CIRC_IN(t -> 1 - Math.sqrt(1 - Math.pow(t, 2))),
    CIRC_OUT(t -> Math.sqrt(1 - Math.pow(t - 1, 2))),
    CIRC_IN_OUT(t -> t < 0.5
            ? (1 - Math.sqrt(1 - Math.pow(2 * t, 2))) / 2
            : (Math.sqrt(1 - Math.pow(-2 * t + 2, 2)) + 1) / 2),

    // Back (overshoot)
    BACK_IN(t -> {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return c3 * t * t * t - c1 * t * t;
    }),
    BACK_OUT(t -> {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    }),
    BACK_IN_OUT(t -> {
        double c1 = 1.70158;
        double c2 = c1 * 1.525;
        return t < 0.5
                ? (Math.pow(2 * t, 2) * ((c2 + 1) * 2 * t - c2)) / 2
                : (Math.pow(2 * t - 2, 2) * ((c2 + 1) * (t * 2 - 2) + c2) + 2) / 2;
    }),

    // Elastic
    ELASTIC_IN(t -> {
        double c4 = (2 * Math.PI) / 3;
        return t == 0 ? 0 : t == 1 ? 1 : -Math.pow(2, 10 * t - 10) * Math.sin((t * 10 - 10.75) * c4);
    }),
    ELASTIC_OUT(t -> {
        double c4 = (2 * Math.PI) / 3;
        return t == 0 ? 0 : t == 1 ? 1 : Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * c4) + 1;
    }),
    ELASTIC_IN_OUT(t -> {
        double c5 = (2 * Math.PI) / 4.5;
        return t == 0 ? 0 : t == 1 ? 1 : t < 0.5
                ? -(Math.pow(2, 20 * t - 10) * Math.sin((20 * t - 11.125) * c5)) / 2
                : (Math.pow(2, -20 * t + 10) * Math.sin((20 * t - 11.125) * c5)) / 2 + 1;
    }),

    // Bounce
    BOUNCE_OUT(t -> {
        double n1 = 7.5625;
        double d1 = 2.75;
        if (t < 1 / d1) {
            return n1 * t * t;
        } else if (t < 2 / d1) {
            t -= 1.5 / d1;
            return n1 * t * t + 0.75;
        } else if (t < 2.5 / d1) {
            t -= 2.25 / d1;
            return n1 * t * t + 0.9375;
        } else {
            t -= 2.625 / d1;
            return n1 * t * t + 0.984375;
        }
    }),
    BOUNCE_IN(t -> 1 - BOUNCE_OUT.apply(1 - t)),
    BOUNCE_IN_OUT(t -> t < 0.5
            ? (1 - BOUNCE_OUT.apply(1 - 2 * t)) / 2
            : (1 + BOUNCE_OUT.apply(2 * t - 1)) / 2);

    private final EasingFunction function;

    Easing(EasingFunction function) {
        this.function = function;
    }

    public double apply(double t) {
        return function.apply(Math.max(0, Math.min(1, t)));
    }

    public float apply(float t) {
        return (float) apply((double) t);
    }

    @FunctionalInterface
    private interface EasingFunction {
        double apply(double t);
    }
}

