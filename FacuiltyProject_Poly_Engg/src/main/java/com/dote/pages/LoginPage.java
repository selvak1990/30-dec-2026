package com.dote.pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginBtn = By.xpath("//input[@name='login']");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void login(String user, String pass) {
        WebElement u = wait.until(ExpectedConditions.visibilityOfElementLocated(username));
        u.clear(); u.sendKeys(user);
        WebElement p = driver.findElement(password);
        p.clear(); p.sendKeys(pass);
        wait.until(ExpectedConditions.elementToBeClickable(loginBtn)).click();
    }
}