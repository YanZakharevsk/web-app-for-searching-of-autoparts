package com.yanzakharevsky.courseproject.web.models.enums;

import java.util.Arrays;
import java.util.List;

public enum Category {
    ENGINE("Двигатель"),
    TRANSMISSION("Коробка передач"),
    BRAKE_SYSTEM("Тормозная система"),
    SUSPENSION("Подвеска"),
    OPTICS("Оптика"),
    ELECTRICS("Электрика"),
    COOLING_SYSTEM("Система охлаждения"),
    OILS("Масла"),
    BELTS("Ремни"),
    IGNITION("Зажигание"),
    EXHAUST_SYSTEM("Система выпуска"),
    STEERING("Рулевое управление"),
    TURBO("Турбина"),
    TIRES("Шины"),
    WHEELS("Диски"),
    AUTO_GOODS("Автотовары");

    private final String name;

    Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static List<Category> getFirst10Categories() {
        Category[] all = Category.values();
        return Arrays.asList(Arrays.copyOfRange(all, 0, Math.min(10, all.length)));
    }
}
