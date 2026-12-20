# Как выделены локаторы в веб-тестах pcask.ru

**Критерий оценки — «Локаторы выделены корректно».**

Локатор описывает, по каким признакам Selenium находит элемент на странице. В модуле `web` локаторы собраны в классах страниц. Например, тест поиска задаёт запрос и проверяет заголовок найденной статьи. За выбор поля ввода, кнопки и ссылок на результаты отвечает `SearchPage`.

## Где определены локаторы

| Класс | Именованные поля типа `By` | Назначение |
| --- | --- | --- |
| [FeedPage](web/src/test/java/ru/mephi/web/pages/FeedPage.java#L10-L13) | `TITLE`, `SECOND_PAGE`, `CURRENT_PAGE`, `HEADING` | Ссылка на публикацию, переход на вторую страницу, текущий номер страницы и заголовок рубрики |
| [ArticlePage](web/src/test/java/ru/mephi/web/pages/ArticlePage.java#L8-L12) | `HEADING`, `PARAGRAPH`, `HOME` | Заголовок статьи, абзацы основного текста и ссылка на главную |
| [SearchPage](web/src/test/java/ru/mephi/web/pages/SearchPage.java#L11-L19) | `FIELD`, `TOGGLE`, `TITLES`, `EMPTY` | Поле и кнопка поиска, заголовки результатов и сообщение об отсутствии совпадений |

Все 11 полей объявлены как `private static final By`. Они доступны только внутри своего класса. В [PcaskTest.java](web/src/test/java/ru/mephi/web/tests/PcaskTest.java) нет CSS-селекторов, XPath-выражений или вызовов `findElement()` и `findElements()`.

## 1. Один локатор для чтения заголовка и открытия статьи

В сценарии WEB-01 тест запоминает заголовок первой карточки, открывает публикацию и сравнивает оба заголовка. Для первых двух действий [FeedPage](web/src/test/java/ru/mephi/web/pages/FeedPage.java#L24-L31) использует общее поле `TITLE`.

```java
private static final By TITLE = By.cssSelector("article h2 a, .post-card__title a, main h2 a");
```

```java
public String firstTitle() {
    return visible(TITLE).getText().strip();
}

public ArticlePage openFirstArticle() {
    follow(visible(TITLE));
    return new ArticlePage(driver);
}
```

Метод [SitePage](web/src/test/java/ru/mephi/web/pages/SitePage.java#L19-L22).`visible()` возвращает первый видимый элемент, подходящий под селектор. Оба действия используют одно правило выбора карточки. Если изменится разметка заголовка, это правило можно обновить в одном месте.

## 2. Как тест отличает результаты поиска от рекомендаций

На странице с пустой выдачей сайт показывает блок «Вам также может понравиться». В нём тоже есть ссылки на статьи. Если учитывать все заголовки внутри `main`, тест WEB-06 ошибочно примет рекомендации за найденные публикации.

В [SearchPage](web/src/test/java/ru/mephi/web/pages/SearchPage.java#L15-L19) для списка публикаций и сообщения о пустой выдаче определены два отдельных локатора.

```java
private static final By TITLES = By.xpath(
        "//main//*[self::h2 or contains(@class,'post-card__title') or contains(@class,'entry-title')]"
                + "//a[not(ancestor::*[@id='related-posts'])]");
private static final By EMPTY = By.cssSelector("main .no-results h1.page-title");
```

- `TITLES` выбирает ссылки в заголовках внутри `main`. Условие `not(ancestor::*[@id='related-posts'])` исключает ссылки на любой глубине внутри блока рекомендаций.
- `EMPTY` ищет заголовок `h1.page-title` внутри блока `.no-results`. Сам текст сообщения проверяет [тест WEB-06](web/src/test/java/ru/mephi/web/tests/PcaskTest.java#L119-L128).

При проверке на сохранённой HTML-странице локатор `TITLES` исключил все восемь рекомендаций. После добавления в копию страницы одной ссылки на статью вне блока рекомендаций тот же локатор нашёл ровно один результат.

## 3. Как выбирается рубрика

Сценарий WEB-02 запускается для `software` и `news`. Название приходит из тестовых данных, поэтому [FeedPage](web/src/test/java/ru/mephi/web/pages/FeedPage.java#L33-L36) формирует локатор внутри метода `openSection()`.

```java
By label = By.xpath("//a[translate(normalize-space(.),"
        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + section + "']");
WebElement link = visible(label);
```

Функция `normalize-space()` убирает лишние пробелы, а `translate()` приводит латинские буквы к нижнему регистру. Поэтому значение `software` совпадает с надписью «Software». Если ссылка ведёт на статью, [FeedPage](web/src/test/java/ru/mephi/web/pages/FeedPage.java#L42-L44) определяет тип страницы по отдельному CSS-селектору. Затем [ArticlePage](web/src/test/java/ru/mephi/web/pages/ArticlePage.java#L22-L29) ищет ссылку на рубрику с учётом структуры статьи.

## Вывод и ограничения

Критерий выполнен. Локаторы отделены от сценариев, именованные поля сгруппированы по страницам, а динамические выражения формируются там, где известны параметры поиска. Для пустой выдачи проверено, что локатор исключает похожие элементы из соседнего блока.

При изменении сайта стоит в первую очередь проверить `SECOND_PAGE` и `HEADING`. Поиск ссылки по тексту «2» охватывает всю страницу, а `By.tagName("h1")` допускает несколько совпадений. Если появятся другие видимые ссылки с тем же текстом или дополнительные заголовки, область поиска потребуется ограничить блоком пагинации или основным содержимым страницы.
