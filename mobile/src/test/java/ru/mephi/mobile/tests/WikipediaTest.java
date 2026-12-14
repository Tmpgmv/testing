package ru.mephi.mobile.tests;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;
import java.net.MalformedURLException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.mephi.mobile.pages.ArticlePage;
import ru.mephi.mobile.pages.SearchPage;
import ru.mephi.mobile.pages.WikipediaPage;

import static org.testng.Assert.*;

public class WikipediaTest {
    private AndroidDriver driver;
    private WikipediaPage home;

    @BeforeMethod
    public void startWikipedia() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("Android")
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.*")
                .setNoReset(false)
                .setAutoGrantPermissions(true);
        if (System.getProperty("udid") != null) {
            options.setUdid(System.getProperty("udid"));
        }
        String server = System.getProperty("appium.url", "http://127.0.0.1:4723");
        driver = new AndroidDriver(URI.create(server).toURL(), options);
        home = new WikipediaPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void closeWikipedia(ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                Path dir = Files.createDirectories(Path.of("target", "failures"));
                String name = result.getName() + "-" + result.getEndMillis();
                Files.writeString(dir.resolve(name + ".xml"), driver.getPageSource());
                Files.write(dir.resolve(name + ".png"), driver.getScreenshotAs(OutputType.BYTES));
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Не удалось сохранить состояние экрана — " + e.getMessage());
        } finally {
            driver.quit();
            driver = null;
        }
    }

    @DataProvider
    public Object[][] queries() {
        return new Object[][] {{"Albert Eins", "Albert Einstein"}, {"Marie Cur", "Marie Curie"}};
    }

    @Test(dataProvider = "queries", description = "По части имени можно найти биографию учёного")
    public void findBiography(String prefix, String name) {
        // Given — открыт поиск
        SearchPage search = home.openSearch();
        // When — вводим начало имени
        search.search(prefix);
        // Then — в результатах есть полное имя
        assertEquals(search.resultTitle(name), name);
    }

    @Test(description = "Очистка запроса убирает результаты и оставляет поиск открытым")
    public void clearSearch() {
        // Given — получены результаты по имени учёного
        SearchPage search = home.openSearch().search("Marie Curie");
        search.resultTitle("Marie Curie");
        // When — нажимаем крестик
        search.clearQuery();
        // Then — поле доступно и прежнего запроса в нём нет
        assertFalse(search.query().contains("Marie Curie"));
    }

    @Test(description = "При выборе результата открывается статья с соответствующим заголовком")
    public void openBiography() {
        // Given — выполнен поиск по имени
        String name = "Albert Einstein";
        SearchPage search = home.openSearch().search(name);
        // When — выбираем биографию
        ArticlePage article = search.openArticle(name);
        // Then — сверяем заголовок в тексте статьи
        assertEquals(article.heading(), name);
    }

    @Test(description = "Поиск без совпадений показывает сообщение вместо списка статей")
    public void searchWithoutMatches() {
        // Given — открыт поиск
        SearchPage search = home.openSearch();
        String query = "zzqwiki718340xyznomatch";
        // When — вводим запрос, для которого нет статей
        search.search(query);
        // Then — проверяем сообщение, сохранённый запрос и отсутствие результатов
        String message = search.emptyMessage();
        assertTrue(message.startsWith("No results") || message.startsWith("No matches"), message);
        assertEquals(search.query(), query);
        assertFalse(search.hasResults());
    }

    @Test(description = "Замена запроса обновляет результаты в том же окне поиска")
    public void replaceSearchQuery() {
        // Given — в выдаче есть биография Марии Кюри
        SearchPage search = home.openSearch().search("Marie Curie");
        assertEquals(search.resultTitle("Marie Curie"), "Marie Curie");
        // When — заменяем запрос без выхода из поиска
        search.replaceQuery("Albert Einstein");
        // Then — поле и результаты соответствуют новому запросу
        assertEquals(search.query(), "Albert Einstein");
        assertEquals(search.resultTitle("Albert Einstein"), "Albert Einstein");
        assertFalse(search.hasTitle("Marie Curie"), "В выдаче осталась прежняя статья");
    }

    @Test(description = "Стрелка в панели поиска закрывает поиск и возвращает на главный экран")
    public void returnFromSearch() {
        // Given — открыто поле поиска
        SearchPage search = home.openSearch();
        search.query();
        // When — нажимаем стрелку в панели поиска
        WikipediaPage feed = search.close();
        // Then — на главном экране снова доступна строка поиска
        assertTrue(feed.searchAvailable());
    }

    @Test(description = "После прокрутки биографии виден новый фрагмент текста статьи")
    public void scrollBiography() {
        // Given — открыта статья и виден её текст
        ArticlePage article = home.openSearch().search("Albert Einstein").openArticle("Albert Einstein");
        assertEquals(article.heading(), "Albert Einstein");
        List<String> before = article.readableFragments();
        // When — проводим пальцем вверх по статье
        article.scrollDown();
        // Then — проверяем, что читателю доступна следующая часть статьи
        List<String> after = article.changedFragments(before);
        assertTrue(after.stream().anyMatch(text -> !before.contains(text)),
                "После прокрутки не появилось новых фрагментов");
    }
}
