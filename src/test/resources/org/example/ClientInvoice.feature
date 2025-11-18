Feature: C3 - Client reviews invoices
  As a client, I want to access an overview of all my invoices and payments
  so that I can easily track my charging expenses and remaining balance.

  # US-C3.1: Review Created Invoices
  Scenario: Client sees their invoices sorted by session start time
    Given a client with id "C-1" and prepaid balance 100.0
    And a station "City Center" with address "Main Street 1" and an AC charger "CH-1"
    And AC price 0.5 per kWh and 0.1 per minute is configured for that station
    When the client completes a charging session of 10.0 kWh and 30 minutes on charger "CH-1"
    And the client completes a charging session of 20.0 kWh and 60 minutes on charger "CH-1"
    Then the client can review their invoices sorted by session start time

  Scenario: Client can download an invoice as PDF
    Given a client with id "C-2" and prepaid balance 100.0
    And a station "Mall" with address "Mall Street 5" and an AC charger "M-AC-1"
    And AC price 0.4 per kWh and 0.1 per minute is configured for that station
    When the client completes a charging session of 15.0 kWh and 45 minutes on charger "M-AC-1"
    Then an invoice should be created for this client
    And generating a PDF for the invoice should succeed