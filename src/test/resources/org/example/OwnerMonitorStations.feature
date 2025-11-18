Feature: O3 - Owner monitors charging stations
  As an owner, I want to monitor all station activities and performance metrics
  so that I can ensure smooth operation and detect problems early.

  # US-O3.1: Monitor Charging Station Status
  Scenario: View real-time status of all charging points at a site
    Given an empty station network
    And the owner creates a station "Status Station" at "Status Street 1"
    And the owner adds a charger "ST-AC-1" of type "AC" with power 11.0 kW to this station
    And the owner adds a charger "ST-AC-2" of type "AC" with power 11.0 kW to this station
    And a test client with id "C-Status" and prepaid balance 50.0
    And the owner sets AC price to 0.5 per kWh and 0.1 per minute for this station
    When the client starts a charging session at this station using charger "ST-AC-1"
    And the owner views the station status dashboard
    Then the dashboard shows charger "ST-AC-1" with status "OPERATIONAL_OCCUPIED"
    And the dashboard shows charger "ST-AC-2" with status "OPERATIONAL_FREE"

  # US-O3.2: Monitor Realtime Workload
  Scenario: View real-time workload and utilization per site
    Given an empty station network
    And the owner creates a station "Workload Station" at "Workload Street 1"
    And the owner adds a charger "WL-AC-1" of type "AC" with power 11.0 kW to this station
    And the owner adds a charger "WL-AC-2" of type "AC" with power 11.0 kW to this station
    And a test client with id "C-Workload" and prepaid balance 50.0
    And the owner sets AC price to 0.5 per kWh and 0.1 per minute for this station
    When the client starts a charging session at this station using charger "WL-AC-1"
    And the owner views the realtime workload
    Then the workload for this station shows 1 active sessions