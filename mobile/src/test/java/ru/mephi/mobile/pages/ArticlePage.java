package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ArticlePage {
    private static final By HEADING = By.xpath(
            "//android.webkit.WebView//*[@resource-id='pcs-edit-section-title'"
                    + " or @resource-id='firstHeading' or @heading='true']"
                    + " | //*[@resource-id='org.wikipedia:id/view_page_title_text']");
    // WebView может передать заголовок первым текстовым узлом без HTML-идентификатора.
    private static final By FIRST_TEXT = By.xpath(
            "(//android.webkit.WebView//android.widget.TextView"
                    + "[@displayed='true' and (normalize-space(@text)!='' or normalize-space(@content-desc)!='')])[1]");
    private final WebDriverWait wait;

    ArticlePage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.ignoring(StaleElementReferenceException.class);
    }

    public String heading() {
        return wait.withMessage("В статье не появился заголовок").until(driver -> {
            for (By locator : new By[] {HEADING, FIRST_TEXT}) {
                for (WebElement element : driver.findElements(locator)) {
                    if (!element.isDisplayed()) {
                        continue;
                    }
                    String title = element.getText();
                    if (title == null || title.isBlank()) {
                        title = element.getAttribute("content-desc");
                    }
                    if (title != null && !title.isBlank()) {
                        return title.strip();
                    }
                }
            }
            return null;
        });
    }
}
