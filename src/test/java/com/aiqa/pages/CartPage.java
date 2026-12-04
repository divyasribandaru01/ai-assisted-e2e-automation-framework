package com.aiqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class CartPage extends BasePage {

    private final By cartItemNames  = By.cssSelector("[data-test='inventory-item-name']");
    private final By checkoutButton = By.id("checkout");

    public List<String> getItemNames() {
        return findAll(cartItemNames).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public CheckoutPage checkout() {
        click(checkoutButton);
        return new CheckoutPage();
    }
}
