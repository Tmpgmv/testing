package ru.mephi.web.tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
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
import ru.mephi.web.pages.SearchPage;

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
        assertTrue(heading.toLowerCase(Locale.ROOT).contains(section),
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

    @Test(description = "Поиск по ключевому слову находит публикацию о записи видеоуроков")
    public void searchByKeyword() {
        // Given — известна тема опубликованной статьи
        String query = "видеоуроки";
        // When — отправляем запрос через форму поиска
        SearchPage results = new SearchPage(driver).submit(query);
        // Then — проверяем, что найдена инструкция по записи видеоуроков
        String title = results.matchingTitle("как записывать видеоуроки");
        assertTrue(title.toLowerCase(Locale.ROOT).contains("на пк"), title);
    }

    @Test(description = "Поиск без совпадений показывает сообщение и не выводит статьи")
    public void searchWithoutMatches() {
        // Given — запрос не соответствует названию или тексту публикации
        String query = "pcaskzxq718340nomatches";
        // When — отправляем запрос
        SearchPage results = new SearchPage(driver).submit(query);
        // Then — проверяем сообщение и отсутствие карточек статей
        assertEquals(results.emptyMessage(), "Ничего не найдено");
        assertFalse(results.hasResults(), "В пустой выдаче появились публикации");
    }

    @Test(description = "После открытия публикации читателю доступен текст статьи")
    public void readArticleContent() {
        // Given — в ленте есть публикация
        String title = home.firstTitle();
        // When — открываем статью и читаем первый текстовый абзац
        String paragraph = home.openFirstArticle().firstParagraph();
        // Then — абзац содержит текст и не дублирует заголовок
        assertTrue(paragraph.codePoints().anyMatch(Character::isLetter), paragraph);
        assertNotEquals(paragraph.strip(), title);
    }

    @Test(description = "Кнопка браузера «Назад» возвращает читателя на вторую страницу ленты")
    public void restorePageAfterBack() {
        // Given — открываем статью со второй страницы ленты
        FeedPage second = home.openSecondPage();
        String title = second.firstTitle();
        String url = driver.getCurrentUrl();
        ArticlePage article = second.openFirstArticle();
        assertEquals(article.heading(), title);
        // When — возвращаемся через историю браузера
        FeedPage restored = article.backToFeed();
        // Then — сохранены адрес, номер страницы и первая публикация
        assertEquals(restored.currentPage(), "2");
        assertEquals(driver.getCurrentUrl(), url);
        assertEquals(restored.firstTitle(), title);
    }
}
