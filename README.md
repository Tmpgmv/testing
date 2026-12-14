# UI-тесты pcask.ru и Wikipedia

Проект собирается из корневого каталога через Maven. Оба модуля используют TestNG, Page Object и явные ожидания. Каждый метод запускает отдельный сеанс. В пакетах `pages` находятся локаторы и действия, в `tests` — сценарии и проверки.

| Модуль | Сценарий | Ожидаемый результат |
| --- | --- | --- |
| web | Открыть первую статью | Заголовок совпадает с текстом карточки |
| web | Перейти в Software и news | Открывается выбранная рубрика с публикациями |
| web | Перейти на страницу 2 | Номер страницы и первая публикация меняются |
| web | Вернуться из статьи на главную | Восстанавливаются адрес и первая карточка |
| web | Найти «видеоуроки» через форму | В выдаче есть инструкция по записи видеоуроков |
| web | Отправить запрос без совпадений | Видно сообщение об отсутствии результатов, список пуст |
| web | Прочитать первый абзац статьи | Текст содержит буквы и отличается от заголовка |
| web | Нажать «Назад» после перехода из ленты на странице 2 | Восстанавливаются адрес, номер страницы и первая публикация |
| mobile | Ввести Albert Eins или Marie Cur | В выдаче есть полное имя учёного |
| mobile | Очистить поиск | Выдача исчезает, поле остаётся доступным |
| mobile | Открыть биографию Альберта Эйнштейна | Заголовок статьи совпадает с выбранным именем |

Восемь веб-сценариев и три мобильных сценария описаны в [readme.txt](readme.txt). С учётом наборов данных TestNG ожидается девять запусков в web и четыре в mobile.

## Подготовка

Установите JDK 17 и Maven 3.9. Проверьте выбранную Java командой `mvn -v`. Нужен доступ к Maven Central, сайту и серверам Wikimedia.

## Сайт

Установите Google Chrome. Selenium Manager подберёт ChromeDriver при первом запуске. Для запуска без окна используйте вторую команду.

```bash
mvn -pl web test
mvn -pl web test -Dheadless=true -Dsite.url=https://pcask.ru/
```

## Wikipedia для Android

Используйте отдельный тестовый эмулятор с английским языком системы и доступом в интернет. При запуске Appium может сбросить данные Wikipedia. Установка рассчитана на чистый эмулятор без более новой версии приложения.

1. Через Android Studio установите Android SDK Platform-Tools и Emulator. В Device Manager создайте виртуальное устройство с Google APIs, например Android 14 (API 34). Для Linux настройте окружение в терминалах, где будут работать Appium и Maven.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
# Укажите каталог установленного JDK 17 в каждом терминале.
export JAVA_HOME="$HOME/tools/jdk-17.0.20.1+1"
export PATH="$JAVA_HOME/bin:$PATH"
javac -version
mvn -v
emulator -list-avds
```

При ошибке `release version 17 not supported` проверьте, что обе команды показывают версию 17. Команда `mvn -pl mobile test-compile` проверяет компиляцию без запуска Appium.

2. Запустите устройство через Device Manager либо командой ниже, подставив имя из списка. Дождитесь появления рабочего стола и проверьте статус `device`.

```bash
emulator -avd Medium_Phone_API_37.0 &
adb devices
```

3. Установите [официальный APK Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50492-r-2024-06-11.apk). Для воспроизводимости локаторов зафиксирована версия 2.7.50492. Скрипту нужны Bash и curl. При нескольких устройствах передайте серийный номер первым аргументом, например `./mobile/install-wikipedia.sh emulator-5554`.

```bash
./mobile/install-wikipedia.sh
adb shell pm path org.wikipedia
```

4. Установите Node.js 22.23 с npm. Если Appium и UiAutomator2 уже установлены, достаточно проверить драйвер и запустить сервер. Оставьте терминал открытым.

```bash
npm install -g appium@4.1.0
appium driver install uiautomator2@10.8.6
appium driver doctor uiautomator2
appium --address 127.0.0.1 --port 4723
```

5. В другом терминале запустите мобильные тесты. Вторая команда показывает выбор конкретного устройства и адреса сервера.

```bash
mvn -pl mobile test
mvn -pl mobile test -Dudid=emulator-5554 -Dappium.url=http://127.0.0.1:4723
```

## Общий запуск и отчёты

При работающем Appium, установленном приложении и доступном Chrome выполните `mvn -fae test -Dheadless=true`. Ключ `-fae` позволит запустить второй модуль при падении теста в первом.

Примеры путей к отчётам Surefire после запуска — `web/target/surefire-reports/TEST-ru.mephi.web.tests.PcaskTest.xml` и `mobile/target/surefire-reports/TEST-ru.mephi.mobile.tests.WikipediaTest.xml`. В XML проверьте числа ошибок, падений и пропусков в атрибутах `errors`, `failures` и `skipped`.

## Статус проверки

В Chrome 159 прошли 8 из 9 проверок. После исправления поиска без совпадений
повторный прогон пока не подтверждён. На Android 17 (API 37, emulator-5554)
прошли 3 из 4 проверок. Изменённый поиск заголовка в openBiography требует
повторного запуска. При падении теста HTML сохраняется в web/target/failures/,
а XML экрана Android и снимок экрана — в mobile/target/failures/.
