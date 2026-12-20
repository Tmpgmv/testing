package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

abstract class BasePage {
    final AndroidDriver driver;
    final WebDriverWait wait;

    BasePage(AndroidDriver driver) {
        this(driver, Duration.ofSeconds(25));
    }

    BasePage(AndroidDriver driver, Duration timeout) {
        this.driver = driver;
        wait = new WebDriverWait(driver, timeout);
    }

    WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    WebElement clickable(By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout).until(ExpectedConditions.elementToBeClickable(locator));
    }

    void click(By locator) {
        clickable(locator).click();
    }

    void waitUntilHidden(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }
}
