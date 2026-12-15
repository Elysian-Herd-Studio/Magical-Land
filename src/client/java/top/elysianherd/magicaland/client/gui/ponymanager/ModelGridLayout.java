package top.elysianherd.magicaland.client.gui.ponymanager;

public record ModelGridLayout(int width, int count, int columns, int cardWidth, int cardHeight, int rows) {
    private static final int GAP = 3;
    private static final int MIN_WIDTH = 54;
    private static final int MIN_HEIGHT = 48;

    public static ModelGridLayout of(int width, int height, int count) {
        width = Math.max(1, width);
        count = Math.max(0, count);
        int columns = Math.max(1, Math.min(3, (width + GAP) / (MIN_WIDTH + GAP)));
        int cardWidth = Math.max(1, (width - (columns - 1) * GAP) / columns);
        int cardHeight = Math.max(MIN_HEIGHT, Math.min(cardWidth + 8, (height - GAP) / 2));
        return new ModelGridLayout(width, count, columns, cardWidth, cardHeight, (count + columns - 1) / columns);
    }

    public int rowHeight() { return cardHeight + GAP; }
    public int height() { return Math.max(0, rows * rowHeight() - GAP); }
    public int x(int index) { return index % columns * (cardWidth + GAP); }
    public int y(int index) { return index / columns * rowHeight(); }

    public int indexAt(double x, double y) {
        if (x < 0 || y < 0 || x >= width || y >= height()) return -1;
        int column = (int) x / (cardWidth + GAP);
        int row = (int) y / rowHeight();
        if (column >= columns || x - column * (cardWidth + GAP) >= cardWidth
                || y - row * rowHeight() >= cardHeight) return -1;
        int index = row * columns + column;
        return index < count ? index : -1;
    }

    public int move(int index, int key) {
        if (count == 0) return -1;
        index = Math.max(0, Math.min(count - 1, index));
        return switch (key) {
            case 263 -> Math.max(0, index - 1);
            case 262 -> Math.min(count - 1, index + 1);
            case 265 -> index >= columns ? index - columns : index;
            case 264 -> index / columns < rows - 1 ? Math.min(count - 1, index + columns) : index;
            case 268 -> 0;
            case 269 -> count - 1;
            default -> index;
        };
    }
}
