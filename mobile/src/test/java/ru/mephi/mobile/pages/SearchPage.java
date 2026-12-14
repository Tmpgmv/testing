package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchPage {
    private static final By INPUT = By.id("org.wikipedia:id/search_src_text");
    private static final By TITLE = By.id("org.wikipedia:id/page_list_item_title");
    private static final By CLEAR = By.id("org.wikipedia:id/search_close_btn");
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

    public String query() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT)).getText();
    }
}
