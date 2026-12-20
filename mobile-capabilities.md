# Настроены capabilities Appium

Перед каждым тестом [startWikipedia()](mobile/src/test/java/ru/mephi/mobile/tests/WikipediaTest.java#L27-L40) передаёт в `AndroidDriver` настройки `UiAutomator2Options` для запуска Wikipedia на Android.

Заданы пакет `org.wikipedia`, стартовая активность `org.wikipedia.main.MainActivity` и автоматическая выдача разрешений. Устройство можно выбрать через `-Dudid=emulator-5554`.
