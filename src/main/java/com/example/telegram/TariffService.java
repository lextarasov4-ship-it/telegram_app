package com.example.telegram;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class TariffService {
    private final Map<String, Tariff> tariffs;

    public TariffService() {
        Map<String, Tariff> data = new LinkedHashMap<>();
        data.put("День рождения", new Tariff(
            "День рождения",
            "Праздничная программа с ведущим и шоу",
            12000
        ));
        data.put("Квест", new Tariff(
            "Квест",
            "Командный квест с интерактивными заданиями",
            15000
        ));
        data.put("Аниматор", new Tariff(
            "Аниматор",
            "Аниматор на 1.5 часа с тематическим реквизитом",
            7000
        ));
        data.put("Фотозона", new Tariff(
            "Фотозона",
            "Оформление фотозоны и реквизит",
            5000
        ));
        data.put("Научное шоу", new Tariff(
            "Научное шоу",
            "Безопасные эксперименты и мастер-класс",
            9000
        ));
        this.tariffs = Collections.unmodifiableMap(data);
    }

    public Map<String, Tariff> getTariffs() {
        return tariffs;
    }

    public Tariff findByName(String name) {
        return tariffs.get(name);
    }
}
