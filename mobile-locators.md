# Правильная работа с локаторами в мобильных тестах Wikipedia

В модуле `mobile` локаторы объявлены как `private static final By` в классах экранов. Тесты в [WikipediaTest](mobile/src/test/java/ru/mephi/mobile/tests/WikipediaTest.java) вызывают методы этих классов. Если идентификатор элемента изменится, его можно обновить в одном месте.

| Элемент | Как тест находит нужный элемент |
| --- | --- |
| [Строка поиска на главном экране](mobile/src/test/java/ru/mephi/mobile/pages/WikipediaPage.java#L20-L28) | По Android ID `org.wikipedia:id/search_container`. Перед нажатием тест ждёт, пока элемент станет доступен. |
| [Статья в результатах поиска](mobile/src/test/java/ru/mephi/mobile/pages/SearchPage.java#L25-L28) | У заголовков одинаковый ID `page_list_item_title`, поэтому тест дополнительно проверяет точное совпадение текста с названием статьи. |
| [Стрелка возврата](mobile/src/test/java/ru/mephi/mobile/pages/SearchPage.java#L62-L66) | По `AppiumBy.accessibilityId("Navigate up")`. После нажатия тест ждёт исчезновения поля ввода. |
| [Заголовок статьи](mobile/src/test/java/ru/mephi/mobile/pages/ArticlePage.java#L13-L16) | XPath выбирает внутри WebView видимый элемент, текст которого совпадает с названием открытой страницы. |

**Пример из прогона.** В статье об Альберте Эйнштейне первый элемент `TextView` содержал описание профессии и годы жизни. Сравнение с названием WebView позволило отличить заголовок «Albert Einstein» от подзаголовка.

По последнему сохранённому отчёту Surefire все 8 мобильных проверок прошли без ошибок и пропусков.
