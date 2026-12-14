package ru.mephi.mobile.tests;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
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
}
