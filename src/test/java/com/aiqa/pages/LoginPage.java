package com.aiqa.pages;

import com.aiqa.config.ConfigReader;
import org.openqa.selenium.By;

/**
 * [Copilot] Generated with .github/prompts/generate-page-object.prompt.md
 * by pasting the login form HTML. Accepted as-is after checking locators in DevTools.
 */
public class LoginPage extends BasePage {

    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton   = By.id("login-button");
    private final By errorMessage  = By.cssSelector("[data-test='error']");

    public LoginPage open() {
        driver.get(ConfigReader.get("ui.baseUrl"));
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return new InventoryPage();
    }

    public void attemptLogin(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }
}
