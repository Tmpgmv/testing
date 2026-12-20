# UI-тесты pcask.ru и Wikipedia для Android

Два модуля Maven проверяют, как читатель находит и открывает публикации. На [pcask.ru](https://pcask.ru/) тесты проходят по ленте и рубрикам, отправляют поисковые запросы и проверяют навигацию браузера. В Wikipedia они проверяют поиск биографий, заголовок статьи и прокрутку текста.

| Модуль | Инструменты | Сценарии | Запуски TestNG |
| --- | --- | ---: | ---: |
| [web](web/src/test/java/ru/mephi/web) | Selenium WebDriver 4.27.0, Chrome | 8 | 9 |
| [mobile](mobile/src/test/java/ru/mephi/mobile) | Appium Java Client 9.3.0, UiAutomator2 | 7 | 8 |
| **Всего** | | **15** | **17** |

В [каталоге сценариев](readme.txt) для каждого теста указаны исходные условия, действия и ожидаемый результат. Методы `browseSection` и `findBiography` выполняются дважды с разными данными через `@DataProvider`.

## Быстрый запуск

Команды выполняются из корня проекта. Для каждого модуля достаточно подготовить его окружение.

| Задача | Команда |
| --- | --- |
| Проверить компиляцию без запуска браузера и эмулятора | `mvn test-compile` |
| Запустить веб-тесты в окне Chrome | `mvn -pl web test` |
| Запустить веб-тесты без окна | `mvn -pl web test -Dheadless=true` |
| Запустить мобильные тесты при работающем Appium | `mvn -pl mobile test` |
| Запустить оба модуля и продолжить при сбое в первом | `mvn -fae test -Dheadless=true` |

### Общие зависимости

Установите JDK 17 и Maven 3.9. Для первой сборки нужен доступ к Maven Central. Тесты работают с действующими сервисами, поэтому компьютеру и эмулятору нужен доступ в интернет.

```bash
javac -version
mvn -v
```

Если Maven сообщает `release version 17 not supported`, укажите в `JAVA_HOME` каталог JDK 17 и добавьте `$JAVA_HOME/bin` в начало `PATH`. Повторно проверьте версию Java в выводе `mvn -v`.

### Веб-тесты

Установите Google Chrome. При первом запуске Selenium Manager подберёт ChromeDriver. Для проверки обеих рубрик отдельно выполните команду

```bash
mvn -pl web test -Dheadless=true '-Dtest=PcaskTest#browseSection'
```

По умолчанию тесты открывают `https://pcask.ru/`. Параметр `-Dsite.url=https://pcask.ru/` задаёт начальную страницу. Проверки зависят от рубрик Software и news и статьи о записи видеоуроков на ПК.

### Мобильные тесты

> Используйте отдельное тестовое устройство. При создании сеанса Appium может сбросить данные Wikipedia. Выберите английский язык интерфейса и английскую Википедию для поиска.

#### 1. Подготовьте Android SDK

В Android Studio установите Platform-Tools, Build-Tools, Android Emulator и образ Android с Google APIs. Создайте виртуальное устройство в Device Manager. Ниже приведён пример для Linux и Bash. В терминалах Maven и Appium задайте путь к своему SDK.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
emulator -list-avds
```

Запустите эмулятор в Device Manager или подставьте имя из списка в команду ниже. Дождитесь загрузки Android и убедитесь, что `adb devices` показывает статус `device`.

```bash
emulator -avd Medium_Phone_API_37.0 &
adb devices
```

#### 2. Установите Wikipedia

[Скрипт установки](mobile/install-wikipedia.sh) загружает [APK Wikipedia 2.7.50492 с сервера Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50492-r-2024-06-11.apk) через curl и устанавливает его через ADB. Используйте эмулятор без более новой версии приложения.

```bash
./mobile/install-wikipedia.sh
adb shell pm path org.wikipedia
```

Если подключено несколько устройств, укажите один и тот же серийный номер при установке и запуске тестов. Например, для установки выполните `./mobile/install-wikipedia.sh emulator-5554`.

#### 3. Запустите Appium

Установите Node.js 22.23 с npm. Первые две команды нужны при начальной установке. После проверки драйвера оставьте сервер запущенным в отдельном терминале.

```bash
npm install -g appium@4.1.0
appium driver install uiautomator2@10.8.6
appium driver doctor uiautomator2
appium --address 127.0.0.1 --port 4723
```

#### 4. Выполните тесты

В другом терминале выполните `mvn -pl mobile test`. По умолчанию клиент подключается к `http://127.0.0.1:4723`. Для выбора устройства и запуска одной проверки используйте

```bash
mvn -pl mobile test -Dudid=emulator-5554 -Dappium.url=http://127.0.0.1:4723 \
  '-Dtest=WikipediaTest#openBiography'
```

## Результаты и диагностика

По сохранённым отчётам Maven Surefire за **14 декабря 2026 года** в двух отдельных прогонах прошли все **17 проверок**.

| Окружение | Успешно | Падения | Ошибки | Пропуски | Время по XML |
| --- | ---: | ---: | ---: | ---: | ---: |
| Chrome 159, Java 25.0.4.1 | 9 из 9 | 0 | 0 | 0 | 45,384 с |
| Android 17, API 37, emulator-5554, Java 17.0.20.1 | 8 из 8 | 0 | 0 | 0 | 148,652 с |

После запуска откройте отчёт нужного модуля. Время и результаты относятся к последнему запуску этого модуля, включая запуск с фильтром `-Dtest`.

| Модуль | Отчёт Surefire | Что тест сохраняет при сбое |
| --- | --- | --- |
| web | `web/target/surefire-reports/TEST-ru.mephi.web.tests.PcaskTest.xml` | HTML страницы в `web/target/failures/` |
| mobile | `mobile/target/surefire-reports/TEST-ru.mephi.mobile.tests.WikipediaTest.xml` | XML и снимок экрана в `mobile/target/failures/` |

Если не создаётся мобильный сеанс, проверьте `adb devices`, наличие пакета `org.wikipedia` и доступность сервера командой `curl http://127.0.0.1:4723/status`. При ошибке поиска элемента сопоставьте сохранённый экран с локатором в пакете `pages`.

## Устройство проекта

[Родительский POM](pom.xml) задаёт Java 17, TestNG 7.10.2 и Maven Surefire 3.5.4. Оба модуля используют Page Object. В пакете `pages` находятся локаторы, действия и явные ожидания. В пакете `tests` собраны сценарии, проверки и управление сеансами. Каждый запуск получает отдельный сеанс браузера или приложения.
