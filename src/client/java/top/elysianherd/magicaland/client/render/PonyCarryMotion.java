package top.elysianherd.magicaland.client.render;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.UseAnim;

/** 以玩家 tick 驱动交接，渲染和蹄声读取同一份状态。 */
final class PonyCarryMotion {
    record Transfer(boolean left, float raise, float dip, float weight, float lock, float release) {
        static final Transfer NONE = new Transfer(false, 0, 0, 0, 0, -1);
        static Transfer bow(boolean left) { return new Transfer(left, 1, 0, 1, 1, -1); }
    }

    record Meal(InteractionHand hand, UseAnim action, float ticks, int duration, int firstBite,
                float open, float reach, float finish, boolean completed) {
        static final Meal NONE = new Meal(null, UseAnim.NONE, 0, 1, 0, 0, 0, 0, false);

        static Meal active(InteractionHand hand, UseAnim action, float ticks, int duration, boolean snack) {
            // 原版在扣除使用时间前播放咀嚼声，渲染读到的是扣除后的时间。
            int wait = snack ? 0 : 7;
            int first = wait + Math.floorMod(duration - wait, 4) + 1;
            return new Meal(hand, action, ticks, duration, first, smooth(ticks, 1, 3.45f),
                    smooth(ticks, 1.45f, 3.85f), 0, false);
        }

        private static float waitAfterUse(boolean drink, boolean done) {
            return !done ? 0 : drink ? .28f : .19f;
        }

        float flightLift() {
            float up = smooth(ticks, 0, Math.min(7.6f, duration * .38f));
            float wait = waitAfterUse(action == UseAnim.DRINK, completed);
            return up * (1 - smooth(finish, wait, wait + .39f));
        }

        Meal release(float age, boolean flying) {
            boolean drink = action == UseAnim.DRINK;
            boolean done = ticks >= duration - 1;
            float end = drink ? .315f : .35f;
            float durationOut = flying ? waitAfterUse(drink, done) + .39f : drink || !done ? end : .52f;
            if (age >= durationOut) return NONE;
            float stop = Math.min(ticks + 1, duration);
            float spread = smooth(stop, 1, 3.45f);
            float distance = smooth(stop, 1.45f, 3.85f);
            return new Meal(hand, action, stop, duration, firstBite,
                    spread * (1 - smooth(age, (drink ? .105f : .14f) * spread, end)),
                    distance * (1 - smooth(age, 0, drink ? .20f : .235f)), age, done);
        }
    }

    private Object carried, food;
    private boolean left, moving, using;
    private int lastTick = Integer.MIN_VALUE;
    private double stopped, started, ended;
    private Transfer departure = Transfer.NONE;
    private Meal lastMeal = Meal.NONE;

    private double toolChanged;
    private float toolStart;
    private boolean stowing;

    final PonySprintCarry sprint = new PonySprintCarry();
    private boolean flying, scope;
    private double changeTick, scopeTick;
    private float scopeStart, passStart;
    private InteractionHand scopeHand;
    private Object previousItem, passing;
    private Object bitten;
    private int settled = Integer.MIN_VALUE;
    private Transfer beforeFlight = Transfer.NONE;

    void flight(int tick, boolean air, Object item, InteractionHand glass, boolean looking, boolean grounded) {
        boolean fresh = tick < lastTick || (long) tick - lastTick > 2;
        if (fresh || scopeHand != glass) {
            scopeStart = 0;
            scope = false;
            scopeHand = glass;
        }
        if (looking != scope) {
            scopeStart = scopeAmount(tick);
            scopeTick = tick;
            scope = looking;
        }
        if (fresh || passing != item || glass != null) passing = null;
        if (fresh || bitten != item || glass != null || air) bitten = null;
        if (air != flying) {
            float last = passTime(tick, item);
            passing = !fresh && glass == null && item == previousItem ? item : null;
            beforeFlight = air && passing != null ? transfer(tick) : Transfer.NONE;
            changeTick = tick;
            passStart = Float.isFinite(last) ? last : air ? .34f : 1.28f;
            // 冲刺中关飞行，已咬住的物品随头落地，前蹄直接准备接地。
            if (!air && passing != null && sprint.sample(tick, passing).bite() >= .5f) {
                bitten = passing;
                passing = null;
                settled = Integer.MIN_VALUE;
                sprint.observe(tick, null, false, false);
            }
            flying = air;
        }
        if (bitten != null) {
            if (!grounded) settled = Integer.MIN_VALUE;
            else if (settled == Integer.MIN_VALUE) settled = tick;
            else if (tick - settled >= 9) bitten = null;
        }
        previousItem = glass == null ? item : null;
    }

    float mouthHold(double tick, Object item) {
        if (item == null || item != bitten) return 0;
        return settled == Integer.MIN_VALUE ? 1 : 1 - smooth((float) (tick - settled), 3, 9);
    }

    float scopeAmount(double tick) {
        if (scopeHand == null) return 0;
        float t = (float) ((tick - scopeTick) / 20);
        return scope ? scopeStart + (1 - scopeStart) * smooth(t, 0, .38f)
                : scopeStart * (1 - smooth(t, 0, .39f));
    }

    float passTime(double tick, Object item) {
        if (passing == null || item != passing) return Float.POSITIVE_INFINITY;
        float elapsed = (float) Math.max(0, (tick - changeTick) / 20);
        if (flying) {
            float v = passStart + elapsed - (beforeFlight.weight > 0 ? .45f : beforeFlight.lock > 0 ? .20f : 0);
            return v >= 1.28f ? Float.POSITIVE_INFINITY : v;
        }
        float v = passStart - elapsed;
        return v <= .34f ? Float.POSITIVE_INFINITY : v;
    }

    Transfer launchTransfer(double tick, Object item) {
        if (!flying || beforeFlight.lock <= 0 || passing != item) return Transfer.NONE;
        return release(beforeFlight, (float) Math.max(0, (tick - changeTick) / 20));
    }

    void observe(int tick, Object item, boolean left, boolean moving, Object food, Meal meal, boolean remainder) {
        boolean fresh = tick < lastTick || (long) tick - lastTick > 2;
        lastTick = tick;
        if (fresh || item != carried || this.left != left) {
            departure = Transfer.NONE;
            stopped = tick;
        } else if (moving != this.moving) {
            if (!moving) stopped = tick;
            else if (departure.lock == 0 || tick - started >= 10) {
                departure = transfer(tick);
                started = tick;
            }
        }
        this.left = left;
        this.moving = moving;
        carried = item;

        if (fresh) clearMeal();
        if (meal.hand() != null) {
            this.food = food;
            lastMeal = meal;
            using = true;
        } else if (lastMeal.hand() != null) {
            if (using) {
                ended = tick;
                using = false;
            }
            if (!remainder || meal(tick) == Meal.NONE) clearMeal();
        }
    }

    Transfer transfer(double tick, Object item, boolean left) {
        return carried == item && this.left == left ? transfer(tick) : Transfer.NONE;
    }

    InteractionHand hand() { return lastMeal.hand(); }
    Object food() { return food; }
    boolean finishingInAir(double tick) { return flying && meal(tick).hand() != null; }

    void finishLastBite() {
        // 服务端可能提前一刻同步空手，补足最后一次咀嚼。
        if (flying && using && lastMeal.ticks() == lastMeal.duration() - 2)
            lastMeal = lastMeal.release(0, true);
    }

    void stowTool(int tick, boolean holding, boolean stow) {
        if (!holding) {
            toolStart = 0;
            stowing = false;
            return;
        }
        if (stow == stowing) return;
        toolStart = toolWeight(tick);
        toolChanged = tick;
        stowing = stow;
    }

    float toolWeight(double tick) {
        float t = smooth((float) (tick - toolChanged), 0, stowing ? 2.5f : 3);
        return stowing ? toolStart + (1 - toolStart) * t : toolStart * (1 - t);
    }

    private void clearMeal() {
        food = null;
        lastMeal = Meal.NONE;
        using = false;
    }

    Transfer transfer(double tick) {
        if (carried == null) return Transfer.NONE;
        float t = (float) Math.max(0, (tick - started) / 20);
        if (departure.lock > 0 && t < .5f) return release(departure, t);
        if (moving) return Transfer.NONE;
        t = (float) ((tick - stopped) / 20 - 1.5);
        return new Transfer(left, smooth(t, 0, .36f), smooth(t, .02f, .34f) - smooth(t, .47f, .81f),
                smooth(t, .34f, .47f), smooth(t, -.06f, .045f), -1);
    }

    private static Transfer release(Transfer departure, float t) {
        if (departure.lock <= 0 || t >= .5f) return Transfer.NONE;
        if (departure.weight == 0) {
            float back = 1 - smooth(t, 0, .24f);
            return new Transfer(departure.left, departure.raise * back, departure.dip * back, 0,
                    departure.lock * (1 - smooth(t, .16f, .24f)), -1);
        }
        float dip = departure.dip + (1 - departure.dip) * smooth(t, .035f, .153f);
        return new Transfer(departure.left, 1 - smooth(t, .255f, .484f), dip * (1 - smooth(t, .256f, .465f)),
                departure.weight * (1 - smooth(t, .153f, .256f)), 1 - smooth(t, .432f, .495f), t - .255f);
    }

    Meal meal(double tick) {
        if (using || lastMeal == Meal.NONE) return lastMeal;
        return lastMeal.release((float) Math.max(0, (tick - ended) / 20), flying);
    }

    static float smooth(float t, float a, float b) {
        float x = Math.max(0, Math.min(1, (t - a) / (b - a)));
        return x * x * (3 - 2 * x);
    }

    static float nod(float tick) {
        float t = tick / 20;
        return 12 * (smooth(t, 0, .086f) - smooth(t, .086f, .218f))
                - 1.25f * (smooth(t, .16f, .223f) - smooth(t, .223f, .30f));
    }
}
