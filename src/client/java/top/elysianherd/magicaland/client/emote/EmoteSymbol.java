package top.elysianherd.magicaland.client.emote;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

public enum EmoteSymbol {
    QUESTION("0111110", "1100011", "1100011", "0000111", "0001110",
            "0011100", "0011000", "0000000", "0011000", "0011000"),
    ALERT("01110", "01110", "01110", "01110", "01110", "01110", "00100", "00000", "01110", "01110"),
    SIX("0011110", "0111110", "1100000", "1100000", "1111110", "1111111", "1100011", "1100011", "1111111", "0111110"),
    SEVEN("1111111", "1111111", "0000011", "0000111", "0001110", "0001100", "0011100", "0011000", "0111000", "0110000"),
    WAVE("00001111", "00111000", "01100000", "01000011", "11001110", "10011000", "10010000", "00110000"),
    NOD("0001000", "0011100", "0111110", "0001000", "0001000", "0111110", "0011100", "0001000"),
    SHAKE("001000100", "011000110", "111111111", "011000110", "001000100"),
    NOTE("00111111", "00100001", "00100001", "00100001", "01100011", "11100111", "11000110");

    private static final int RIM = 0xFF785500, AMBER = 0xFFFAB101, GLINT = 0xFFFFF4D1;
    private final String[] rows;

    EmoteSymbol(String... rows) { this.rows = rows; }

    public int height() { return rows.length; }

    // 原点在图案底边中心，界面和头顶标记都使用向上的 Y 轴。
    public void draw(VertexConsumer out, Matrix4f matrix, boolean world) {
        for (int layer = 0; layer < 3; layer++) {
            for (int row = 0; row < rows.length; row++) {
                String line = rows[row];
                float y = rows.length - row - 1;
                for (int i = 0; i < line.length(); i++) {
                    if (line.charAt(i) == '0') continue;
                    float x = i - line.length() * .5f;
                    if (layer == 0) {
                        quad(out, matrix, x - .37f, y - .95f, x + 1.77f, y + 1.19f, -.3f, RIM, world);
                        quad(out, matrix, x - .48f, y - .48f, x + 1.48f, y + 1.48f, -.15f, RIM, world);
                    } else if (layer == 1) {
                        quad(out, matrix, x, y, x + 1, y + 1, 0, AMBER, world);
                    } else if (row == 0 || rows[row - 1].charAt(i) == '0') {
                        quad(out, matrix, x, y + .7f, x + 1, y + 1, .08f, GLINT, world);
                    }
                }
            }
        }
    }

    private static void quad(VertexConsumer out, Matrix4f matrix,
            float x0, float y0, float x1, float y1, float z, int color, boolean world) {
        vertex(out, matrix, x0, y0, z, color, world);
        vertex(out, matrix, x1, y0, z, color, world);
        vertex(out, matrix, x1, y1, z, color, world);
        vertex(out, matrix, x0, y1, z, color, world);
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, float x, float y, float z, int color, boolean world) {
        out.vertex(matrix, x, y, z).color(color);
        if (world) out.light(0xF000F0);
        out.next();
    }
}
