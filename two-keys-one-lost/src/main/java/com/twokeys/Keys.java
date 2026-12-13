package com.twokeys;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Русские названия действий управления. */
public final class Keys {
    public static final Map<String, String> RU = new LinkedHashMap<>();
    public static final List<String> DEFAULT_POOL;

    static {
        RU.put("key.forward", "Вперёд");
        RU.put("key.left", "Влево");
        RU.put("key.back", "Назад");
        RU.put("key.right", "Вправо");
        RU.put("key.jump", "Прыжок");
        RU.put("key.sneak", "Красться");
        RU.put("key.sprint", "Бег");
        RU.put("key.attack", "Атака");
        RU.put("key.use", "Использовать");
        RU.put("key.inventory", "Инвентарь");
        RU.put("key.drop", "Выбросить");
        RU.put("key.swapOffhand", "Смена рук");
        RU.put("key.pickItem", "Выбрать блок");
        for (int i = 1; i <= 9; i++) RU.put("key.hotbar." + i, "Слот " + i);

        DEFAULT_POOL = List.of(
                "key.forward", "key.left", "key.back", "key.right", "key.jump", "key.sneak",
                "key.sprint", "key.attack", "key.use", "key.inventory", "key.drop",
                "key.swapOffhand", "key.pickItem");
    }

    public static String ru(String name) {
        return RU.getOrDefault(name, name);
    }

    private Keys() {}
}
