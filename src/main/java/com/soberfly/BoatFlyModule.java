package com.soberfly;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.text.Text;

public class BoatFlyModule {

    public static boolean enabled = false;
    public static double speed = 2.0;

    public static void toggle() {
        enabled = !enabled;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(
                    Text.literal("§b[BoatFly] " + (enabled ? "§aON" : "§cOFF")), true);
        }
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null) return;
        if (!enabled) return;
        if (!(player.getVehicle() instanceof BoatEntity boat)) return;

        double dx = 0, dy = 0, dz = 0;
        float yaw = boat.getYaw();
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

        boat.setVelocity(dx * speed, dy, dz * speed);
        boat.velocityDirty = true;
    }
                              }
