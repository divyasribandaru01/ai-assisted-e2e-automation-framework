package com.aiqa.pages;

import org.openqa.selenium.By;

/**
 * Covers all three checkout screens (info -> overview -> complete).
 *
 * [Copilot] Generated with generate-page-object.prompt.md from the three page HTMLs.
 */
public class CheckoutPage extends BasePage {

    // Step 1 - your information
    private final By firstName  = By.id("first-name");
    private final By lastName   = By.id("last-name");
    private final By postalCode = By.id("postal-code");
    private final By continueBtn = By.id("continue");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    // Step 2 - overview
    private final By itemTotal  = By.cssSelector("[data-test='subtotal-label']");
    private final By finishBtn  = By.id("finish");

    // Step 3 - complete
    private final By completeHeader = By.cssSelector("[data-test='complete-header']");

    public CheckoutPage enterDetails(String first, String last, String zip) {
        type(firstName, first);
        type(lastName, last);
        type(postalCode, zip);
        click(continueBtn);
        return this;
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    /** "Item total: $29.99" -> 29.99 */
    public double getItemTotal() {
        return Double.parseDouble(getText(itemTotal).replaceAll("[^0-9.]", ""));
    }

    public CheckoutPage finish() {
        click(finishBtn);
        return this;
    }

    public String getConfirmationMessage() {
        return getText(completeHeader);
    }
}
