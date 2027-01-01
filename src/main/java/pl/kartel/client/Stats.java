package pl.kartel.client;

import net.minecraft.client.Minecraft;
import java.util.ArrayDeque;

public final class Stats {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean attackDown;
    private static boolean onGround = true;
    private static double lastX, lastZ;
    private static long sessionStarted = System.currentTimeMillis();
    public static double speed;
    public static int jumps;

    private Stats() {}

    public static void tick(Minecraft client) {
        if (client.player == null) {
            onGround = true;
            return;
        }
        double dx = client.player.getX() - lastX;
        double dz = client.player.getZ() - lastZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20.0;
        lastX = client.player.getX();
        lastZ = client.player.getZ();

        boolean ground = client.player.onGround();
        if (onGround && !ground && client.options.keyJump.isDown()) jumps++;
        onGround = ground;

        boolean down = client.options.keyAttack.isDown();
        if (down && !attackDown) CLICKS.add(System.currentTimeMillis());
        attackDown = down;
        long now = System.currentTimeMillis();
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.removeFirst();
    }

    public static int cps() {
        long now = System.currentTimeMillis();
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.removeFirst();
        return CLICKS.size();
    }

    public static String sessionTime() {
        long seconds = (System.currentTimeMillis() - sessionStarted) / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainder = seconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, remainder);
    }
}
