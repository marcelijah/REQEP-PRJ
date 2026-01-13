package org.example;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.*;

public class StationPricing {

    private final Map<ChargerType, Price> energyPrices = new EnumMap<>(ChargerType.class);
    // NEU: Verschachtelte Map für Tagespreise (ChargerType -> DayOfWeek -> Price)
    private final Map<ChargerType, Map<DayOfWeek, Price>> dailyPrices = new EnumMap<>(ChargerType.class);

    private List<DurationPriceRule> durationPriceRules = new ArrayList<>();

    public void setEnergyPrice(ChargerType type, double pricePerKwh, double pricePerMinute) {
        if (type == null) throw new IllegalArgumentException("type is required");
        energyPrices.put(type, new Price(pricePerKwh, pricePerMinute));
    }

    // NEU: Methode zum Setzen eines Tagespreises
    public void setDailyPrice(ChargerType type, DayOfWeek day, double pricePerKwh, double pricePerMinute) {
        if (type == null || day == null) throw new IllegalArgumentException("type and day are required");

        dailyPrices.computeIfAbsent(type, k -> new EnumMap<>(DayOfWeek.class))
                .put(day, new Price(pricePerKwh, pricePerMinute));
    }

    public Optional<Price> getEnergyPrice(ChargerType type) {
        return Optional.ofNullable(energyPrices.get(type));
    }

    // NEU: Methode, die den effektiven Preis für einen Zeitpunkt ermittelt
    public Optional<Price> getEffectivePrice(ChargerType type, LocalDateTime dateTime) {
        // 1. Prüfen, ob es einen speziellen Preis für den Wochentag gibt
        if (dailyPrices.containsKey(type)) {
            Map<DayOfWeek, Price> days = dailyPrices.get(type);
            DayOfWeek today = dateTime.getDayOfWeek();
            if (days.containsKey(today)) {
                return Optional.of(days.get(today));
            }
        }
        // 2. Fallback auf den Standardpreis
        return getEnergyPrice(type);
    }

    public void setDurationPriceRules(List<DurationPriceRule> rules) {
        if (rules == null) {
            this.durationPriceRules = new ArrayList<>();
        } else {
            this.durationPriceRules = new ArrayList<>(rules);
        }
    }

    public List<DurationPriceRule> getDurationPriceRulesSnapshot() {
        return new ArrayList<>(durationPriceRules);
    }
}