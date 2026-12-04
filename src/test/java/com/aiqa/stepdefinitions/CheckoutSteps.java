package com.aiqa.stepdefinitions;

import com.aiqa.config.ConfigReader;
import com.aiqa.pages.CartPage;
import com.aiqa.pages.CheckoutPage;
import com.aiqa.pages.InventoryPage;
import com.aiqa.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * [Copilot] Generated from checkout.feature with Copilot Chat. Reviewed: Copilot compared
 * prices as doubles with assertEquals(a, b); added a 0.001 delta to avoid float errors.
 */
public class CheckoutSteps {

    private InventoryPage inventoryPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;

    @Given("I am logged in as a standard user")
    public void iAmLoggedInAsAStandardUser() {
        inventoryPage = new LoginPage().open()
                .loginAs(ConfigReader.get("ui.username"), ConfigReader.get("ui.password"));
        Assert.assertTrue(inventoryPage.isLoaded(), "Login failed in Background");
    }

    @When("I add {string} to the cart")
    public void iAddToTheCart(String product) {
        inventoryPage.addToCart(product);
    }

    @Then("the cart badge should show {int}")
    public void theCartBadgeShouldShow(int expected) {
        Assert.assertEquals(inventoryPage.getCartCount(), expected);
    }

    @When("I open the cart")
    public void iOpenTheCart() {
        cartPage = inventoryPage.openCart();
    }

    @Then("the cart should contain {string} and {string}")
    public void theCartShouldContain(String first, String second) {
        List<String> items = cartPage.getItemNames();
        Assert.assertTrue(items.contains(first), first + " missing from cart: " + items);
        Assert.assertTrue(items.contains(second), second + " missing from cart: " + items);
    }

    @When("I check out with first name {string}, last name {string} and postal code {string}")
    public void iCheckOutWith(String first, String last, String zip) {
        checkoutPage = cartPage.checkout().enterDetails(first, last, zip);
    }

    @Then("the item total should be {double}")
    public void theItemTotalShouldBe(double expected) {
        Assert.assertEquals(checkoutPage.getItemTotal(), expected, 0.001);
    }

    @When("I finish the order")
    public void iFinishTheOrder() {
        checkoutPage.finish();
    }

    @Then("I should see the confirmation {string}")
    public void iShouldSeeTheConfirmation(String expected) {
        Assert.assertEquals(checkoutPage.getConfirmationMessage(), expected);
    }

    @Then("I should see the checkout error {string}")
    public void iShouldSeeTheCheckoutError(String expected) {
        Assert.assertEquals(checkoutPage.getErrorMessage(), expected);
    }

    @When("I sort products by {string}")
    public void iSortProductsBy(String option) {
        inventoryPage.sortBy(option);
    }

    @Then("the products should be sorted by price ascending")
    public void productsSortedByPriceAscending() {
        List<Double> actual = inventoryPage.getProductPrices();
        List<Double> sorted = new ArrayList<>(actual);
        Collections.sort(sorted);
        Assert.assertEquals(actual, sorted, "Prices are not in ascending order");
    }

    @When("I remove {string} from the cart")
    public void iRemoveFromTheCart(String product) {
        cartPage.removeItem(product);
    }

    @Then("the cart should be empty")
    public void theCartShouldBeEmpty() {
        Assert.assertTrue(cartPage.isEmpty(), "Cart is not empty");
    }

    @Then("{string} should remain in the cart")
    public void theProductShouldRemainInTheCart(String product) {
        Assert.assertTrue(
                cartPage.getItemNames().contains(product),
                product + " is missing from the cart"
        );
    }
}
