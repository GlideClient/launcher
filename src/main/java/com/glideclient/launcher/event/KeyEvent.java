package com.glideclient.launcher.event;

import com.glideclient.launcher.types.Key;
import com.glideclient.launcher.types.KeyAction;

public non-sealed class KeyEvent extends Event {
    public Key key;
    public KeyAction state;

    public KeyEvent(Key key, KeyAction state) {
        this.key = key;
        this.state = state;
    }
}
