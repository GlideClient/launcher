package com.glideclient.launcher.event;

import com.glideclient.launcher.types.MouseButton;
import com.glideclient.launcher.types.MouseAction;

public non-sealed class MouseEvent extends Event {
    public static class Button extends MouseEvent {
        public MouseButton button;
        public MouseAction state;

        public Button(MouseButton button, MouseAction state) {
            this.button = button;
            this.state = state;
        }
    }

    public static class Move extends MouseEvent {
        public double xPos;
        public double yPos;

        public Move(double xPos, double yPos) {
            this.xPos = xPos;
            this.yPos = yPos;
        }
    }

    public static class Scroll extends MouseEvent {
        public double xOffset;
        public double yOffset;

        public Scroll(double xOffset, double yOffset) {
            this.xOffset = xOffset;
            this.yOffset = yOffset;
        }
    }
}
