# Как в веб-тестах pcask.ru отделены действия с элементами от проверок

**Критерий оценки** — «Логика взаимодействия с элементами вынесена из тестов».

В модуле `web` все восемь сценариев описаны в классе `PcaskTest`. Тест задаёт исходные данные, вызывает методы страниц и проверяет результат с помощью TestNG. Поиск элементов, нажатия, ввод текста и ожидания выполняют классы пакета `pages`. Такое разделение соответствует шаблону Page Object.

## 1. Поиск статьи по ключевому слову

В сценарии WEB-05 пользователь ищет инструкцию по записи видеоуроков на ПК. По коду теста видно, какие данные вводит пользователь и по какому признаку тест определяет, что нужная статья найдена.

[PcaskTest.java, строки 108–117](web/src/test/java/ru/mephi/web/tests/PcaskTest.java#L108-L117)

```java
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
```

Вызов `submit(query)` объединяет несколько действий пользователя. Их последовательность определена в классе `SearchPage`.

[SearchPage.java, строки 25–35](web/src/test/java/ru/mephi/web/pages/SearchPage.java#L25-L35)

```java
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
```

Если поле поиска скрыто, метод нажимает кнопку открытия формы. Затем он дожидается появления поля, очищает его, вводит запрос, нажимает Enter и ждёт изменения адреса страницы.

После перехода метод [matchingTitle](web/src/test/java/ru/mephi/web/pages/SearchPage.java#L37-L44) перебирает видимые заголовки и возвращает текст первого заголовка, содержащего фразу «как записывать видеоуроки». Тест получает строку и отдельно проверяет наличие слов «на ПК». Таким образом, способ чтения текста определён в классе страницы, а ожидаемое содержание заголовка задаёт тест.

## 2. Открытие статьи из ленты

В сценарии WEB-01 тест запоминает заголовок карточки и сравнивает его с заголовком открытой статьи. Ожидаемое значение берётся из ленты, поэтому смена первой публикации сама по себе не требует правки теста.

[PcaskTest.java, строки 55–64](web/src/test/java/ru/mephi/web/tests/PcaskTest.java#L55-L64)

```java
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
```

Методы страницы ленты используют один локатор `TITLE` для чтения заголовка и перехода по ссылке.

[FeedPage.java, строки 24–31](web/src/test/java/ru/mephi/web/pages/FeedPage.java#L24-L31)

```java
public String firstTitle() {
    return visible(TITLE).getText().strip();
}

public ArticlePage openFirstArticle() {
    follow(visible(TITLE));
    return new ArticlePage(driver);
}
```

Метод `openFirstArticle()` возвращает объект `ArticlePage`. Через его метод [heading()](web/src/test/java/ru/mephi/web/pages/ArticlePage.java#L18-L20) тест получает текст заголовка открытой статьи. Само сравнение выполняет `assertEquals` в классе `PcaskTest`.

## 3. Общие действия и ожидания

Классы `FeedPage`, `ArticlePage` и `SearchPage` наследуют общие методы от `SitePage`.

[SitePage.java, строки 19–28](web/src/test/java/ru/mephi/web/pages/SitePage.java#L19-L28)

```java
WebElement visible(By locator) {
    return wait.until(d -> d.findElements(locator).stream()
            .filter(WebElement::isDisplayed).findFirst().orElse(null));
}

void follow(WebElement link) {
    String previous = driver.getCurrentUrl();
    link.click();
    wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(previous)));
}
```

Метод `visible()` ждёт появления видимого элемента, а `follow()` нажимает ссылку и ждёт изменения URL. Предел ожидания [составляет 15 секунд](web/src/test/java/ru/mephi/web/pages/SitePage.java#L16). После перехода класс страницы отдельно проверяет видимость нужного элемента, например заголовка статьи.

## 4. Результат проверки

В [PcaskTest.java](web/src/test/java/ru/mephi/web/tests/PcaskTest.java) нет локаторов `By`, переменных типа `WebElement` и прямых вызовов `findElement()`, `findElements()`, `click()`, `sendKeys()` или `getText()`. Тестовый класс управляет сеансом браузера, получает текущий URL для сравнения и сохраняет HTML страницы при сбое.

**Вывод.** Во всех восьми веб-сценариях логика взаимодействия с элементами вынесена в классы страниц. Например, если изменится разметка поля поиска, достаточно обновить локатор `FIELD` в `SearchPage`. Оба сценария поиска продолжат использовать общий метод `submit()`.
