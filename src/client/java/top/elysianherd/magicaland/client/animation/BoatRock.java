package top.elysianherd.magicaland.client.animation;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** 横摇和纵摇用角度，升沉用模型像素。前后座共用船体曲线。 */
record BoatRock(double roll, double pitch, double bob) {
    private static final Map<String, double[][]> TRACKS = load();

    static BoatRock sample(List<BoatMotion.Layer> layers) {
        double roll = 0, pitch = 0, bob = 0;
        for (var layer : layers) {
            String clip = switch (layer.clip()) {
                case "raft_solo_sail", "raft_front_sail", "raft_back_sail" -> "raft_sail";
                case "raft_solo_cruise", "raft_front_cruise", "raft_back_cruise" -> "raft_cruise";
                case "raft_solo_pivot", "raft_front_pivot", "raft_back_pivot" -> "raft_pivot";
                case "raft_solo_rest", "raft_front_rest", "raft_back_rest",
                        "raft_solo_peek", "raft_front_peek", "raft_back_peek",
                        "raft_solo_nap", "raft_front_nap", "raft_back_nap" -> "raft_idle";
                case "boat_front_sail", "boat_back_sail" -> "boat_sail";
                case "boat_back" -> "boat_front";
                case "boat_back_peek" -> "boat_front_peek";
                case "boat_back_nap" -> "boat_front_nap";
                default -> layer.clip();
            };
            double[][] keys = TRACKS.get(clip);
            if (keys == null || layer.weight() <= 0) continue;
            int lo = 0, hi = keys.length - 1;
            while (hi - lo > 1) {
                int mid = (hi + lo) >>> 1;
                if (keys[mid][0] <= layer.seconds()) lo = mid;
                else hi = mid;
            }
            double[] a = keys[lo], b = keys[hi];
            double u = Math.max(0, Math.min(1, (layer.seconds() - a[0]) / (b[0] - a[0])));
            double w0 = (1 - u) * layer.weight(), w1 = u * layer.weight();
            roll += (a[1] * w0 + b[1] * w1) * (layer.mirror() ? -1 : 1);
            pitch += a[2] * w0 + b[2] * w1;
            bob += a[3] * w0 + b[3] * w1;
        }
        return new BoatRock(roll, pitch, bob);
    }

    private static Map<String, double[][]> load() {
        try (var input = BoatRock.class.getResourceAsStream("/assets/magicaland/boat_rock.json")) {
            if (input == null) return Map.of();
            var type = new TypeToken<Map<String, double[][]>>() {}.getType();
            return new Gson().fromJson(new InputStreamReader(input, StandardCharsets.UTF_8), type);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取船体动画", e);
        }
    }
}
