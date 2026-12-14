package ru.mephi.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class FeedPage extends SitePage {
    private static final By TITLE = By.cssSelector("article h2 a, .post-card__title a, main h2 a");
    private static final By SECOND_PAGE = By.linkText("2");
    private static final By CURRENT_PAGE = By.cssSelector(".page-numbers.current, [aria-current='page'].page-numbers");
    private static final By HEADING = By.tagName("h1");

    public FeedPage(WebDriver driver) {
        super(driver);
    }

    public FeedPage open() {
        driver.get(System.getProperty("site.url", "https://pcask.ru/"));
        return this;
    }

    public String firstTitle() {
        return visible(TITLE).getText().strip();
    }

    public ArticlePage openFirstArticle() {
        follow(visible(TITLE));
        return new ArticlePage(driver);
    }

    public FeedPage openSection(String section) {
        By label = By.xpath("//a[translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + section + "']");
        WebElement link = visible(label);
        String previous = driver.getCurrentUrl();
        // Активируем ссылку с клавиатуры, чтобы клик не перехватила карточка статьи.
        link.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(previous)));

        // Если метка ведёт на публикацию, переходим в рубрику из самой статьи.
        if (!driver.findElements(By.cssSelector("body.single, body.single-post, article h1")).isEmpty()) {
            return new ArticlePage(driver).openSection(section);
        }
        return this;
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public FeedPage openSecondPage() {
        follow(visible(SECOND_PAGE));
        return this;
    }

    public String currentPage() {
        return visible(CURRENT_PAGE).getText();
    }
}
