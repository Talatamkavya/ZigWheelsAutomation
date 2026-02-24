
Feature: Identify Used Cars

@regression
Scenario: Retrieve and display popular used car models in Chennai
  Given the user is on the ZigWheels home page
  When the user goes to Used Cars and selects Chennai in the filter
  Then the system should list all popular models
  Then display carnames and prices