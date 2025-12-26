package com.glideclient.launcher;

import com.glideclient.launcher.anim.Animations;
import com.glideclient.launcher.event.Event;
import com.glideclient.launcher.event.KeyEvent;
import com.glideclient.launcher.event.MouseEvent;
import com.glideclient.launcher.render.Skia;
import com.glideclient.launcher.render.Time;
import com.glideclient.launcher.types.KeyAction;
import com.glideclient.launcher.types.MouseAction;
import com.glideclient.launcher.types.MouseButton;
import com.glideclient.launcher.ui.Graphics;
import com.glideclient.launcher.util.Keys;
import com.glideclient.launcher.view.MainView;
import com.glideclient.launcher.view.View;
import com.glideclient.launcher.window.Input;
import com.glideclient.launcher.window.Window;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_KeyboardEvent;

import java.util.ArrayDeque;

public class App {
    private static final App INSTANCE = new App();
    public final Window window = new Window();
    public View currentView;

    public static ArrayDeque<Event> eventQueue = new ArrayDeque<>();

    public void run() {
        window.create();
        Graphics.init();
        Time.init();
        Input.init();

        setView(new MainView());

        window.loop();

        if (currentView != null) {
            currentView.cleanupView();
        }
        Graphics.cleanup();
        window.destroy();
    }

    public void render() {
        Time.update();

        int maxEventsPerFrame = 100;
        while (!eventQueue.isEmpty() && maxEventsPerFrame-- > 0) {
            Event event = eventQueue.poll();
            if (currentView != null) {
                currentView.eventView(event);
            }
        }

        Animations.update(Time.getDeltaTimeF());

        Skia.beginFrame();
        if (currentView != null) {
            currentView.renderView(Time.getDeltaTimeF());
        }
        Skia.endFrame();
    }

    public void handleEventsSDL(SDL_Event event) {
        switch (event.key().type()) {
            case SDLEvents.SDL_EVENT_QUIT -> {
                window.closeWindow();
            }
            case SDLEvents.SDL_EVENT_KEY_DOWN -> {
                SDL_KeyboardEvent keyEvent = event.key();
                eventQueue.add(new KeyEvent(Keys.fromCode(keyEvent.key()), KeyAction.PRESSED));

                Input.setKey(keyEvent.key(), true);
            }
            case SDLEvents.SDL_EVENT_KEY_UP -> {
                SDL_KeyboardEvent keyEvent = event.key();
                eventQueue.add(new KeyEvent(Keys.fromCode(keyEvent.key()), KeyAction.RELEASED));

                Input.setKey(keyEvent.key(), false);
            }
            case SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN -> {
                var mouseEvent = event.button();
                eventQueue.add(new MouseEvent.Button(
                        MouseButton.fromCode(mouseEvent.button()),
                        MouseAction.PRESS
                ));

                Input.setButton(mouseEvent.button(), true);
            }

            case SDLEvents.SDL_EVENT_MOUSE_BUTTON_UP -> {
                var mouseEvent = event.button();
                eventQueue.add(new MouseEvent.Button(
                        MouseButton.fromCode(mouseEvent.button()),
                        MouseAction.RELEASE
                ));

                Input.setButton(mouseEvent.button(), false);
            }
            case SDLEvents.SDL_EVENT_MOUSE_MOTION -> {
                var mouseEvent = event.motion();
                eventQueue.add(new MouseEvent.Move(
                        mouseEvent.x(),
                        mouseEvent.y()
                ));

                Input.setMousePosition(mouseEvent.x(), mouseEvent.y());
            }
            case SDLEvents.SDL_EVENT_MOUSE_WHEEL -> {
                var mouseEvent = event.wheel();
                eventQueue.add(new MouseEvent.Scroll(
                        mouseEvent.x(),
                        mouseEvent.y()
                ));
            }
        }
    }

    public void setView(View view) {
        if (currentView != null) {
            currentView.cleanupView();
        }
        currentView = view;
        if (currentView != null) {
            currentView.initView();
        }
    }

    public static App getInstance() {
        return INSTANCE;
    }
}
