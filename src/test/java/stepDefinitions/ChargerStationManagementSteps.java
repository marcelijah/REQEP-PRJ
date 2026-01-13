package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.example.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

public class ChargerStationManagementSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @Given("an empty station network")
    public void an_empty_station_network() {
        SharedContext.reset(); // Resetting for clean slate
    }

    @When("the owner creates a station {string} at {string}")
    public void the_owner_creates_a_station_at(String name, String address) {
        context().lastStation = context().chargingStationManager.createStation(name, address);
    }

    @And("the owner adds a charger {string} of type {string} with power {double} kW to this station")
    public void the_owner_adds_a_charger_of_type_with_power_to_this_station(String chargerId, String type, double power) {
        assertNotNull(context().lastStation, "Station must exist before adding a charger");
        ChargerType chargerType = ChargerType.valueOf(type);
        context().lastCharger = context().chargingStationManager.addChargerToStation(context().lastStation.getStationId(), chargerId, chargerType, power);
    }

    @Then("the station should be listed with name {string}")
    public void the_station_should_be_listed_with_name(String expectedName) {
        boolean found = context().chargingStationManager.getAllStations().stream()
                .anyMatch(s -> s.getName().equals(expectedName));
        assertTrue(found, "Station with name " + expectedName + " should be listed");
    }

    @Then("the charger {string} should exist with status {string}")
    public void the_charger_should_exist_with_status(String chargerId, String expectedStatus) {
        Optional<Charger> chargerOpt = context().chargingStationManager.getCharger(chargerId);
        assertTrue(chargerOpt.isPresent(), "Charger " + chargerId + " should exist");
        assertEquals(ChargerStatus.valueOf(expectedStatus), chargerOpt.get().getStatus());
    }

    @When("the owner tries to add a charger {string} of type {string} with power {double} kW to this station")
    public void the_owner_tries_to_add_a_charger_of_type_with_power_k_w_to_this_station(String chargerId, String type, Double power) {
        try {
            ChargerType chargerType = ChargerType.valueOf(type);
            context().lastCharger = context().chargingStationManager.addChargerToStation(context().lastStation.getStationId(), chargerId, chargerType, power);
            context().lastLocationException = null;
        } catch (Exception e) {
            context().lastCharger = null;
            context().lastLocationException = e;
        }
    }

    @Then("the charger creation should fail")
    public void the_charger_creation_should_fail() {
        assertNotNull(context().lastLocationException, "Expected charger creation to fail");
    }

    @When("the owner updates the station name to {string} and address to {string}")
    public void the_owner_updates_the_station_name_to_and_address_to(String newName, String newAddress) {
        assertNotNull(context().lastStation, "Station must exist");
        context().previousStationVersion = context().lastStation.getVersion();
        context().chargingStationManager.updateStation(context().lastStation.getStationId(), newName, newAddress);
        context().lastStation = context().chargingStationManager.getStation(context().lastStation.getStationId())
                .orElseThrow(() -> new AssertionError("Updated station not found"));
    }

    @Then("the station version should be increased")
    public void the_station_version_should_be_increased() {
        assertTrue(context().lastStation.getVersion() > context().previousStationVersion, "Station version should be increased");
    }

    @When("the owner updates charger {string} to type {string} power {double} kW and status {string}")
    public void the_owner_updates_charger_to_type_power_k_w_and_status(String chargerId, String type, Double power, String status) {
        ChargerType chargerType = ChargerType.valueOf(type);
        ChargerStatus chargerStatus = ChargerStatus.valueOf(status);
        context().chargingStationManager.updateCharger(chargerId, chargerType, power, chargerStatus);
        context().lastCharger = context().chargingStationManager.getCharger(chargerId)
                .orElseThrow(() -> new AssertionError("Updated charger not found"));
    }

    @When("the owner deletes this station and no active sessions exist")
    public void the_owner_deletes_this_station_and_no_active_sessions_exist() {
        assertNotNull(context().lastStation, "Station must exist");
        boolean deleted = context().chargingStationManager.deleteStation(context().lastStation.getStationId());
        assertTrue(deleted, "Station should be deleted when no active sessions exist");
    }

    @Then("the station should be removed from the overview")
    public void the_station_should_be_removed_from_the_overview() {
        boolean stillThere = context().chargingStationManager.getAllStations().stream()
                .anyMatch(s -> s.getStationId().equals(context().lastStation.getStationId()));
        assertFalse(stillThere, "Station should not be listed anymore");
    }

    @Given("the station {string} has active sessions")
    public void the_station_has_active_sessions(String stationName) {
        assertNotNull(context().lastStation, "Station must exist");
        context().lastStation.setHasActiveSessions(true);
    }

    @When("the owner tries to delete this station")
    public void the_owner_tries_to_delete_this_station() {
        try {
            boolean deleted = context().chargingStationManager.deleteStation(context().lastStation.getStationId());
            if (deleted) {
                context().lastLocationException = null;
            }
        } catch (Exception e) {
            context().lastLocationException = e;
        }
    }

    @Then("the station deletion should fail")
    public void the_station_deletion_should_fail() {
        if (context().lastLocationException != null) return;
        boolean stillThere = context().chargingStationManager.getAllStations().stream()
                .anyMatch(s -> s.getStationId().equals(context().lastStation.getStationId()));
        assertTrue(stillThere, "Station should still exist when active sessions are present");
    }

    @When("the owner deletes the charger {string} without active sessions")
    public void the_owner_deletes_the_charger_without_active_sessions(String chargerId) {
        boolean deleted = context().chargingStationManager.deleteCharger(chargerId);
        assertTrue(deleted, "Charger should be deleted when no active sessions exist");
    }

    @Then("the charger {string} should no longer exist")
    public void the_charger_should_no_longer_exist(String chargerId) {
        assertFalse(context().chargingStationManager.getCharger(chargerId).isPresent(), "Charger should not exist anymore");
    }

    @Given("the charger {string} has active sessions")
    public void the_charger_has_active_sessions(String chargerId) {
        context().chargingStationManager.markChargerHasActiveSessions(chargerId, true);
    }

    @When("the owner tries to delete the charger {string}")
    public void the_owner_tries_to_delete_the_charger(String chargerId) {
        try {
            context().chargingStationManager.deleteCharger(chargerId);
            context().lastException = null;
        } catch (Exception e) {
            context().lastException = e;
        }
    }

    @Then("the charger deletion should fail")
    public void the_charger_deletion_should_fail() {
        assertNotNull(context().lastException, "Expected deletion to fail due to active sessions");
    }

    @When("the owner requests information for charger {string}")
    public void the_owner_requests_information_for_charger(String chargerId) {
        context().lastCharger = context().chargingStationManager.getCharger(chargerId)
                .orElseThrow(() -> new AssertionError("Charger not found: " + chargerId));
    }

    @Then("the system shows the charger id type status and power level")
    public void the_system_shows_the_charger_id_type_status_and_power_level() {
        assertNotNull(context().lastCharger);
        assertNotNull(context().lastCharger.getChargerId());
        assertNotNull(context().lastCharger.getType());
        assertNotNull(context().lastCharger.getStatus());
    }

    @When("the owner requests information for station {string}")
    public void the_owner_requests_information_for_station(String stationName) {
        context().lastStation = context().chargingStationManager.getAllStations().stream()
                .filter(s -> s.getName().equals(stationName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Station not found: " + stationName));
    }

    @Then("the system shows station name address and its associated chargers")
    public void the_system_shows_station_name_address_and_its_associated_chargers() {
        assertNotNull(context().lastStation.getName());
        assertNotNull(context().lastStation.getAddress());
        assertFalse(context().lastStation.getChargers().isEmpty());
    }
}