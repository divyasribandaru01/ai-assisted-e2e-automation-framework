@ui @cart
  Feature: Remove items from the shopping cart
    As a shopper
  I want to remove items from my cart
  So that I only buy What I want

  Background:
    Given I am logged in as a standard user

    @smoke
    Scenario: Remove an item from the cart
      When I add "Sauce Labs Backpack" to the cart
      And I open the cart
      And I remove "Sauce Labs Backpack" from the cart
      Then the cart badge should show 0
      And the cart should be empty

      Scenario Outline: Remove a specific item while keeping other items
        When I add "<product>" to the cart
        And I add "<remaining_product>" to the cart
        And I open the cart
        And I remove "<product>" from the cart
        Then the cart badge should show 1
        And "<remaining_product>" should remain in the cart

        Examples:
          | product                 | remaining_product         |
          | Sauce Labs Backpack     | Sauce Labs Bike Light     |
          | Sauce Labs Bolt T-Shirt   | Sauce Labs Fleece Jacket   |