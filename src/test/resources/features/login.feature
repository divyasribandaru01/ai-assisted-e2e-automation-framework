# [Copilot] Scenarios drafted with .github/prompts/generate-feature-file.prompt.md
# from the user story "As a shopper I want to log in so I can buy products".
# Reviewed: removed one duplicate scenario, added the Scenario Outline.

@ui @login
Feature: Login
  As a shopper
  I want to log in to SauceDemo
  So that I can browse and buy products

  Background:
    Given I am on the login page

  @smoke
  Scenario: Successful login with valid credentials
    When I log in with valid credentials
    Then I should see the products page

  @negative
  Scenario: Locked out user cannot log in
    When I log in as the locked out user
    Then I should see the error "Epic sadface: Sorry, this user has been locked out."

  @negative
  Scenario Outline: Login fails with invalid input
    When I log in with username "<username>" and password "<password>"
    Then I should see the error "<error>"

    Examples:
      | username      | password     | error                                                                     |
      |               | secret_sauce | Epic sadface: Username is required                                        |
      | standard_user |              | Epic sadface: Password is required                                        |
      | wrong_user    | wrong_pass   | Epic sadface: Username and password do not match any user in this service |
