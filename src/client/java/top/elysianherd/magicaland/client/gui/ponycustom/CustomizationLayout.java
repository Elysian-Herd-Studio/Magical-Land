package top.elysianherd.magicaland.client.gui.ponycustom;

public record CustomizationLayout(Rect preview, Rect model, Rect details, int tabSize) {
    public static final int PREVIEW_PADDING = 5;
    public static final int PREVIEW_BORDER = 2;

    public record Rect(int x, int y, int width, int height) {
        public int right() { return x + width; }
        public int bottom() { return y + height; }
        public Rect inset(int padding) {
            return new Rect(x + padding, y + padding, width - 2 * padding, height - 2 * padding);
        }
        public boolean contains(double px, double py) {
            return px >= x && px < right() && py >= y && py < bottom();
        }
    }

    public Rect tab(int index) {
        return new Rect(details.x() - tabSize + 1, details.y() + 4 + index * (tabSize + 2), tabSize, tabSize);
    }

    public static CustomizationLayout of(int x, int y, int width, int height) {
        int side = Math.max(25, Math.min(32, width / 16));
        int right = Math.max(158, Math.min(278, width * 46 / 100));
        int left = width - right - side - 4;
        Rect preview = new Rect(x, y, left, height);
        int insetX = PREVIEW_PADDING + PREVIEW_BORDER;
        Rect model = new Rect(x + insetX, y + 30, left - 2 * insetX, height - 34);
        Rect details = new Rect(x + width - right, y, right, height);
        return new CustomizationLayout(preview, model, details, side);
    }
}
