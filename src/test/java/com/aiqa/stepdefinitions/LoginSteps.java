package com.aiqa.stepdefinitions;

import com.aiqa.config.ConfigReader;
import com.aiqa.pages.InventoryPage;
import com.aiqa.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginSteps {

    private LoginPage loginPage;
    private InventoryPage inventoryPage;

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        loginPage = new LoginPage().open();
    }

    @When("I log in with valid credentials")
    public void iLogInWithValidCredentials() {
        inventoryPage = loginPage.loginAs(ConfigReader.get("ui.username"), ConfigReader.get("ui.password"));
    }

    @When("I log in as the locked out user")
    public void iLogInAsLockedOutUser() {
        loginPage.attemptLogin(ConfigReader.get("ui.lockedUser"), ConfigReader.get("ui.password"));
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        loginPage.attemptLogin(username, password);
    }

    @Then("I should see the products page")
    public void iShouldSeeTheProductsPage() {
        Assert.assertTrue(inventoryPage.isLoaded(), "Products page did not load");
    }

    @Then("I should see the error {string}")
    public void iShouldSeeTheError(String expected) {
        Assert.assertEquals(loginPage.getErrorMessage(), expected);
    }
}
