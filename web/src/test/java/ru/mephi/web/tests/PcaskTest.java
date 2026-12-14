package ru.mephi.web.tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.mephi.web.pages.ArticlePage;
import ru.mephi.web.pages.FeedPage;

import static org.testng.Assert.*;

public class PcaskTest {
    private WebDriver driver;
    private FeedPage home;

    @BeforeMethod
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions().addArguments("--window-size=1440,1000");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        home = new FeedPage(driver).open();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                Path dir = Files.createDirectories(Path.of("target", "failures"));
                Path file = Files.createTempFile(dir, result.getName() + "-", ".html");
                Files.writeString(file, driver.getPageSource());
                System.err.println(driver.getCurrentUrl() + " — " + file.toAbsolutePath());
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Не удалось сохранить HTML страницы — " + e.getMessage());
        } finally {
            driver.quit();
            driver = null;
        }
    }

    @Test(description = "Заголовок открытой статьи совпадает с заголовком карточки в ленте")
    public void openArticle() {
        // Given — запоминаем заголовок первой публикации
        String title = home.firstTitle();
        // When — открываем публикацию
        ArticlePage article = home.openFirstArticle();
        // Then — сверяем заголовки
        assertFalse(title.isBlank());
        assertEquals(article.heading(), title);
    }

    @DataProvider
    public Object[][] sections() {
        return new Object[][] {{"software"}, {"news"}};
    }

    @Test(dataProvider = "sections", description = "В выбранной рубрике есть публикации")
    public void browseSection(String section) {
        // Given — на главной есть лента публикаций
        assertFalse(home.firstTitle().isBlank());
        // When — переходим в рубрику
        FeedPage category = home.openSection(section);
        // Then — проверяем название рубрики и наличие статьи
        String heading = category.heading();
        assertTrue(heading.toLowerCase(java.util.Locale.ROOT).contains(section),
                "Ожидалась рубрика " + section + ", заголовок страницы — " + heading);
        assertFalse(category.firstTitle().isBlank());
    }

    @Test(description = "На второй странице ленты отображаются другие публикации")
    public void browseOlderPosts() {
        // Given — известна первая публикация
        String first = home.firstTitle();
        // When — переходим на вторую страницу
        FeedPage older = home.openSecondPage();
        // Then — проверяем номер страницы и смену публикации
        assertEquals(older.currentPage(), "2");
        assertNotEquals(older.firstTitle(), first);
    }

    @Test(description = "Из статьи можно вернуться к началу главной ленты")
    public void returnFromArticle() {
        // Given — открыта статья с главной страницы
        String url = driver.getCurrentUrl();
        String title = home.firstTitle();
        ArticlePage article = home.openFirstArticle();
        // When — нажимаем ссылку на главную
        FeedPage feed = article.returnHome();
        // Then — восстановлена исходная лента
        assertEquals(feed.firstTitle(), title);
        assertEquals(driver.getCurrentUrl(), url);
    }
}
