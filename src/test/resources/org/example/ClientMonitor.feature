Feature: C2 - Client monitors charging stations
  As a client, I want to see all available charging stations and their real-time status
  so that I can choose the best location to charge my vehicle.

  # US-C2.1: Search Charging Stations
  Scenario: Search charging stations by location text and see type and status
    Given an empty station network
    And the owner creates a station "Airport" at "Airport Road 10"
    And the owner adds a charger "AP-AC-1" of type "AC" with power 11.0 kW to this station
    And the owner adds a charger "AP-DC-1" of type "DC" with power 50.0 kW to this station
    When a client searches for stations with text "Airport"
    Then the search results should contain a station named "Airport"
    And the search results should show charger "AP-AC-1" with type "AC" and its current status
    And the search results should show charger "AP-DC-1" with type "DC" and its current status

  Scenario: Search charging stations with no matching location
    Given an empty station network
    And the owner creates a station "City Center" at "Main Street 1"
    When a client searches for stations with text "Harbor"
    Then no stations should be returned

  # US-C2.2: Start Charging Session
  Scenario: Start a charging session when prepaid balance is sufficient
    Given an empty station network
    And the owner creates a station "City Center" at "Main Street 1"
    And the owner adds a charger "CH-1" of type "AC" with power 11.0 kW to this station
    And the owner sets AC price to 0.5 per kWh and 0.1 per minute for this station
    And a test client with id "C-1" and prepaid balance 50.0
    When the client starts a charging session at this station using charger "CH-1"
    Then the session should be active
    And the session should log a start time
    And the session should store the charging mode as "AC"

  Scenario: Do not start charging session when prepaid balance is insufficient
    Given an empty station network
    And the owner creates a station "Low Balance Station" at "Low Street 1"
    And the owner adds a charger "LB-AC-1" of type "AC" with power 11.0 kW to this station
    And the owner sets AC price to 0.5 per kWh and 0.1 per minute for this station
    And a test client with id "C-2" and prepaid balance 0.0
    When the client starts a charging session at this station using charger "LB-AC-1"
    Then the session start should fail due to insufficient balance