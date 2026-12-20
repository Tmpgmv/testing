package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class WikipediaPage extends BasePage {
    private static final By SKIP = By.id("org.wikipedia:id/fragment_onboarding_skip_button");
    private static final By SEARCH = By.id("org.wikipedia:id/search_container");

    public WikipediaPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean searchAvailable() {
        return clickable(SEARCH, Duration.ofSeconds(15)).isDisplayed();
    }

    public SearchPage openSearch() {
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(SKIP),
                ExpectedConditions.visibilityOfElementLocated(SEARCH)));
        if (!driver.findElements(SKIP).isEmpty()) {
            click(SKIP);
        }
        click(SEARCH);
        return new SearchPage(driver);
    }
}
