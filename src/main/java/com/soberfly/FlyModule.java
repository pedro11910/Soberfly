package com.soberfly;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

public class FlyModule {

    public static boolean enabled = false;
    public static double speed = 1.2;

    public static void toggle() {
        enabled = !enabled;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(
                    Text.literal("§b[Fly] " + (enabled ? "§aON" : "§cOFF")), true);
            if (!enabled) {
                mc.player.getAbilities().flying = false;
                mc.player.getAbilities().allowFlying = false;
            }
        }
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null) return;
        if (!enabled) return;

        player.getAbilities().allowFlying = true;
        player.getAbilities().flying = true;

        double dx = 0, dy = 0, dz = 0;
        float yaw = player.getYaw();
        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        if (player.input.pressingForward) { dx -= sin; dz += cos; }
        if (player.input.pressingBack)    { dx += sin; dz -= cos; }
        if (player.input.pressingLeft)    { dx -= cos; dz -= sin; }
        if (player.input.pressingRight)   { dx += cos; dz += sin; }

        double len = Math.sqrt(dx * dx + dz * dz);
        if (len > 0) { dx /= len; dz /= len; }

        if (player.input.jumping) dy += speed;
        if (player.input.sneaking) dy -= speed;

        player.setVelocity(dx * speed, dy, dz * speed);
        player.velocityDirty = true;
    }
}
