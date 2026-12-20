package ru.mephi.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class SearchPage extends BasePage {
    private static final By NAVIGATE_UP = AppiumBy.accessibilityId("Navigate up");
    private static final By INPUT = By.id("org.wikipedia:id/search_src_text");
    private static final By TITLE = By.id("org.wikipedia:id/page_list_item_title");
    private static final By CLEAR = By.id("org.wikipedia:id/search_close_btn");
    private static final By NO_RESULTS = By.xpath(
            "//*[starts-with(@text,'No results') or starts-with(@text,'No matches')]");

    SearchPage(AndroidDriver driver) {
        super(driver);
    }

    public SearchPage search(String query) {
        clickable(INPUT).sendKeys(query);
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
        click(CLEAR);
        waitUntilHidden(TITLE);
    }

    public String emptyMessage() {
        return visible(NO_RESULTS).getText();
    }

    public boolean hasTitle(String title) {
        return driver.findElements(TITLE).stream()
                .anyMatch(item -> item.isDisplayed() && title.equals(item.getText()));
    }

    public boolean hasResults() {
        return driver.findElements(TITLE).stream().anyMatch(WebElement::isDisplayed);
    }

    public SearchPage replaceQuery(String query) {
        clickable(INPUT).clear();
        return search(query);
    }

    public WikipediaPage close() {
        click(NAVIGATE_UP);
        waitUntilHidden(INPUT);
        return new WikipediaPage(driver);
    }

    public String query() {
        return visible(INPUT).getText();
    }
}
