package ru.mephi.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ArticlePage extends SitePage {
    private static final By HEADING = By.tagName("h1");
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

    public FeedPage returnHome() {
        follow(visible(HOME));
        return new FeedPage(driver);
    }
}
