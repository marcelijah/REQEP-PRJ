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
    Then the client sees the following invoices sorted by date descending:
      | Energy   | Duration | Total Cost |
      | 20.0 kWh | 60 min   | 16.0       |
      | 10.0 kWh | 30 min   | 8.0        |
