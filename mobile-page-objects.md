# Базовый Page Object в мобильных тестах Wikipedia

В модуле `mobile` каждому из трёх экранов соответствует отдельный класс. Он хранит локаторы и описывает действия пользователя. В тесте остаются последовательность действий и проверка результата.

Все три класса наследуют [BasePage](mobile/src/test/java/ru/mephi/mobile/pages/BasePage.java). Он хранит драйвер текущего сеанса и предоставляет общие методы ожидания и нажатия. По умолчанию ожидание занимает до 25 секунд. Для статьи предел составляет 30 секунд, для проверки доступности поиска на главном экране — 15 секунд.

## Пример открытия биографии

Фрагмент [WikipediaTest.java, строки 90–99](mobile/src/test/java/ru/mephi/mobile/tests/WikipediaTest.java#L90-L99) без комментариев и аннотации

```java
String name = "Albert Einstein";
SearchPage search = home.openSearch().search(name);
ArticlePage article = search.openArticle(name);
assertEquals(article.heading(), name);
```

1. [WikipediaPage](mobile/src/test/java/ru/mephi/mobile/pages/WikipediaPage.java#L20-L28) открывает поиск с главного экрана и возвращает объект `SearchPage`.
2. [SearchPage](mobile/src/test/java/ru/mephi/mobile/pages/SearchPage.java#L20-L37) вводит запрос, выбирает статью по точному совпадению заголовка и возвращает объект `ArticlePage`.
3. [ArticlePage](mobile/src/test/java/ru/mephi/mobile/pages/ArticlePage.java#L26-L33) получает заголовок открытой статьи. Тест сравнивает его с ожидаемым именем через `assertEquals`.

Если изменится разметка заголовка, достаточно обновить локатор в `ArticlePage`. Сценарий открытия биографии останется прежним.
