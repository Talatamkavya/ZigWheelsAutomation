Feature: Identify New Bikes

  @regression
  Scenario: Retrieve Honda bikes under 5 Lakhs and check Trending section
    Given the user is on the ZigWheels home page
    When the user hovers over "New Bikes" and selects "Upcoming Bikes"
    And the user scrolls down and selects the upcoming bike by brand bajaj
    Then the system should display name, price, and expected launch date for bikes under 400000
