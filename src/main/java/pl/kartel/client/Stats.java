package pl.kartel.client;

import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;

public final class Stats {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean attackDown;
    private static boolean onGround = true;
    private static double lastX;
    private static double lastZ;
    public static double speed;
    public static int jumps;

    private Stats() {
    }

    public static void tick(Minecraft client) {
        if (client.player == null) {
            return;
        }
        double dx = client.player.getX() - lastX;
        double dz = client.player.getZ() - lastZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;
        lastX = client.player.getX();
        lastZ = client.player.getZ();
        boolean ground = client.player.onGround();
        if (onGround && !ground && client.options.keyJump.isDown()) {
            jumps++;
        }
        onGround = ground;
    }

    public static int cps(Minecraft client) {
        long now = System.currentTimeMillis();
        boolean down = client.options.keyAttack.isDown();
        if (down && !attackDown) {
            CLICKS.add(now);
        }
        attackDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) {
            CLICKS.remove();
        }
        return CLICKS.size();
    }
}
