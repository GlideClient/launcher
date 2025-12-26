package com.glideclient.launcher.window;

import com.glideclient.launcher.types.Float2;
import com.glideclient.launcher.types.Key;
import com.glideclient.launcher.types.MouseButton;
import com.glideclient.launcher.util.Keys;

import java.util.Map;
import java.util.stream.Collectors;

public class Input {
    private static Map<Key, Boolean> keys;
    private static final boolean[] buttons = new boolean[256];

    private static double mouseX = 0;
    private static double mouseY = 0;

    public static void init() {
        keys = Keys.SDL_KEY_MAP.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getValue,
                        e -> false
                ));
    }

    public static void setKey(int keyCode, boolean pressed) {
        keys.put(Keys.fromCode(keyCode), pressed);
    }

    public static boolean keyPressed(Key key) {
        Boolean pressed = keys.get(key);
        if (pressed != null) {
            return pressed;
        }
        return false;
    }

    public static void setButton(int buttonCode, boolean pressed) {
        if (buttonCode >= 0 && buttonCode < buttons.length) {
            buttons[buttonCode] = pressed;
        }
    }

    public static boolean buttonPressed(MouseButton button) {
        if (button.toCode() >= 0 && button.toCode() < buttons.length) {
            return buttons[button.toCode()];
        }
        return false;
    }

    public static void setMousePosition(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    public static double getMouseX() {
        return mouseX;
    }

    public static double getMouseY() {
        return mouseY;
    }

    public static Float2 getMousePosition() {
        return new Float2((float) mouseX, (float) mouseY);
    }
}
