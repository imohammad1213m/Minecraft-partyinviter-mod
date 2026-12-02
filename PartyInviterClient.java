package com.example.partyinviter;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Queue;

public class PartyInviterClient implements ClientModInitializer {

    private static final Queue<String> queue = new ArrayDeque<>();
    private static int delayTicks = 20; // 20 tick = 1 ثانیه
    private static int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        // /inviteall            -> با تاخیر 1 ثانیه
        // /inviteall 0.1       -> تاخیر دلخواه (کمترین: 0.05 ثانیه = 1 تیک)
        // /inviteall stop       -> توقف
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("inviteall")
                        .executes(ctx -> {
                            start(1.0);
                            return 1;
                        })
                        .then(ClientCommandManager.literal("stop").executes(ctx -> {
                            queue.clear();
                            msg("Stopped.");
                            return 1;
                        }))
                        .then(ClientCommandManager.argument("seconds", DoubleArgumentType.doubleArg(0.05, 60))
                                .executes(ctx -> {
                                    start(DoubleArgumentType.getDouble(ctx, "seconds"));
                                    return 1;
                                })))
        );

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (queue.isEmpty()) return;
            ClientPacketListener conn = mc.getConnection();
            if (mc.player == null || conn == null) {
                queue.clear();
                return;
            }
            if (++tickCounter < delayTicks) return;
            tickCounter = 0;

            String name = queue.poll();
            conn.sendCommand("party invite " + name); // بدون اسلش
        });
    }

    private static void start(double seconds) {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener conn = mc.getConnection();
        if (mc.player == null || conn == null) return;

        queue.clear();
        String self = mc.player.getGameProfile().name();
        for (PlayerInfo info : conn.getOnlinePlayers()) {
            String name = info.getProfile().name();
            if (!name.equalsIgnoreCase(self)) queue.add(name);
        }
        delayTicks = Math.max(1, (int) Math.round(seconds * 20));
        tickCounter = delayTicks; // اولین اینوایت فوری
        msg("Inviting " + queue.size() + " players (delay " + seconds + "s = " + delayTicks + " ticks)...");
    }

    private static void msg(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[PartyInviter] " + text), false);
        }
    }
}