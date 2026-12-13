package com.twokeys;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Настройки и состояние мода. Файл: config/two_keys_one_lost.json */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE =
            FabricLoader.getInstance().getConfigDir().resolve("two_keys_one_lost.json");

    /** Интервал между окнами, секунд. */
    public int intervalSeconds = 300;
    /** Сколько секунд даётся на выбор. Если не успел — клавиша выбирается случайно. */
    public int chooseSeconds = 10;
    /** Показывать маленький счётчик до следующего окна. */
    public boolean showHud = true;
    /** Внутренние имена действий, которые могут выпасть. Можно править вручную (например, добавить key.hotbar.1). */
    public List<String> pool = new ArrayList<>(Keys.DEFAULT_POOL);
    /** Уже отключённые действия. */
    public Set<String> disabled = new LinkedHashSet<>();

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader r = Files.newBufferedReader(FILE)) {
                    Config c = GSON.fromJson(r, Config.class);
                    if (c != null) {
                        if (c.pool == null) c.pool = new ArrayList<>(Keys.DEFAULT_POOL);
                        if (c.disabled == null) c.disabled = new LinkedHashSet<>();
                        c.intervalSeconds = Math.max(5, c.intervalSeconds);
                        c.chooseSeconds = Math.max(3, c.chooseSeconds);
                        return c;
                    }
                }
            }
        } catch (Exception e) {
            TwoKeysClient.LOGGER.error("Не удалось прочитать конфиг, используются значения по умолчанию", e);
        }
        Config c = new Config();
        c.save();
        return c;
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(this, w);
        } catch (Exception e) {
            TwoKeysClient.LOGGER.error("Не удалось сохранить конфиг", e);
        }
    }
}
