# [Copilot] Drafted with generate-feature-file.prompt.md, then edited by hand.

@ui @checkout
Feature: Shopping cart and checkout
  As a logged-in shopper
  I want to add products to my cart and check out
  So that I can complete a purchase

  Background:
    Given I am logged in as a standard user

  @smoke @e2e
  Scenario: Complete purchase of two products
    When I add "Sauce Labs Backpack" to the cart
    And I add "Sauce Labs Bike Light" to the cart
    Then the cart badge should show 2
    When I open the cart
    Then the cart should contain "Sauce Labs Backpack" and "Sauce Labs Bike Light"
    When I check out with first name "Kai", last name "Tester" and postal code "560001"
    Then the item total should be 39.98
    When I finish the order
    Then I should see the confirmation "Thank you for your order!"

  @negative
  Scenario: Checkout requires first name
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    And I check out with first name "", last name "Tester" and postal code "560001"
    Then I should see the checkout error "Error: First Name is required"

  Scenario: Sort products by price low to high
    When I sort products by "Price (low to high)"
    Then the products should be sorted by price ascending
