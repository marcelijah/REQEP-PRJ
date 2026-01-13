package stepDefinitions;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.example.Invoice;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class OwnerManagementInvoiceSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @When("the owner edits the invoice amount to {double} with reason {string}")
    public void the_owner_edits_the_invoice_amount_to_with_reason(double newAmount, String reason) {
        try {
            context().lastInvoice = context().invoiceManager.editInvoice(context().lastInvoice.getInvoiceId(),
                    context().lastInvoice.getEnergyKwh(),
                    context().lastInvoice.getDurationMinutes(),
                    newAmount,
                    reason);
            context().lastException = null;
        } catch (Exception e) {
            context().lastException = e;
        }
    }

    @Then("the invoice amount should be {double}")
    public void the_invoice_amount_should_be(double expectedAmount) {
        assertNull(context().lastException, "Edit should not throw exception");
        assertEquals(expectedAmount, context().lastInvoice.getAmount(), 0.0001);
    }

    @When("the owner cancels the invoice with reason {string}")
    public void the_owner_cancels_the_invoice_with_reason(String reason) {
        try {
            context().lastInvoice = context().invoiceManager.cancelInvoice(context().lastInvoice.getInvoiceId(), reason);
            context().lastException = null;
        } catch (Exception e) {
            context().lastException = e;
        }
    }

    @Then("the invoice should be marked as cancelled")
    public void the_invoice_should_be_marked_as_cancelled() {
        assertNull(context().lastException, "Cancel should not throw exception");
        assertTrue(context().lastInvoice.isCancelled(), "Invoice should be cancelled");
        assertFalse(context().lastInvoice.getChangeLog().isEmpty(), "Change log should contain cancel entry");
    }

    @Then("the owner can view all invoices")
    public void the_owner_can_view_all_invoices() {
        List<Invoice> all = context().invoiceManager.getAllInvoices();
        assertNotNull(all, "Invoice list must not be null");
        assertFalse(all.isEmpty(), "There should be at least one invoice");
    }

    @Then("the owner can see the invoice details including amount energy duration and session reference")
    public void the_owner_can_see_the_invoice_details_including_amount_energy_duration_and_session_reference() {
        assertNotNull(context().lastInvoice, "Invoice must not be null");
        assertTrue(context().lastInvoice.getAmount() > 0, "Amount should be > 0");
        assertTrue(context().lastInvoice.getEnergyKwh() > 0, "Energy should be > 0");
        assertTrue(context().lastInvoice.getDurationMinutes() > 0, "Duration should be > 0");
        assertNotNull(context().lastInvoice.getSessionId(), "Session ID should not be null");
    }

    @Then("the invoice change log should contain the reason {string}")
    public void the_invoice_change_log_should_contain_the_reason(String reason) {
        assertNotNull(context().lastInvoice, "Invoice must not be null");
        boolean contains = context().lastInvoice.getChangeLog().stream()
                .anyMatch(entry -> entry.contains(reason));
        assertTrue(contains, "Change log should contain reason: " + reason);
    }
}