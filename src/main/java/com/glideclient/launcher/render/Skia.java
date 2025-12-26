package com.glideclient.launcher.render;

import com.glideclient.launcher.window.Window;
import io.github.humbleui.skija.*;
import org.lwjgl.opengl.GL33C;

public class Skia {
    private static BackendRenderTarget backendRenderTarget;
    private static DirectContext context;
    private static Surface surface;
    private static Canvas canvas;

    public static void init() {
        context = DirectContext.makeGL();
        backendRenderTarget = BackendRenderTarget.makeGL(Window.WINDOW_WIDTH, Window.WINDOW_HEIGHT, 4, 8, 0, GL33C.GL_RGBA8);
        surface = Surface.wrapBackendRenderTarget(context, backendRenderTarget, SurfaceOrigin.BOTTOM_LEFT, ColorType.RGBA_8888, ColorSpace.getSRGB());
        canvas = surface.getCanvas();
    }

    public static void beginFrame() {
        context.resetGLAll();
        canvas.clear(0);
    }

    public static void endFrame() {
        context.flushAndSubmit(surface);
    }

    public static void cleanup() {
        surface.close();
        backendRenderTarget.close();
        context.close();
    }

    public static Canvas getCanvas() {
        return canvas;
    }
}
