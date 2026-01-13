package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.example.Client;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

public class ClientAccountManagementSteps {

    private SharedContext context() { return SharedContext.getInstance(); }

    @Given("a client with name {string} and email {string} and password {string}")
    public void a_client_with_name_and_email_and_password(String name, String email, String password) {
        context().tempName = name;
        context().tempEmail = email;
        context().tempPassword = password;
    }

    @When("the client creates an account")
    public void the_client_creates_an_account() {
        try {
            context().lastCreatedClient = context().clientManager.createAccount(context().tempName, context().tempEmail, context().tempPassword);
            context().lastException = null;
        } catch (Exception e) {
            context().lastCreatedClient = null;
            context().lastException = e;
        }
    }

    @Then("the account is created with a unique customer id")
    public void the_account_is_created_with_a_unique_customer_id() {
        assertNotNull(context().lastCreatedClient, "Account should have been created");
        assertNotNull(context().lastCreatedClient.getCustomerId(), "Customer ID must not be null");
        assertFalse(context().lastCreatedClient.getCustomerId().isBlank(), "Customer ID must not be blank");
    }

    @Then("the account can be retrieved by email {string}")
    public void the_account_can_be_retrieved_by_email(String email) {
        Optional<Client> found = context().clientManager.getAccountByEmail(email);
        assertTrue(found.isPresent(), "Account should be retrievable by email " + email);
    }

    @Given("an existing client account with email {string}")
    public void an_existing_client_account_with_email(String email) {
        context().clientManager.createAccount("Existing", email, "pwd123");
    }

    @When("another client tries to register with email {string}")
    public void another_client_tries_to_register_with_email(String email) {
        try {
            context().clientManager.createAccount("Other", email, "pwd456");
            context().lastException = null;
        } catch (Exception e) {
            context().lastException = e;
        }
    }

    @Then("the registration should fail")
    public void the_registration_should_fail() {
        assertNotNull(context().lastException, "Registration should have failed but no exception was thrown");
    }

    @Given("an existing client account with email {string} and password {string}")
    public void an_existing_client_account_with_email_and_password(String email, String password) {
        context().clientManager.createAccount("ExistingLogin", email, password);
    }

    @When("the client logs in with email {string} and password {string}")
    public void the_client_logs_in_with_email_and_password(String email, String password) {
        context().lastLoginResult = context().clientManager.login(email, password);
    }

    @Then("the login should be successful")
    public void the_login_should_be_successful() {
        assertTrue(context().lastLoginResult, "Login should be successful");
    }

    @Then("the login should fail")
    public void the_login_should_fail() {
        assertFalse(context().lastLoginResult, "Login should fail");
    }

    @Given("an existing client account with email {string} and password {string} for update")
    public void an_existing_client_account_with_email_and_password_for_update(String email, String password) {
        context().clientManager.createAccount("ToUpdate", email, password);
        context().emailForUpdate = email;
    }

    @When("the client updates the name to {string} and email to {string} and password to {string}")
    public void the_client_updates_the_name_to_and_email_to_and_password_to(String newName, String newEmail, String newPassword) {
        Client original = context().clientManager.getAccountByEmail(context().emailForUpdate)
                .orElseThrow(() -> new AssertionError("Original account for update not found"));
        try {
            context().clientManager.updateAccount(original.getCustomerId(), newName, newEmail, newPassword);
            context().lastException = null;
        } catch (Exception e) {
            context().lastException = e;
        }
    }

    @Then("the updated account has email {string}")
    public void the_updated_account_has_email(String expectedEmail) {
        Optional<Client> updated = context().clientManager.getAccountByEmail(expectedEmail);
        assertTrue(updated.isPresent(), "Updated account with email " + expectedEmail + " not found");
    }

    @Given("an existing client account with email {string} and password {string} for deletion")
    public void an_existing_client_account_with_email_and_password_for_deletion(String email, String password) {
        context().clientManager.createAccount("ToDelete", email, password);
        context().emailForDeletion = email;
    }

    @When("the client confirms account deletion")
    public void the_client_confirms_account_deletion() {
        Client client = context().clientManager.getAccountByEmail(context().emailForDeletion)
                .orElseThrow(() -> new AssertionError("Account for deletion not found"));
        boolean deleted = context().clientManager.deleteAccount(client.getCustomerId(), true);
        assertTrue(deleted, "Deletion should return true");
    }

    @When("the client does not confirm account deletion")
    public void the_client_does_not_confirm_account_deletion() {
        Client client = context().clientManager.getAccountByEmail(context().emailForDeletion)
                .orElseThrow(() -> new AssertionError("Account for deletion not found"));
        boolean deleted = context().clientManager.deleteAccount(client.getCustomerId(), false);
        assertFalse(deleted, "Account should not be deleted without confirmation");
    }

    @Then("the account should no longer be retrievable")
    public void the_account_should_no_longer_be_retrievable() {
        Optional<Client> found = context().clientManager.getAccountByEmail(context().emailForDeletion);
        assertTrue(found.isEmpty(), "Account should no longer be retrievable after deletion");
    }
}