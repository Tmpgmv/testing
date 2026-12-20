# Минимальные дубли в мобильных тестах Wikipedia

В модуле `mobile` общие действия вынесены в методы, а однотипные проверки выполняются с разными входными данными.

- **Управление сеансом.** В [WikipediaTest.java, строки 27–62](mobile/src/test/java/ru/mephi/mobile/tests/WikipediaTest.java#L27-L62) методы с аннотациями `@BeforeMethod` и `@AfterMethod` создают и закрывают сеанс Appium для каждого запуска. Настройки драйвера заданы один раз.
- **Ожидания и нажатия.** Метод [BasePage.click()](mobile/src/test/java/ru/mephi/mobile/pages/BasePage.java#L35-L37) ждёт доступности элемента перед нажатием. Его используют при открытии поиска, очистке запроса и возврате на главный экран.
- **Работа с результатами поиска.** В [SearchPage.java, строки 31–42](mobile/src/test/java/ru/mephi/mobile/pages/SearchPage.java#L25-L37) метод `result(title)` находит статью по точному совпадению заголовка. Его используют и для чтения заголовка, и для открытия статьи.
- **Параметризация.** В [WikipediaTest.java, строки 64–77](mobile/src/test/java/ru/mephi/mobile/tests/WikipediaTest.java#L64-L77) один тест `findBiography()` проверяет поиск биографий Альберта Эйнштейна и Марии Кюри. Чтобы проверить ещё одно имя, достаточно добавить пару «запрос — ожидаемый заголовок» в `queries()`.
