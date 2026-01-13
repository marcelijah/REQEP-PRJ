package stepDefinitions;

import io.cucumber.datatable.DataTable; // NEU
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.example.ChargerType;
import org.example.Client;
import org.example.Invoice;

import java.util.List;
import java.util.Map; // NEU
import static org.junit.jupiter.api.Assertions.*;

public class ClientInvoiceSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @Given("a client with id {string} and prepaid balance {double}")
    public void a_client_with_id_and_prepaid_balance(String clientId, double balance) {
        context().testClient = new Client(clientId, "Invoice Client", clientId + "@example.com", "pwd");
        context().testClient.setPrepaidBalance(balance);
    }

    @Given("a station {string} with address {string} and an AC charger {string}")
    public void a_station_with_address_and_an_ac_charger(String name, String address, String chargerId) {
        context().lastStation = context().chargingStationManager.createStation(name, address);
        context().chargingStationManager.addChargerToStation(context().lastStation.getStationId(), chargerId, ChargerType.AC, 11.0);
    }

    @Given("AC price {double} per kWh and {double} per minute is configured for that station")
    public void ac_price_per_kwh_and_per_minute_is_configured_for_that_station(double priceKwh, double priceMin) {
        context().pricingManager.updateAcDcPrices(context().lastStation.getStationId(), ChargerType.AC, priceKwh, priceMin);
    }

    @When("the client completes a charging session of {double} kWh and {int} minutes on charger {string}")
    public void the_client_completes_a_charging_session_of_kwh_and_minutes_on_charger(double kwh, int minutes, String chargerId) {
        context().lastSession = context().sessionManager.startSession(context().testClient, context().lastStation.getStationId(), chargerId);
        context().lastSession = context().sessionManager.stopSession(context().lastSession.getSessionId(), kwh, minutes);

        try {
            context().lastInvoice = context().invoiceManager.createInvoice(context().lastSession);
            context().lastException = null;
        } catch (Exception e) {
            context().lastException = e;
        }
    }

    @Then("an invoice should be created for this client")
    public void an_invoice_should_be_created_for_this_client() {
        assertNull(context().lastException, "Invoice creation should not throw exception");
        assertNotNull(context().lastInvoice, "Invoice should not be null");
        assertEquals(context().testClient.getCustomerId(), context().lastInvoice.getClientId(), "Invoice should belong to the client");
    }

    // --- Alte Methode (kann bleiben oder gelöscht werden) ---
    @Then("the client can review their invoices sorted by session start time")
    public void the_client_can_review_their_invoices_sorted_by_session_start_time() {
        List<Invoice> list = context().invoiceManager.getInvoicesForClient(context().testClient.getCustomerId());
        assertFalse(list.isEmpty(), "Client invoice list must not be empty");
        for (int i = 1; i < list.size(); i++) {
            // Checkt hier Ascending (Alt -> Neu)
            assertTrue(!list.get(i).getSessionStart().isBefore(list.get(i - 1).getSessionStart()),
                    "Invoices should be sorted by session start time");
        }
    }

    // --- NEUE Methode für die Data Table ---
    @Then("the client sees the following invoices sorted by date descending:")
    public void the_client_sees_the_following_invoices_sorted_by_date_descending(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        List<Invoice> invoices = context().invoiceManager.getInvoicesForClient(context().testClient.getCustomerId());

        // Sortieren: Neueste (höchstes Datum) zuerst
        invoices.sort((i1, i2) -> i2.getSessionStart().compareTo(i1.getSessionStart()));

        assertEquals(rows.size(), invoices.size(), "Anzahl der Rechnungen stimmt nicht");

        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> expected = rows.get(i);
            Invoice actual = invoices.get(i);

            // KORRIGIERT: .getAmount() statt .getTotalAmount()
            double expectedCost = Double.parseDouble(expected.get("Total Cost"));
            assertEquals(expectedCost, actual.getAmount(), 0.01, "Betrag stimmt nicht");

            // Optional: Energie prüfen (jetzt mit korrektem Getter .getEnergyKwh())
            if (expected.containsKey("Energy")) {
                double expectedEnergy = Double.parseDouble(expected.get("Energy").replace(" kWh", "").trim());
                assertEquals(expectedEnergy, actual.getEnergyKwh(), 0.01, "Energie stimmt nicht");
            }

            // Optional: Dauer prüfen
            if (expected.containsKey("Duration")) {
                int expectedDuration = Integer.parseInt(expected.get("Duration").replace(" min", "").trim());
                assertEquals(expectedDuration, actual.getDurationMinutes(), "Dauer stimmt nicht");
            }
        }
    }
        }

