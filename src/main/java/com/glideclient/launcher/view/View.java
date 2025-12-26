package com.glideclient.launcher.view;

import com.glideclient.launcher.event.Event;

import java.util.ArrayList;
import java.util.List;

public abstract class View {
    public abstract void initView();
    public abstract void renderView(float delta);
    public abstract void eventView(Event event);
    public abstract void cleanupView();

    public void renderWidgets(List<Widget> widgets, float delta) {
        for (Widget widget : widgets) {
            widget.draw(delta);
        }
    }

    public void eventWidgets(List<Widget> widgets, Event event) {
        for (Widget widget : widgets) {
            widget.handleEvent(event);
        }
    }
}
