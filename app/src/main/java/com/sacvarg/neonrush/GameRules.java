package com.sacvarg.neonrush;

/** Small deterministic rules shared by the game loop and unit tests. */
public final class GameRules {
    private GameRules() {}
    public static float difficulty(float seconds) { return 1f + Math.max(0f, seconds) / 38f; }
    public static int orbPoints(int combo) { return 10 + Math.min(Math.max(combo, 0), 10) * 2; }
    public static boolean overlaps(float ax, float ay, float ar, float bx, float by, float br) {
        float dx = ax - bx, dy = ay - by, radius = ar + br;
        return dx * dx + dy * dy <= radius * radius;
    }
    public static boolean missionComplete(int collected, int target) { return target > 0 && collected >= target; }
}
