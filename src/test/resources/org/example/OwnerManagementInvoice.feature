Feature: O4 - Owner manages invoices
  As an owner, I want to oversee the entire billing process
  so that I can ensure accuracy, transparency, and financial control.

  # US-O4.1: Review Created Invoices
  Scenario: Owner reviews created invoices and sees details
    Given a client with id "C-Owner-1" and prepaid balance 100.0
    And a station "Owner Station" with address "Owner Street 1" and an AC charger "OWN-AC-1"
    And AC price 0.5 per kWh and 0.1 per minute is configured for that station
    When the client completes a charging session of 20.0 kWh and 60 minutes on charger "OWN-AC-1"
    Then an invoice should be created for this client
    And the owner can view all invoices
    And the owner can see the invoice details including amount energy duration and session reference

    # Bearbeiten innerhalb eines erlaubten Zeitraums
  Scenario: Owner edits an invoice within the allowed period and changes are tracked
    Given a client with id "C-Owner-2" and prepaid balance 100.0
    And a station "Editable Station" with address "Edit Street 1" and an AC charger "ED-AC-1"
    And AC price 0.5 per kWh and 0.1 per minute is configured for that station
    When the client completes a charging session of 10.0 kWh and 30 minutes on charger "ED-AC-1"
    Then an invoice should be created for this client
    When the owner edits the invoice amount to 15.0 with reason "Manual correction"
    Then the invoice amount should be 15.0
    And the invoice change log should contain the reason "Manual correction"

  Scenario: Owner cancels an invoice and the cancellation is tracked
    Given a client with id "C-Owner-3" and prepaid balance 100.0
    And a station "Cancel Station" with address "Cancel Street 1" and an AC charger "CA-AC-1"
    And AC price 0.5 per kWh and 0.1 per minute is configured for that station
    When the client completes a charging session of 5.0 kWh and 20 minutes on charger "CA-AC-1"
    Then an invoice should be created for this client
    When the owner cancels the invoice with reason "Customer complaint"
    Then the invoice should be marked as cancelled
    And the invoice change log should contain the reason "Customer complaint"