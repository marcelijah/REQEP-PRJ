Feature: O2 - Owner sets prices for stations
  As an owner, I want to define and adjust pricing rules for each station
  so that I can control revenue and maintain consistent billing logic.

  Background:
    Given an empty station network

  # US-O2.1: Update AC/DC Prices
  Scenario: Update AC prices for a station multiple times per day
    Given the owner creates a station "Pricing Station" at "Price Street 1"
    And the owner adds a charger "P-AC-1" of type "AC" with power 11.0 kW to this station
    When the owner sets AC price to 0.5 per kWh and 0.1 per minute for this station
    And the owner sets AC price to 0.6 per kWh and 0.15 per minute for this station
    Then the AC price per kWh for this station should be 0.6

  Scenario: Session keeps the price valid from its start time
    Given the owner creates a station "Session Price Station" at "Session Street 1"
    And the owner adds a charger "SP-AC-1" of type "AC" with power 11.0 kW to this station
    And the owner sets AC price to 0.4 per kWh and 0.1 per minute for this station
    And a test client with id "C-Price" and prepaid balance 100.0
    When the client starts a charging session at this station using charger "SP-AC-1"
    And the owner sets AC price to 0.8 per kWh and 0.2 per minute for this station
    And the session is stopped with 10.0 kWh and 30 minutes
    Then the session should use the original price per kWh 0.4 and per minute 0.1

  # US-O2.2: Update Duration Prices
  Scenario: Configure and update duration-based prices for a station
    Given the owner creates a station "Duration Station" at "Duration Street 1"
    When the owner configures duration price rules for this station
    Then the station should have at least 2 duration price rule

     # US-O2.3: Day-Specific Pricing
  Scenario Outline: Set specific prices for different days of the week
    Given the owner creates a station "Weekly Station" at "Week St 1"
    And the owner sets AC price to 0.50 per kWh and 0.10 per minute for this station
    When the owner sets AC price for "<day>" to <kwh_price> per kWh and <min_price> per minute for this station
    Then on "<day>" the effective AC price per kWh should be <kwh_price>

    Examples:
      | day       | kwh_price | min_price |
      | MONDAY    | 0.60      | 0.15      |
      | SATURDAY  | 0.30      | 0.05      |
      | SUNDAY    | 0.30      | 0.00      |

  Scenario: Fallback to standard price if no daily price is set
    Given the owner creates a station "Fallback Station" at "Fallback St 1"
    And the owner sets AC price to 0.50 per kWh and 0.10 per minute for this station
    And the owner sets AC price for "SATURDAY" to 0.30 per kWh and 0.05 per minute for this station
    Then on "WEDNESDAY" the effective AC price per kWh should be 0.50

  # EDGE CASE
  Scenario: Set price to zero for a free charging promotion
    Given the owner creates a station "Free Station" at "Promo St 1"
    And the owner adds a charger "FREE-1" of type "AC" with power 22.0 kW to this station
    When the owner sets AC price to 0.0 per kWh and 0.0 per minute for this station
    Then the AC price per kWh for this station should be 0.0