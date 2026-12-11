package com.soberfly;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SoberFlyClient implements ClientModInitializer {

    public static KeyBinding flyKey;
    public static KeyBinding boatFlyKey;

    @Override
    public void onInitializeClient() {
        flyKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.soberfly.fly",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F,
                "category.soberfly"));

        boatFlyKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.soberfly.boat",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.soberfly"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (flyKey.wasPressed()) FlyModule.toggle();
            while (boatFlyKey.wasPressed()) BoatFlyModule.toggle();
            FlyModule.tick(client);
            BoatFlyModule.tick(client);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("soberfly")
                    .then(ClientCommandManager.literal("fly")
                            .executes(ctx -> {
                                FlyModule.toggle();
                                ctx.getSource().sendFeedback(
                                        Text.literal("Fly: " + (FlyModule.enabled ? "ON" : "OFF")));
                                return 1;
                            }))
                    .then(ClientCommandManager.literal("boat")
                            .executes(ctx -> {
                                BoatFlyModule.toggle();
                                ctx.getSource().sendFeedback(
                                        Text.literal("BoatFly: " + (BoatFlyModule.enabled ? "ON" : "OFF")));
                                return 1;
                            }))
                    .then(ClientCommandManager.literal("speed")
                            .then(ClientCommandManager.argument("value",
                                            com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0.1, 10.0))
                                    .executes(ctx -> {
                                        double v = com.mojang.brigadier.arguments.DoubleArgumentType
                                                .getDouble(ctx, "value");
                                        FlyModule.speed = v;
                                        BoatFlyModule.speed = v;
                                        ctx.getSource().sendFeedback(
                                                Text.literal("Speed set to " + v));
                                        return 1;
                                    })))
            );
        });
    }
                                          }
