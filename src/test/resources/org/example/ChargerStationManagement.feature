Feature: O1 - Owner manages charging stations and chargers
  As an owner, I want to organize all charging stations and their chargers
  so that I can keep the network structure up to date and operational.

  Background:
    Given an empty station network

  # US-O1.1: Create New Charging Stations
  Scenario Outline: Create a new charging station with name and address
    Given an empty station network
    When the owner creates a station "<name>" at "<address>"
    Then the station should be listed with name "<name>"

    Examples:
      | name            | address         |
      | City Center     | Main Street 1    |
      | Airport         | Terminal Rd 5    |
      | University      | Campus Ave 10    |
      | Mall            | Shopping St 22   |
      | Central Station | Rail St 3        |
      | Hospital        | Health Rd 7      |
      | Harbor          | Dock St 9        |
      | Stadium         | Arena Blvd 4     |
      | Tech Park       | Innovation Way 8 |
      | Old Town        | Market Sq 2      |


  # US-O1.2: Create New Chargers
  Scenario Outline: Add three chargers to a station (3 per location)
    Given the owner creates a station "<station>" at "<address>"
    When the owner adds a charger "<c1>" of type "AC" with power 11.0 kW to this station
    And the owner adds a charger "<c2>" of type "DC" with power 50.0 kW to this station
    And the owner adds a charger "<c3>" of type "DC" with power 150.0 kW to this station
    Then the charger "<c1>" should exist with status "OPERATIONAL_FREE"
    And the charger "<c2>" should exist with status "OPERATIONAL_FREE"
    And the charger "<c3>" should exist with status "OPERATIONAL_FREE"

    Examples:
      | station         | address          | c1        | c2        | c3        |
      | Airport         | Airport Road 10  | AP-AC-1   | AP-DC-1   | AP-DC-2   |
      | City Center     | Main Street 1    | CC-AC-1   | CC-DC-1   | CC-DC-2   |
      | University      | Campus Ave 10    | UNI-AC-1  | UNI-DC-1  | UNI-DC-2  |
      | Mall            | Shopping St 22   | MALL-AC-1 | MALL-DC-1 | MALL-DC-2 |
      | Central Station | Rail St 3        | CS-AC-1   | CS-DC-1   | CS-DC-2   |
      | Hospital        | Health Rd 7      | HOSP-AC-1 | HOSP-DC-1 | HOSP-DC-2 |
      | Harbor          | Dock St 9        | HBR-AC-1  | HBR-DC-1  | HBR-DC-2  |
      | Stadium         | Arena Blvd 4     | STD-AC-1  | STD-DC-1  | STD-DC-2  |
      | Tech Park       | Innovation Way 8 | TP-AC-1   | TP-DC-1   | TP-DC-2   |
      | Old Town        | Market Sq 2      | OT-AC-1   | OT-DC-1   | OT-DC-2   |

  Scenario: Prevent adding a charger with a duplicate ID
    Given the owner creates a station "West Side" at "West Street 2"
    And the owner adds a charger "CH-2" of type "DC" with power 50.0 kW to this station
    When the owner tries to add a charger "CH-2" of type "AC" with power 22.0 kW to this station
    Then the charger creation should fail

  # US-O1.3: Update Charging Stations
  Scenario: Update station name and address and track version changes
    Given the owner creates a station "Old Name" at "Old Address 5"
    When the owner updates the station name to "New Name" and address to "New Address 7"
    Then the station version should be increased

  # US-O1.4: Update Chargers
  Scenario: Update charger type, power level and status for an existing charger
    Given the owner creates a station "Update Station" at "Update Street 1"
    And the owner adds a charger "UP-1" of type "AC" with power 11.0 kW to this station
    When the owner updates charger "UP-1" to type "DC" power 50.0 kW and status "OUT_OF_ORDER"
    Then the charger "UP-1" should exist with status "OUT_OF_ORDER"

  # US-O1.5: Delete Charging Stations
  Scenario: Delete a station without active sessions
    Given the owner creates a station "Temp Station" at "Temp Street 3"
    When the owner deletes this station and no active sessions exist
    Then the station should be removed from the overview

  Scenario: Prevent deleting a station with active sessions
    Given the owner creates a station "Busy Station" at "Busy Street 4"
    And the station "Busy Station" has active sessions
    When the owner tries to delete this station
    Then the station deletion should fail

  # US-O1.6: Delete Chargers
  Scenario: Delete a charger with no active or pending sessions
    Given the owner creates a station "Removable Station" at "Remove Street 1"
    And the owner adds a charger "REM-1" of type "AC" with power 11.0 kW to this station
    When the owner deletes the charger "REM-1" without active sessions
    Then the charger "REM-1" should no longer exist

  Scenario: Prevent deleting a charger with active or pending sessions
    Given the owner creates a station "Charger Busy Station" at "Busy Charger Road 1"
    And the owner adds a charger "BUSY-1" of type "AC" with power 11.0 kW to this station
    And the charger "BUSY-1" has active sessions
    When the owner tries to delete the charger "BUSY-1"
    Then the charger deletion should fail

  # US-O1.7: Read Charger Information
  Scenario: View detailed charger information
    Given the owner creates a station "Info Station" at "Info Street 1"
    And the owner adds a charger "INFO-1" of type "AC" with power 11.0 kW to this station
    When the owner requests information for charger "INFO-1"
    Then the system shows the charger id type status and power level

  # US-O1.8: Read Charging Station Information
  Scenario: View charging station details and associated chargers
    Given the owner creates a station "Overview Station" at "Overview Street 1"
    And the owner adds a charger "OV-AC-1" of type "AC" with power 11.0 kW to this station
    When the owner requests information for station "Overview Station"
    Then the system shows station name address and its associated chargers