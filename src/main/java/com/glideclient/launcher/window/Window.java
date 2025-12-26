package com.glideclient.launcher.window;

import com.glideclient.launcher.App;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_WindowEvent;
import org.lwjgl.system.Callback;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

import static org.lwjgl.sdl.SDLError.SDL_GetError;
import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLHints.SDL_SetHint;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLProperties.*;
import static org.lwjgl.sdl.SDLStdinc.SDL_SetMemoryFunctions;
import static org.lwjgl.sdl.SDLStdinc.nSDL_GetMemoryFunctions;
import static org.lwjgl.sdl.SDLTimer.SDL_Delay;
import static org.lwjgl.sdl.SDLVideo.*;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.system.MemoryUtil.*;

public class Window {
    private long window;
    private long glContext;

    private boolean running = true;

    public static int WINDOW_WIDTH = 840;
    public static int WINDOW_HEIGHT = 480;

    public void create() {
        SDL_SetMemoryFunctions(
                MemoryUtil::nmemAllocChecked,
                MemoryUtil::nmemCallocChecked,
                MemoryUtil::nmemReallocChecked,
                MemoryUtil::nmemFree
        );

        checkSdlError(SDL_SetAppMetadata("Glide Launcher", "1.0", "com.glideclient.launcher"));

        var isWayland = "wayland".equalsIgnoreCase(System.getenv("XDG_SESSION_TYPE"));

        if (isWayland) {
            SDL_SetHint("SDL_VIDEO_DRIVER", "x11");
        }

        if (!SDL_Init(SDL_INIT_VIDEO)) {
            throw new IllegalStateException("Unable to initialize SDL: " + SDL_GetError());
        }

        int props = SDL_CreateProperties();
        checkSdlError(SDL_SetNumberProperty(props, SDL_PROP_WINDOW_CREATE_X_NUMBER, SDL_WINDOWPOS_CENTERED));
        checkSdlError(SDL_SetNumberProperty(props, SDL_PROP_WINDOW_CREATE_Y_NUMBER, SDL_WINDOWPOS_CENTERED));
        checkSdlError(SDL_SetNumberProperty(props, SDL_PROP_WINDOW_CREATE_WIDTH_NUMBER, WINDOW_WIDTH));
        checkSdlError(SDL_SetNumberProperty(props, SDL_PROP_WINDOW_CREATE_HEIGHT_NUMBER, WINDOW_HEIGHT));
        checkSdlError(SDL_SetStringProperty(props, SDL_PROP_WINDOW_CREATE_TITLE_STRING, "Glide Launcher"));
        checkSdlError(SDL_SetBooleanProperty(props, SDL_PROP_WINDOW_CREATE_OPENGL_BOOLEAN, true));
        checkSdlError(SDL_SetBooleanProperty(props, SDL_PROP_WINDOW_CREATE_BORDERLESS_BOOLEAN, true));
        checkSdlError(SDL_SetBooleanProperty(props, SDL_PROP_WINDOW_CREATE_RESIZABLE_BOOLEAN, false));


        checkSdlError(SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_CORE));
        checkSdlError(SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 3));
        checkSdlError(SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 3));
        checkSdlError(SDL_GL_SetAttribute(SDL_GL_DOUBLEBUFFER, 1));
        checkSdlError(SDL_GL_SetAttribute(SDL_GL_DEPTH_SIZE, 24));
        checkSdlError(SDL_GL_SetAttribute(SDL_GL_STENCIL_SIZE, 8));

        window = checkSdlError(SDL_CreateWindowWithProperties(props));
        SDL_DestroyProperties(props);

        SDL_SetWindowMinimumSize(window, WINDOW_WIDTH, WINDOW_HEIGHT);

        checkSdlError(SDL_GL_LoadLibrary((ByteBuffer) null));

        glContext = checkSdlError(SDL_GL_CreateContext(window));

        checkSdlError(SDL_GL_MakeCurrent(window, glContext));

        Configuration.OPENGL_EXPLICIT_INIT.set(true);
        GL.create(SDLVideo::SDL_GL_GetProcAddress);
        GL.createCapabilities(MemoryUtil::memCallocPointer);

        checkSdlError(SDL_GL_SetSwapInterval(1));
        SDL_ShowWindow(window);
        SDL_PumpEvents();
        SDL_Delay(1);
    }

    public void loop() {
        SDL_SetEventFilter((userdata, event) -> {
            SDL_Event e = SDL_Event.create(event);
            return switch (e.type()) {
                case SDL_EVENT_WINDOW_PIXEL_SIZE_CHANGED, SDL_EVENT_WINDOW_METAL_VIEW_RESIZED -> {
                    SDL_WindowEvent we = e.window();
                    // resize
                    yield false;
                }
                case SDL_EVENT_WINDOW_EXPOSED -> {
                    App.getInstance().render();
                    checkSdlError(SDL_GL_SwapWindow(window));
                    yield false;
                }
                default -> true;
            };
        }, NULL);

        try (MemoryStack stack = stackPush()) {
            SDL_Event event = SDL_Event.calloc(stack);
            while (running) {
                while (SDL_PollEvent(event)) {
                    App.getInstance().handleEventsSDL(event);
                }

                App.getInstance().render();
                checkSdlError(SDL_GL_SwapWindow(window));
            }
        }
    }

    public void closeWindow() {
        running = false;
    }

    public void destroy() {
        memFree(GL.getCapabilities().getAddressBuffer());
        GL.setCapabilities(null);
        GL.destroy();
        if (glContext != NULL) {
            SDL_GL_DestroyContext(glContext);
            SDL_GL_UnloadLibrary();
            glContext = NULL;
        }

        if (window != NULL) {
            SDL_DestroyWindow(window);
            window = NULL;
        }

        try (MemoryStack stack = stackPush()) {
            PointerBuffer pp = stack.mallocPointer(1);
            if (SDL_GetEventFilter(pp, null)) {
                Callback.free(pp.get(0));
            }
        }

        if (SDL_WasInit(SDL_INIT_VIDEO) != 0) {
            SDL_QuitSubSystem(SDL_INIT_VIDEO);
        }
        SDL_Quit();

        try (MemoryStack stack = stackPush()) {
            PointerBuffer funcs = stack.mallocPointer(4);

            nSDL_GetMemoryFunctions(
                    memAddress(funcs, 0),
                    memAddress(funcs, 1),
                    memAddress(funcs, 2),
                    memAddress(funcs, 3)
            );

            for (int i = 0; i < 4; i++) {
                Callback.free(funcs.get(i));
            }
        }
    }

    private static void checkSdlError(boolean success) {
        if (!success) {
            throw new IllegalStateException("SDL error encountered: " + SDL_GetError());
        }
    }

    private static long checkSdlError(long resultPointer) {
        if (resultPointer == 0) {
            throw new IllegalStateException("SDL error encountered: " + SDL_GetError());
        }
        return resultPointer;
    }

    public long getWindow() {
        return window;
    }
}
