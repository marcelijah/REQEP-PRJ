Feature: O2 - Owner sets prices for locations
  As an owner, I want to define and adjust pricing rules for each location
  so that I can control revenue and maintain consistent billing logic.

  # US-O2.1: Update AC/DC Prices
  Scenario: Update AC prices for a station multiple times per day
    Given an empty station network
    And the owner creates a station "Pricing Station" at "Price Street 1"
    And the owner adds a charger "P-AC-1" of type "AC" with power 11.0 kW to this station
    When the owner sets AC price to 0.5 per kWh and 0.1 per minute for this station
    And the owner sets AC price to 0.6 per kWh and 0.15 per minute for this station
    Then the AC price per kWh for this station should be 0.6

  Scenario: Session keeps the price valid from its start time
    Given an empty station network
    And the owner creates a station "Session Price Station" at "Session Street 1"
    And the owner adds a charger "SP-AC-1" of type "AC" with power 11.0 kW to this station
    And the owner sets AC price to 0.4 per kWh and 0.1 per minute for this station
    And a test client with id "C-Price" and prepaid balance 100.0
    When the client starts a charging session at this station using charger "SP-AC-1"
    And the owner sets AC price to 0.8 per kWh and 0.2 per minute for this station
    And the session is stopped with 10.0 kWh and 30 minutes
    Then the session should use the original price per kWh 0.4 and per minute 0.1

  # US-O2.2: Update Duration Prices
  Scenario: Configure and update duration-based prices for a station
    Given an empty station network
    And the owner creates a station "Duration Station" at "Duration Street 1"
    When the owner configures duration price rules for this station
    Then the station should have at least 2 duration price rule