package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ArticlePage {
    private static final By HEADING = By.xpath(
            "//android.webkit.WebView//*[@resource-id='pcs-edit-section-title' or @resource-id='firstHeading']");
    private final WebDriverWait wait;

    ArticlePage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING)).getText().strip();
    }
}
