package ru.mephi.web.pages;

import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SearchPage extends SitePage {
    private static final By FIELD = By.cssSelector("input[name='s'], form[role='search'] input[type='search']");
    private static final By TOGGLE = By.cssSelector(
            "header .search-icon, .js-search-icon, .search-toggle, header [aria-label*='Поиск'], header [aria-label*='поиск'], "
                    + "header [title*='Поиск'], header .search-button");
    // Рекомендации внутри main отображаются даже при пустой выдаче.
    private static final By TITLES = By.xpath(
            "//main//*[self::h2 or contains(@class,'post-card__title') or contains(@class,'entry-title')]"
                    + "//a[not(ancestor::*[@id='related-posts'])]");
    private static final By EMPTY = By.cssSelector("main .no-results h1.page-title");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public SearchPage submit(String query) {
        if (driver.findElements(FIELD).stream().noneMatch(WebElement::isDisplayed)) {
            visible(TOGGLE).click();
        }
        WebElement input = visible(FIELD);
        String previous = driver.getCurrentUrl();
        input.clear();
        input.sendKeys(query, Keys.ENTER);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(previous)));
        return this;
    }

    public String matchingTitle(String phrase) {
        return wait.withMessage("В выдаче нет заголовка со словом «" + phrase + "»")
                .until(d -> d.findElements(TITLES).stream()
                        .filter(WebElement::isDisplayed)
                        .map(WebElement::getText)
                        .filter(title -> title.toLowerCase(Locale.ROOT).contains(phrase))
                        .findFirst().orElse(null));
    }

    public String emptyMessage() {
        return visible(EMPTY).getText().strip();
    }

    public boolean hasResults() {
        return driver.findElements(TITLES).stream().anyMatch(WebElement::isDisplayed);
    }
}
