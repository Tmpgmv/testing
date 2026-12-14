package ru.mephi.mobile.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ArticlePage {
    // Заголовок совпадает с названием WebView. Первый TextView может содержать подзаголовок.
    private static final By HEADING = By.xpath(
            "//android.webkit.WebView//*[@displayed='true' and normalize-space(@text)!=''"
                    + " and @text=ancestor::android.webkit.WebView[1]/@text]");
    private static final By WEB_VIEW = By.className("android.webkit.WebView");
    private static final By TEXT = By.xpath(
            "//android.webkit.WebView//*[@displayed='true' and string-length(@text) >= 20]");
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    ArticlePage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.ignoring(StaleElementReferenceException.class);
    }

    public String heading() {
        return wait.withMessage("В статье не появился заголовок").until(d -> d.findElements(HEADING).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .filter(title -> title != null && !title.isBlank())
                .map(String::strip)
                .findFirst().orElse(null));
    }

    private List<String> visibleText() {
        return driver.findElements(TEXT).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .filter(text -> text != null && !text.isBlank())
                .distinct().toList();
    }

    public List<String> readableFragments() {
        return wait.withMessage("В статье нет видимых фрагментов текста").until(d -> {
            List<String> fragments = visibleText();
            return fragments.isEmpty() ? null : fragments;
        });
    }

    public void scrollDown() {
        Rectangle area = driver.findElement(WEB_VIEW).getRect();
        driver.executeScript("mobile: swipeGesture", Map.of(
                "left", area.x, "top", area.y + area.height / 5,
                "width", area.width, "height", area.height * 3 / 5,
                "direction", "up", "percent", 0.8));
    }

    public List<String> changedFragments(List<String> previous) {
        return wait.withMessage("Текст статьи не изменился после прокрутки").until(d -> {
            List<String> current = visibleText();
            return current.isEmpty() || current.equals(previous) ? null : current;
        });
    }
}
