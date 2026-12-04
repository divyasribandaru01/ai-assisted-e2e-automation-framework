package com.aiqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/**
 * [Copilot] Generated with generate-page-object.prompt.md. Reviewed: Copilot first built
 * the add-to-cart locator by product index; changed to a data-test id built from the
 * product name, which survives re-ordering of the product grid.
 */
public class InventoryPage extends BasePage {

    private final By pageTitle   = By.cssSelector("[data-test='title']");
    private final By itemNames   = By.cssSelector("[data-test='inventory-item-name']");
    private final By itemPrices  = By.cssSelector("[data-test='inventory-item-price']");
    private final By sortDropdown = By.cssSelector("[data-test='product-sort-container']");
    private final By cartBadge   = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By cartLink    = By.cssSelector("[data-test='shopping-cart-link']");

    public boolean isLoaded() {
        return isDisplayed(pageTitle) && getText(pageTitle).equals("Products");
    }

    /** "Sauce Labs Backpack" -> add-to-cart-sauce-labs-backpack */
    public InventoryPage addToCart(String productName) {
        String id = "add-to-cart-" + productName.toLowerCase().replace(" ", "-");
        click(By.cssSelector("[data-test='" + id + "']"));
        return this;
    }

    public int getCartCount() {
        List<WebElement> badge = driver.findElements(cartBadge);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText());
    }

    public void sortBy(String visibleText) {
        new Select(waitVisible(sortDropdown)).selectByVisibleText(visibleText);
    }

    public List<String> getProductNames() {
        return findAll(itemNames).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public List<Double> getProductPrices() {
        return findAll(itemPrices).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .collect(Collectors.toList());
    }

    public CartPage openCart() {
        click(cartLink);
        return new CartPage();
    }
}
