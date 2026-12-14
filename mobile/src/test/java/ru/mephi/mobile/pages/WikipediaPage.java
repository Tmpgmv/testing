package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WikipediaPage {
    private static final By SKIP = By.id("org.wikipedia:id/fragment_onboarding_skip_button");
    private static final By SEARCH = By.id("org.wikipedia:id/search_container");
    private final AndroidDriver driver;

    public WikipediaPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean searchAvailable() {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.elementToBeClickable(SEARCH)).isDisplayed();
    }

    public SearchPage openSearch() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(SKIP),
                ExpectedConditions.visibilityOfElementLocated(SEARCH)));
        if (!driver.findElements(SKIP).isEmpty()) {
            driver.findElement(SKIP).click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH)).click();
        return new SearchPage(driver);
    }
}
