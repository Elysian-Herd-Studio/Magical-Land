package top.elysianherd.magicaland.bodypaint;

import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Base64;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class BodyPaintData {
    public static final int SIZE = 256;
    public static final int CAPACITY = SIZE * SIZE;
    public static final int MAX_LENGTH = 7800;
    private static final String VERSION = "1.";
    private static final int LIMIT = (MAX_LENGTH - VERSION.length()) * 3 / 4;

    private BodyPaintData() {}

    // 每段记录起点、长度减一和 RGB。空白区域省略，超出同步预算返回 null。
    public static String encode(int[] pixels) {
        if (pixels.length != CAPACITY) throw new IllegalArgumentException("Invalid body paint size");
        byte[] data = new byte[512];
        int size = 0;
        for (int i = 0; i < pixels.length;) {
            int start = i, color = pixels[i++];
            if (color == 0) continue;
            if ((color >>> 24) != 255) throw new IllegalArgumentException("Invalid body paint alpha");
            while (i < pixels.length && pixels[i] == color) i++;
            int length = i - start - 1;
            if (size + 7 > data.length) data = Arrays.copyOf(data, data.length * 2);
            data[size++] = (byte) (start >>> 8);
            data[size++] = (byte) start;
            data[size++] = (byte) (length >>> 8);
            data[size++] = (byte) length;
            data[size++] = (byte) (color >>> 16);
            data[size++] = (byte) (color >>> 8);
            data[size++] = (byte) color;
        }
        if (size == 0) return "";
        Deflater encoder = new Deflater(Deflater.BEST_SPEED);
        try {
            encoder.setInput(data, 0, size);
            encoder.finish();
            byte[] packed = new byte[LIMIT + 1];
            int written = encoder.deflate(packed);
            if (!encoder.finished() || written > LIMIT) return null;
            return VERSION + Base64.getEncoder().withoutPadding().encodeToString(Arrays.copyOf(packed, written));
        } finally {
            encoder.end();
        }
    }

    public static int[] decode(String data) {
        int[] pixels = new int[CAPACITY];
        if (data != null && !data.isEmpty()) unpack(data, pixels);
        return pixels;
    }

    private static void unpack(String data, int[] pixels) {
        if (!data.startsWith(VERSION) || data.length() > MAX_LENGTH)
            throw new IllegalArgumentException("Invalid body paint version or length");
        byte[] packed = Base64.getDecoder().decode(data.substring(VERSION.length()));
        Inflater decoder = new Inflater();
        try {
            decoder.setInput(packed);
            int cursor = 0;
            byte[] buffer = new byte[7 * 128];
            do {
                int n = decoder.inflate(buffer);
                if (n == 0 || n % 7 != 0) throw new IllegalArgumentException("Truncated body paint");
                for (int i = 0; i < n; i += 7) {
                    int start = (buffer[i] & 255) << 8 | buffer[i + 1] & 255;
                    int length = ((buffer[i + 2] & 255) << 8 | buffer[i + 3] & 255) + 1;
                    if (start < cursor || start + length > CAPACITY)
                        throw new IllegalArgumentException("Invalid body paint run");
                    cursor = start + length;
                    if (pixels != null) {
                        int color = 0xff000000 | (buffer[i + 4] & 255) << 16
                                | (buffer[i + 5] & 255) << 8 | buffer[i + 6] & 255;
                        Arrays.fill(pixels, start, cursor, color);
                    }
                }
            } while (!decoder.finished());
            if (decoder.getRemaining() != 0) throw new IllegalArgumentException("Excess body paint data");
        } catch (DataFormatException e) {
            throw new IllegalArgumentException("Invalid body paint compression", e);
        } finally {
            decoder.end();
        }
    }

    public static String sanitize(String data) {
        if (data == null || data.isEmpty()) return "";
        try {
            unpack(data, null);
            return data;
        } catch (IllegalArgumentException ignored) {
            return "";
        }
    }

    public static boolean isValidModel(JsonObject model) {
        var field = model.get("bodyPaint");
        if (field == null) return true;
        if (!field.isJsonPrimitive() || !field.getAsJsonPrimitive().isString()) return false;
        String data = field.getAsString();
        return data.equals(sanitize(data));
    }
}
