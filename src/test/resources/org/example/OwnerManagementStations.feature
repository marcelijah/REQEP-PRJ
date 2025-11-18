Feature: O1 - Owner manages charging stations and chargers
  As an owner, I want to organize all charging stations and their chargers
  so that I can keep the network structure up to date and operational.

  # US-O1.1: Create New Charging Stations
  Scenario: Create a new charging station with name and address
    Given an empty station network
    When the owner creates a station "City Center" at "Main Street 1"
    Then the station should be listed with name "City Center"

  # US-O1.2: Create New Chargers
  Scenario: Add a new charger with unique ID to a station
    Given an empty station network
    And the owner creates a station "Airport" at "Airport Road 10"
    When the owner adds a charger "AP-AC-1" of type "AC" with power 11.0 kW to this station
    Then the charger "AP-AC-1" should exist with status "OPERATIONAL_FREE"

  Scenario: Prevent adding a charger with a duplicate ID
    Given an empty station network
    And the owner creates a station "West Side" at "West Street 2"
    And the owner adds a charger "CH-2" of type "DC" with power 50.0 kW to this station
    When the owner tries to add a charger "CH-2" of type "AC" with power 22.0 kW to this station
    Then the charger creation should fail

  # US-O1.3: Update Charging Stations
  Scenario: Update station name and address and track version changes
    Given an empty station network
    And the owner creates a station "Old Name" at "Old Address 5"
    When the owner updates the station name to "New Name" and address to "New Address 7"
    Then the station version should be increased

  # US-O1.4: Update Chargers
  Scenario: Update charger type, power level and status for an existing charger
    Given an empty station network
    And the owner creates a station "Update Station" at "Update Street 1"
    And the owner adds a charger "UP-1" of type "AC" with power 11.0 kW to this station
    When the owner updates charger "UP-1" to type "DC" power 50.0 kW and status "OUT_OF_ORDER"
    Then the charger "UP-1" should exist with status "OUT_OF_ORDER"

  # US-O1.5: Delete Charging Stations
  Scenario: Delete a station without active sessions
    Given an empty station network
    And the owner creates a station "Temp Station" at "Temp Street 3"
    When the owner deletes this station and no active sessions exist
    Then the station should be removed from the overview

  Scenario: Prevent deleting a station with active sessions
    Given an empty station network
    And the owner creates a station "Busy Station" at "Busy Street 4"
    And the station "Busy Station" has active sessions
    When the owner tries to delete this station
    Then the station deletion should fail

  # US-O1.6: Delete Chargers
  Scenario: Delete a charger with no active or pending sessions
    Given an empty station network
    And the owner creates a station "Removable Station" at "Remove Street 1"
    And the owner adds a charger "REM-1" of type "AC" with power 11.0 kW to this station
    When the owner deletes the charger "REM-1" without active sessions
    Then the charger "REM-1" should no longer exist

  Scenario: Prevent deleting a charger with active or pending sessions
    Given an empty station network
    And the owner creates a station "Charger Busy Station" at "Busy Charger Road 1"
    And the owner adds a charger "BUSY-1" of type "AC" with power 11.0 kW to this station
    And the charger "BUSY-1" has active sessions
    When the owner tries to delete the charger "BUSY-1"
    Then the charger deletion should fail

  # US-O1.7: Read Charger Information
  Scenario: View detailed charger information
    Given an empty station network
    And the owner creates a station "Info Station" at "Info Street 1"
    And the owner adds a charger "INFO-1" of type "AC" with power 11.0 kW to this station
    When the owner requests information for charger "INFO-1"
    Then the system shows the charger id type status and power level

  # US-O1.8: Read Charging Station Information
  Scenario: View charging station details and associated chargers
    Given an empty station network
    And the owner creates a station "Overview Station" at "Overview Street 1"
    And the owner adds a charger "OV-AC-1" of type "AC" with power 11.0 kW to this station
    When the owner requests information for station "Overview Station"
    Then the system shows station name address and its associated chargers