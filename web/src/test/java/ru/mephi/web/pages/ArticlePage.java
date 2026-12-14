package ru.mephi.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ArticlePage extends SitePage {
    private static final By HEADING = By.tagName("h1");
    private static final By PARAGRAPH = By.cssSelector(
            "article .entry-content p, article [itemprop='articleBody'] p, .post-content p");
    private static final By HOME = By.cssSelector("header a[href='/'], header a[href='https://pcask.ru/'], "
            + ".breadcrumbs a[href='https://pcask.ru/']");

    ArticlePage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return visible(HEADING).getText().strip();
    }

    FeedPage openSection(String section) {
        By category = By.xpath("//a[translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + section + "']"
                + "[ancestor::*[contains(@class,'breadcrumb')] or contains(@rel,'category')"
                + " or ancestor::article or ancestor::main]");
        wait.withMessage("В статье " + driver.getCurrentUrl() + " нет ссылки на рубрику " + section);
        follow(visible(category));
        return new FeedPage(driver);
    }

    public String firstParagraph() {
        return wait.withMessage("В статье нет видимого текста")
                .until(d -> d.findElements(PARAGRAPH).stream()
                        .filter(WebElement::isDisplayed)
                        .map(WebElement::getText)
                        .filter(text -> !text.isBlank())
                        .findFirst().orElse(null));
    }

    public FeedPage backToFeed() {
        driver.navigate().back();
        return new FeedPage(driver);
    }

    public FeedPage returnHome() {
        follow(visible(HOME));
        return new FeedPage(driver);
    }
}
