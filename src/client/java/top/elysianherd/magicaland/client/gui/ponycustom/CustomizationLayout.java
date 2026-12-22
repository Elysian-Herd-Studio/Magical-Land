package top.elysianherd.magicaland.client.gui.ponycustom;

public record CustomizationLayout(Rect preview, Rect model, Rect details, int tabSize) {
    public record Rect(int x, int y, int width, int height) {
        public int right() { return x + width; }
        public int bottom() { return y + height; }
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
        Rect model = new Rect(x + 4, y + 30, left - 8, height - 34);
        Rect details = new Rect(x + width - right, y, right, height);
        return new CustomizationLayout(preview, model, details, side);
    }
}
