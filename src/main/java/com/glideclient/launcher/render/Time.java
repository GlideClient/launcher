package com.glideclient.launcher.render;

public class Time {
    private static final double NANOS_TO_SECONDS = 1_000_000_000.0;

    private static long startTime;
    private static long lastFrameTime;
    private static double deltaTime;

    private static int frameCount;
    private static int fps;
    private static long lastFpsTime;

    public static void init() {
        startTime = System.nanoTime();
        lastFrameTime = startTime;
        lastFpsTime = startTime;
        frameCount = 0;
        fps = 0;
    }

    public static void update() {
        long currentTime = System.nanoTime();
        deltaTime = (currentTime - lastFrameTime) / NANOS_TO_SECONDS;
        lastFrameTime = currentTime;

        frameCount++;
        if (currentTime - lastFpsTime >= NANOS_TO_SECONDS) {
            fps = frameCount;
            frameCount = 0;
            lastFpsTime = currentTime;
        }
    }

    public static double getDeltaTime() {
        return deltaTime;
    }

    public static float getDeltaTimeF() {
        return (float) deltaTime;
    }

    public static int getFps() {
        return fps;
    }

    public static double getTime() {
        return (System.nanoTime() - startTime) / NANOS_TO_SECONDS;
    }
}
