package stepDefinitions;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.example.ChargerStatus;
import org.example.ChargingSessionManager;
import static org.junit.jupiter.api.Assertions.*;

public class OwnerMonitorStationsSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @When("the owner views the station status dashboard")
    public void the_owner_views_the_station_status_dashboard() {
        context().lastStatusDashboard = context().sessionManager.getStationStatusDashboard();
    }

    @Then("the dashboard shows charger {string} with status {string}")
    public void the_dashboard_shows_charger_with_status(String chargerId, String expectedStatus) {
        assertNotNull(context().lastStatusDashboard, "Dashboard must not be null");
        boolean found = context().lastStatusDashboard.stream()
                .filter(s -> s.stationId.equals(context().lastStation.getStationId()))
                .flatMap(s -> s.chargerStatuses.stream())
                .anyMatch(info -> info.equals(chargerId + ": " + ChargerStatus.valueOf(expectedStatus)));
        assertTrue(found, "Dashboard should show " + chargerId + " with status " + expectedStatus);
    }

    @When("the owner views the realtime workload")
    public void the_owner_views_the_realtime_workload() {
        context().lastWorkload = context().sessionManager.getRealtimeWorkload();
    }

    @Then("the workload for this station shows {int} active sessions")
    public void the_workload_for_this_station_shows_active_sessions(int expectedActive) {
        assertNotNull(context().lastWorkload, "Workload must not be null");
        ChargingSessionManager.StationWorkload workload = context().lastWorkload.stream()
                .filter(w -> w.stationId.equals(context().lastStation.getStationId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Workload for station not found"));
        assertEquals(expectedActive, workload.activeSessions, "Active session count mismatch");
    }
}