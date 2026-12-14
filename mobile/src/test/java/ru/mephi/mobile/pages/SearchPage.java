package ru.mephi.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchPage {
    private static final By NAVIGATE_UP = AppiumBy.accessibilityId("Navigate up");
    private static final By INPUT = By.id("org.wikipedia:id/search_src_text");
    private static final By TITLE = By.id("org.wikipedia:id/page_list_item_title");
    private static final By CLEAR = By.id("org.wikipedia:id/search_close_btn");
    private static final By NO_RESULTS = By.xpath(
            "//*[starts-with(@text,'No results') or starts-with(@text,'No matches')]");
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    SearchPage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public SearchPage search(String query) {
        wait.until(ExpectedConditions.elementToBeClickable(INPUT)).sendKeys(query);
        return this;
    }

    private WebElement result(String title) {
        return wait.until(d -> d.findElements(TITLE).stream()
                .filter(item -> title.equals(item.getText())).findFirst().orElse(null));
    }

    public String resultTitle(String title) {
        return result(title).getText();
    }

    public ArticlePage openArticle(String title) {
        result(title).click();
        return new ArticlePage(driver);
    }

    public void clearQuery() {
        wait.until(ExpectedConditions.elementToBeClickable(CLEAR)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(TITLE));
    }

    public String emptyMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(NO_RESULTS)).getText();
    }

    public boolean hasTitle(String title) {
        return driver.findElements(TITLE).stream()
                .anyMatch(item -> item.isDisplayed() && title.equals(item.getText()));
    }

    public boolean hasResults() {
        return driver.findElements(TITLE).stream().anyMatch(WebElement::isDisplayed);
    }

    public SearchPage replaceQuery(String query) {
        wait.until(ExpectedConditions.elementToBeClickable(INPUT)).clear();
        return search(query);
    }

    public WikipediaPage close() {
        wait.until(ExpectedConditions.elementToBeClickable(NAVIGATE_UP)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(INPUT));
        return new WikipediaPage(driver);
    }

    public String query() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT)).getText();
    }
}
