package stepDefinitions;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.example.*;
import java.time.DayOfWeek;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class OwnerPricingSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @And("the owner sets AC price to {double} per kWh and {double} per minute for this station")
    public void the_owner_sets_ac_price_to_per_kwh_and_per_minute_for_this_station(double priceKwh, double priceMin) {
        assertNotNull(context().lastStation, "Station must exist");
        context().pricingManager.updateAcDcPrices(context().lastStation.getStationId(), ChargerType.AC, priceKwh, priceMin);
    }

    @And("the owner sets DC price to {double} per kWh and {double} per minute for this station")
    public void the_owner_sets_dc_price_to_per_kwh_and_per_minute_for_this_station(double priceKwh, double priceMin) {
        assertNotNull(context().lastStation, "Station must exist");
        context().pricingManager.updateAcDcPrices(context().lastStation.getStationId(), ChargerType.DC, priceKwh, priceMin);
    }

    @Then("the AC price per kWh for this station should be {double}")
    public void the_ac_price_per_kwh_for_this_station_should_be(double expectedPrice) {
        StationPricing pricing = context().pricingManager.getPricingForStation(context().lastStation.getStationId());
        double actual = pricing.getEnergyPrice(ChargerType.AC)
                .orElseThrow(() -> new AssertionError("AC price not configured"))
                .getPricePerKwh();
        assertEquals(expectedPrice, actual, 0.0001);
    }

    @And("the session is stopped with {double} kWh and {int} minutes")
    public void the_session_is_stopped_with_kwh_and_minutes(double kwh, int minutes) {
        assertNotNull(context().lastSession, "Session must exist");
        context().lastSession = context().sessionManager.stopSession(context().lastSession.getSessionId(), kwh, minutes);
        assertFalse(context().lastSession.isActive(), "Session should be inactive after stopping");
    }

    @Then("the session should use the original price per kWh {double} and per minute {double}")
    public void the_session_should_use_the_original_price_per_k_wh_and_per_minute(Double expectedKwh, Double expectedMinute) {
        assertNotNull(context().lastSession, "Session must not be null");
        assertEquals(expectedKwh, context().lastSession.getPricePerKwhAtStart());
        assertEquals(expectedMinute, context().lastSession.getPricePerMinuteAtStart());
    }

    @And("the owner configures duration price rules for this station")
    public void the_owner_configures_duration_price_rules_for_this_station() {
        assertNotNull(context().lastStation, "Station must exist");
        DurationPriceRule rule1 = new DurationPriceRule(0, 60, 0.1);
        DurationPriceRule rule2 = new DurationPriceRule(60, 180, 0.3);
        context().pricingManager.updateDurationPrices(context().lastStation.getStationId(), List.of(rule1, rule2));
    }

    @Then("the station should have at least {int} duration price rule")
    public void the_station_should_have_at_least_duration_price_rule(int minRules) {
        StationPricing pricing = context().pricingManager.getPricingForStation(context().lastStation.getStationId());
        int size = pricing.getDurationPriceRulesSnapshot().size();
        assertTrue(size >= minRules, "Expected at least " + minRules + " rules but got " + size);
    }

    @And("the owner sets {string} price for {string} to {double} per kWh and {double} per minute for this station")
    public void the_owner_sets_daily_price(String typeStr, String dayStr, double priceKwh, double priceMin) {
        assertNotNull(context().lastStation, "Station must exist");
        ChargerType type = ChargerType.valueOf(typeStr);
        DayOfWeek day = DayOfWeek.valueOf(dayStr.toUpperCase());
        context().pricingManager.updateDailyPrice(context().lastStation.getStationId(), type, day, priceKwh, priceMin);
    }

    @When("the owner sets AC price for {string} to {double} per kWh and {double} per minute for this station")
    public void the_owner_sets_ac_price_for_day(String dayStr, double priceKwh, double priceMin) {
        assertNotNull(context().lastStation, "Station must exist");
        context().pricingManager.updateDailyPrice(context().lastStation.getStationId(), ChargerType.AC, DayOfWeek.valueOf(dayStr.toUpperCase()), priceKwh, priceMin);
    }

    @Then("on {string} the effective AC price per kWh should be {double}")
    public void on_day_the_effective_ac_price_should_be(String dayStr, double expectedPrice) {
        DayOfWeek targetDay = DayOfWeek.valueOf(dayStr.toUpperCase());
        java.time.LocalDateTime testDate = java.time.LocalDateTime.now();
        while (testDate.getDayOfWeek() != targetDay) {
            testDate = testDate.plusDays(1);
        }
        StationPricing pricing = context().pricingManager.getPricingForStation(context().lastStation.getStationId());
        double actual = pricing.getEffectivePrice(ChargerType.AC, testDate)
                .orElseThrow(() -> new AssertionError("Price not configured for " + targetDay))
                .getPricePerKwh();
        assertEquals(expectedPrice, actual, 0.0001, "Price mismatch on " + dayStr);
    }
}