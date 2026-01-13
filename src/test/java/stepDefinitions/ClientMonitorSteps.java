package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.example.ChargerType;
import org.example.Client;
import static org.junit.jupiter.api.Assertions.*;

public class ClientMonitorSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @When("a client searches for stations with text {string}")
    public void a_client_searches_for_stations_with_text(String text) {
        context().lastSearchResults = context().chargingStationManager.searchStationsByText(text);
    }

    @Then("the search results should contain a station named {string}")
    public void the_search_results_should_contain_a_station_named(String expectedName) {
        assertNotNull(context().lastSearchResults, "Search results must not be null");
        boolean found = context().lastSearchResults.stream()
                .anyMatch(r -> r.name.equals(expectedName));
        assertTrue(found, "Search results should contain station named " + expectedName);
    }

    @Then("the search results should show charger {string} with type {string} and its current status")
    public void the_search_results_should_show_charger_with_type_and_its_current_status(String chargerId, String type) {
        assertNotNull(context().lastSearchResults, "Search results must not be null");
        boolean found = context().lastSearchResults.stream()
                .flatMap(r -> r.chargerSummaries.stream())
                .anyMatch(summary -> summary.contains(chargerId) && summary.contains(type));
        assertTrue(found, "Expected charger " + chargerId + " with type " + type + " in search results");
    }

    @Then("no stations should be returned")
    public void no_stations_should_be_returned() {
        assertNotNull(context().lastSearchResults, "Search results must not be null");
        assertTrue(context().lastSearchResults.isEmpty(), "Expected no stations in search results");
    }

    @Given("a test client with id {string} and prepaid balance {double}")
    public void a_test_client_with_id_and_prepaid_balance(String clientId, double balance) {
        context().testClient = new Client(clientId, "Test Client", clientId + "@example.com", "pwd");
        context().testClient.setPrepaidBalance(balance);
    }

    @When("the client starts a charging session at this station using charger {string}")
    public void the_client_starts_a_charging_session_at_this_station_using_charger(String chargerId) {
        try {
            context().lastSession = context().sessionManager.startSession(context().testClient, context().lastStation.getStationId(), chargerId);
            context().lastException = null;
        } catch (Exception e) {
            context().lastSession = null;
            context().lastException = e;
        }
    }

    @Then("the session should be active")
    public void the_session_should_be_active() {
        assertNotNull(context().lastSession, "Session must not be null");
        assertTrue(context().lastSession.isActive(), "Session should be active");
    }

    @Then("the session should log a start time")
    public void the_session_should_log_a_start_time() {
        assertNotNull(context().lastSession, "Session must not be null");
        assertNotNull(context().lastSession.getStartTime(), "Start time must not be null");
    }

    @Then("the session should store the charging mode as {string}")
    public void the_session_should_store_the_charging_mode_as(String mode) {
        assertNotNull(context().lastSession, "Session must not be null");
        assertEquals(ChargerType.valueOf(mode), context().lastSession.getChargerTypeAtStart());
    }

    @Then("the session start should fail due to insufficient balance")
    public void the_session_start_should_fail_due_to_insufficient_balance() {
        assertNotNull(context().lastException, "Expected an exception due to insufficient balance");
    }
}