package pl.kartel.client;

import net.minecraft.client.Minecraft;

public final class Stats {
    private static long lastSampleNanos;
    private static long lastGameTime = -1;
    private static double tps = 20.0;

    private Stats() {}

    public static void tick(Minecraft client) {
        if (client.level == null) {
            lastSampleNanos = 0;
            lastGameTime = -1;
            tps = 20.0;
            return;
        }

        long now = System.nanoTime();
        long gameTime = client.level.getGameTime();
        if (lastSampleNanos == 0 || lastGameTime < 0) {
            lastSampleNanos = now;
            lastGameTime = gameTime;
            return;
        }

        long elapsed = now - lastSampleNanos;
        if (elapsed >= 1_000_000_000L) {
            long ticks = Math.max(0, gameTime - lastGameTime);
            double measured = ticks * 1_000_000_000.0 / elapsed;
            tps = Math.clamp(measured, 0.0, 20.0);
            lastSampleNanos = now;
            lastGameTime = gameTime;
        }
    }

    public static double tps() { return tps; }
}
