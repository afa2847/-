package com.twokeys;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Компактное окно по центру: две большие кнопки и заметный таймер. */
public class ChoiceScreen extends Screen {
    private static final int PW_MAX = 300, PH = 150, BTN_H = 62, ANIM_MS = 1100;

    private final KeyMapping[] keys;
    private final Button[] buttons = new Button[2];
    private final int[] baseX = new int[2];
    private final long deadline;
    private final long totalMs;
    private int picked = -1;
    private long pickedAt;
    private int px, py, pw;

    public ChoiceScreen(KeyMapping a, KeyMapping b) {
        super(Component.literal("Две клавиши — одна потеряна"));
        this.keys = new KeyMapping[]{a, b};
        this.totalMs = TwoKeysClient.config.chooseSeconds * 1000L;
        this.deadline = System.currentTimeMillis() + totalMs;
    }

    @Override
    protected void init() {
        pw = Math.min(width - 16, PW_MAX);
        px = (width - pw) / 2;
        py = (height - PH) / 2;
        int gap = 8, side = 10;
        int bw = (pw - side * 2 - gap) / 2;
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            baseX[i] = px + side + i * (bw + gap);
            buttons[i] = addRenderableWidget(Button.builder(Component.empty(), btn -> choose(idx))
                    .bounds(baseX[i], py + 58, bw, BTN_H).build());
        }
    }

    private void choose(int i) {
        if (picked != -1) return;
        picked = i;
        pickedAt = System.currentTimeMillis();
        TwoKeysClient.disable(keys[i]); // отключаем сразу, до окончания анимации
        buttons[0].active = false;
        buttons[1].active = false;
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.ANVIL_BREAK, 1.0f));
    }

    @Override
    public void tick() {
        long now = System.currentTimeMillis();
        if (picked == -1 && now >= deadline) {
            choose(ThreadLocalRandom.current().nextInt(2));
        } else if (picked != -1 && now - pickedAt >= ANIM_MS) {
            onClose();
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        for (int i = 0; i < 2; i++) {
            if (keys[i].matches(key, scan)) {
                choose(i);
                return true;
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g) { /* без размытия */ }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = System.currentTimeMillis();
        g.fill(0, 0, width, height, 0x40000000);
        panel(g, px, py, pw, PH);

        g.drawCenteredString(font, "Выбери клавишу, которую потеряешь", width / 2, py + 8, 0xFFFFFFFF);

        long left = Math.max(0, deadline - now);
        float frac = picked == -1 ? left / (float) totalMs : 0f;
        int timerColor = left <= 3000 ? 0xFFFF5555 : 0xFFFFD34E;
        if (picked == -1) {
            bigText(g, String.format(Locale.ROOT, "%.1f", left / 1000.0), width / 2, py + 20, 2.6f, timerColor);
        } else {
            bigText(g, "—", width / 2, py + 20, 2.6f, 0xFF888888);
        }
        int bx = px + 10, bwid = pw - 20, by = py + 46;
        g.fill(bx - 1, by - 1, bx + bwid + 1, by + 5, 0xFF000000);
        g.fill(bx, by, bx + (int) (bwid * frac), by + 4, timerColor);

        double progress = picked == -1 ? 0 : Math.min(1.0, (now - pickedAt) / (double) ANIM_MS);
        if (picked != -1) {
            int shake = (int) Math.round(Math.sin((now - pickedAt) * 0.06) * 4 * (1 - progress));
            buttons[picked].setX(baseX[picked] + shake);
        }

        super.render(g, mx, my, pt);

        for (int i = 0; i < 2; i++) {
            Button b = buttons[i];
            int cx = b.getX() + b.getWidth() / 2;
            String key = keys[i].getTranslatedKeyMessage().getString();
            float scale = Math.min(3.0f, (b.getWidth() - 10f) / Math.max(1, font.width(key)));
            bigText(g, key, cx, b.getY() + 12, scale, i == picked ? 0xFFFF5555 : 0xFFFFFFFF);
            g.drawCenteredString(font, Keys.ru(keys[i].getName()), cx, b.getY() + b.getHeight() - 14,
                    i == picked ? 0xFFFFAAAA : 0xFFCCCCCC);

            if (picked == i) {
                int alpha = (int) (200 * (1 - progress * 0.5));
                g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(),
                        (alpha << 24) | 0xE02020);
                bigText(g, "ОТКЛЮЧЕНА", cx, b.getY() + b.getHeight() / 2 - 4, 1.0f, 0xFFFFFFFF);
                int ly = b.getY() + 12 + (int) (4 * scale);
                g.fill(b.getX() + 6, ly, b.getX() + b.getWidth() - 6, ly + 2, 0xFFFFFFFF);
            } else if (picked != -1) {
                g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(), 0x99000000);
            }
        }

        g.drawCenteredString(font, picked == -1 ? "Нажми кнопку или саму клавишу" : "Эта клавиша больше не работает",
                width / 2, py + PH - 16, 0xFFAAAAAA);
    }

    private void bigText(GuiGraphics g, String s, int cx, int y, float scale, int color) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(cx, y, 0);
        pose.scale(scale, scale, 1f);
        g.drawCenteredString(font, s, 0, 0, color);
        pose.popPose();
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        g.fill(x, y, x + w, y + h, 0xFF2F2F33);
        g.fill(x, y, x + w, y + 1, 0xFF5A5A60);
        g.fill(x, y, x + 1, y + h, 0xFF5A5A60);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF1B1B1E);
        g.fill(x + w - 1, y, x + w, y + h, 0xFF1B1B1E);
    }
}
