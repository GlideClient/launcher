package com.glideclient.launcher.types;

public enum MouseButton {
    LEFT,
    RIGHT,
    MIDDLE,
    BUTTON4,
    BUTTON5;

    public static MouseButton fromCode(int button) {
        return switch (button) {
            case 1 -> LEFT;
            case 2 -> RIGHT;
            case 3 -> MIDDLE;
            case 4 -> BUTTON4;
            case 5 -> BUTTON5;
            default -> throw new IllegalArgumentException("Unknown mouse button: " + button);
        };
    }

    public int toCode() {
        return switch (this) {
            case LEFT -> 0;
            case RIGHT -> 1;
            case MIDDLE -> 2;
            case BUTTON4 -> 3;
            case BUTTON5 -> 4;
        };
    }
}
