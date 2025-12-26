package com.glideclient.launcher.types;

public enum Alignment {
    START,
    CENTER,
    END;

    public static class Horizontal {
        public static final Alignment LEFT = Alignment.START;
        public static final Alignment CENTER = Alignment.CENTER;
        public static final Alignment RIGHT = Alignment.END;
    }

    public static class Vertical {
        public static final Alignment TOP = Alignment.START;
        public static final Alignment CENTER = Alignment.CENTER;
        public static final Alignment BOTTOM = Alignment.END;
    }
}

