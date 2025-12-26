package com.glideclient.launcher.view;

import com.glideclient.launcher.event.Event;
import com.glideclient.launcher.event.MouseEvent;
import com.glideclient.launcher.types.Rect;
import com.glideclient.launcher.window.Input;
import io.github.humbleui.skija.Canvas;

import java.util.ArrayList;
import java.util.List;

public abstract class Widget {
    protected Rect bounds;
    protected boolean visible = true;
    protected boolean enabled = true;
    protected boolean hovered = false;
    protected boolean focused = false;
    protected Widget parent = null;
    protected final List<Widget> children = new ArrayList<>();

    public Widget(Rect bounds) {
        this.bounds = bounds;
    }

    public Widget(float x, float y, float width, float height) {
        this.bounds = new Rect(x, y, width, height);
    }

    // Override these in subclasses
    public abstract void render(float delta);

    public void onMouseEnter() {}
    public void onMouseExit() {}
    public void onMouseClick(MouseEvent.Button event) {}
    public void onMouseScroll(MouseEvent.Scroll event) {}
    public void onFocus() {}
    public void onBlur() {}

    public final void draw(float delta) {
        if (!visible) return;
        boolean wasHovered = hovered;
        hovered = containsPoint((float) Input.getMouseX(), (float) Input.getMouseY());

        if (hovered && !wasHovered) {
            onMouseEnter();
        } else if (!hovered && wasHovered) {
            onMouseExit();
        }

        render(delta);

        for (Widget child : children) {
            child.draw(delta);
        }
    }

    public void handleEvent(Event event) {
        if (!visible || !enabled) return;

        for (int i = children.size() - 1; i >= 0; i--) {
            children.get(i).handleEvent(event);
        }

        if (event instanceof MouseEvent) {
            if (hovered && event instanceof MouseEvent.Button btn) {
                onMouseClick(btn);
            } else if (hovered && event instanceof MouseEvent.Scroll scroll) {
                onMouseScroll(scroll);
            }
        }
    }

    public boolean containsPoint(float px, float py) {
        float absX = getAbsoluteX();
        float absY = getAbsoluteY();
        return px >= absX && px <= absX + bounds.width() && py >= absY && py <= absY + bounds.height();
    }

    public float getAbsoluteX() {
        return parent != null ? parent.getAbsoluteX() + bounds.x() : bounds.x();
    }

    public float getAbsoluteY() {
        return parent != null ? parent.getAbsoluteY() + bounds.y() : bounds.y();
    }

    public void addChild(Widget child) {
        child.parent = this;
        children.add(child);
    }

    public void removeChild(Widget child) {
        child.parent = null;
        children.remove(child);
    }

    public void clearChildren() {
        for (Widget child : children) {
            child.parent = null;
        }
        children.clear();
    }

    public Rect getBounds() { return bounds; }
    public float getX() { return bounds.x(); }
    public float getY() { return bounds.y(); }
    public float getWidth() { return bounds.width(); }
    public float getHeight() { return bounds.height(); }
    public boolean isVisible() { return visible; }
    public boolean isEnabled() { return enabled; }
    public boolean isHovered() { return hovered; }
    public boolean isFocused() { return focused; }

    public Widget setBounds(Rect bounds) { this.bounds = bounds; return this; }
    public Widget setX(float x) { this.bounds = new Rect(x, bounds.y(), bounds.width(), bounds.height()); return this; }
    public Widget setY(float y) { this.bounds = new Rect(bounds.x(), y, bounds.width(), bounds.height()); return this; }
    public Widget setPosition(float x, float y) { this.bounds = new Rect(x, y, bounds.width(), bounds.height()); return this; }
    public Widget setWidth(float width) { this.bounds = new Rect(bounds.x(), bounds.y(), width, bounds.height()); return this; }
    public Widget setHeight(float height) { this.bounds = new Rect(bounds.x(), bounds.y(), bounds.width(), height); return this; }
    public Widget setSize(float width, float height) { this.bounds = new Rect(bounds.x(), bounds.y(), width, height); return this; }
    public Widget setVisible(boolean visible) { this.visible = visible; return this; }
    public Widget setEnabled(boolean enabled) { this.enabled = enabled; return this; }

    public Widget setFocused(boolean focused) {
        if (this.focused != focused) {
            this.focused = focused;
            if (focused) onFocus();
            else onBlur();
        }
        return this;
    }
}
