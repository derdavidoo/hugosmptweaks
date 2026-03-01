package de.derdavidoo.hugosmptweaks.tpa;

public class TpaState {
    public static String lastTpaPlayer;
    public static long lastTpaExpiresAtMs;
    public static final long TPA_TTL_MS = 30_000;

    private TpaState() {
    }

    public static void expireIfNeeded() {
        if (lastTpaPlayer != null && System.currentTimeMillis() >= lastTpaExpiresAtMs) {
            lastTpaPlayer = null;
            lastTpaExpiresAtMs = 0;
        }
    }
}
