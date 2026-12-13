package com.twokeys;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TwoKeysClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("two_keys_one_lost");
    private static final String PREFIX = "§6[Две клавиши]§r ";

    public static Config config;
    /** Тиков до следующего окна (20 тиков = 1 секунда). */
    private static int ticksLeft;
    private static boolean warnedNotEnough;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        ticksLeft = config.intervalSeconds * 20;

        ClientTickEvents.END_CLIENT_TICK.register(TwoKeysClient::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ticksLeft = config.intervalSeconds * 20;
            warnedNotEnough = false;
        });
        HudRenderCallback.EVENT.register(TwoKeysClient::renderHud);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("keys")
                        .then(ClientCommandManager.literal("reset").executes(ctx -> {
                            config.disabled.clear();
                            config.save();
                            ticksLeft = config.intervalSeconds * 20;
                            warnedNotEnough = false;
                            ctx.getSource().sendFeedback(Component.literal(PREFIX + "Все клавиши восстановлены."));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("time")
                                .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(5, 3600))
                                        .executes(ctx -> {
                                            int s = IntegerArgumentType.getInteger(ctx, "seconds");
                                            config.intervalSeconds = s;
                                            config.save();
                                            ticksLeft = s * 20;
                                            ctx.getSource().sendFeedback(Component.literal(
                                                    PREFIX + "Интервал: " + s + " сек. Отсчёт начат заново."));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("choosetime")
                                .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(3, 120))
                                        .executes(ctx -> {
                                            int s = IntegerArgumentType.getInteger(ctx, "seconds");
                                            config.chooseSeconds = s;
                                            config.save();
                                            ctx.getSource().sendFeedback(Component.literal(
                                                    PREFIX + "Время на выбор: " + s + " сек."));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("round").executes(ctx -> {
                            ticksLeft = 0; // окно откроется на ближайшем тике, когда чат закроется
                            warnedNotEnough = false;
                            ctx.getSource().sendFeedback(Component.literal(PREFIX + "Новый раунд!"));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("status").executes(ctx -> {
                            StringBuilder sb = new StringBuilder(PREFIX)
                                    .append("Интервал: ").append(config.intervalSeconds)
                                    .append(" сек, на выбор: ").append(config.chooseSeconds).append(" сек. ");
                            if (config.disabled.isEmpty()) {
                                sb.append("Отключённых клавиш нет.");
                            } else {
                                sb.append("Отключены: ");
                                List<String> names = new ArrayList<>();
                                for (String n : config.disabled) names.add(Keys.ru(n));
                                sb.append(String.join(", ", names)).append('.');
                            }
                            ctx.getSource().sendFeedback(Component.literal(sb.toString()));
                            return 1;
                        }))));
    }

    /** Вызывается из миксина — должно быть быстрым. */
    public static boolean isDisabled(String mappingName) {
        return config != null && config.disabled.contains(mappingName);
    }

    public static void disable(KeyMapping km) {
        config.disabled.add(km.getName());
        config.save();
        km.setDown(false);
        ticksLeft = config.intervalSeconds * 20;
    }

    private static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        if (mc.screen instanceof ChoiceScreen) return;
        if (mc.isPaused()) return;
        if (ticksLeft > 0) ticksLeft--;
        if (ticksLeft <= 0 && mc.screen == null) openWindow(mc);
    }

    private static void openWindow(Minecraft mc) {
        List<KeyMapping> available = new ArrayList<>();
        for (KeyMapping km : mc.options.keyMappings) {
            if (config.pool.contains(km.getName())
                    && !config.disabled.contains(km.getName())
                    && !km.isUnbound()) {
                available.add(km);
            }
        }
        if (available.size() < 2) {
            if (!warnedNotEnough) {
                mc.player.displayClientMessage(Component.literal(
                        PREFIX + "Доступных клавиш меньше двух — игра продолжается без окна."), false);
                warnedNotEnough = true;
            }
            ticksLeft = config.intervalSeconds * 20;
            return;
        }
        Collections.shuffle(available);
        mc.setScreen(new ChoiceScreen(available.get(0), available.get(1)));
    }

    private static void renderHud(GuiGraphics g, float delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!config.showHud || mc.level == null || mc.options.hideGui || mc.screen instanceof ChoiceScreen) return;
        int sec = (ticksLeft + 19) / 20;
        String text = "Следующее окно: " + sec / 60 + ":" + String.format("%02d", sec % 60);
        int color = sec <= 5 ? 0xFFFF5555 : 0xFFE0E0E0;
        g.drawCenteredString(mc.font, text, g.guiWidth() / 2, 4, color);
    }
}
