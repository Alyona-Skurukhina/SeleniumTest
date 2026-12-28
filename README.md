# Лабораторная работа № 4. Тестирование динамических сайтов

## Цель работы

Изучить инструменты автоматического тестирования веб-интерфейсов и разработать тесты для динамических сайтов с использованием Selenium и Playwright.

В ходе работы проверялись открытие страниц, поиск, заполнение форм, динамическое обновление данных и работа с избранным.

## Используемые технологии

| Технология | Назначение |
|---|---|
| Java 21 | Язык программирования для заданий 1–3 |
| Maven | Управление зависимостями Java-проекта |
| Selenium | Автоматизация действий в браузере |
| JUnit 5 | Организация и запуск Java-тестов |
| Python 3.13 | Язык программирования для задания 4 |
| Playwright и pytest | Автоматизация браузера и запуск Python-тестов |

## Запуск тестов

### Selenium

Открыть Maven-проект в IntelliJ IDEA, загрузить зависимости из `pom.xml` и запустить нужный тестовый класс.


### Playwright

Создать виртуальное окружение и установить зависимости:

```powershell
py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r playwright\requirements.txt
.\.venv\Scripts\python.exe -m playwright install chromium
```

Запустить тесты:

```powershell
.\.venv\Scripts\python.exe -m pytest playwright/TestsCDS.py -v -s --headed --screenshot only-on-failure
```

## Задание 1. ВятГУ

**Сайт:** [old.vyatsu.ru](https://old.vyatsu.ru)  
**Код:** [TestsVyatsu.java](src/test/java/tests/TestsVyatsu.java)

| Сценарий | Проверка | Скриншоты |
|---|---|---|
| 1. Образовательные стандарты | Открытие меню «Сведения об образовательной организации», переход в раздел стандартов | [Меню](screenshots/vyatsu/education_menu.png) · [Страница стандартов](screenshots/vyatsu/education_standards.png) |
| 2. Поиск по сайту | Поиск слова «отпуск», проверка непустого списка результатов | [Ввод запроса](screenshots/vyatsu/search_input.png) · [Результаты](screenshots/vyatsu/search_results.png) |
| 3. Подписка на новости | Проверка сообщений при вводе корректного и некорректного адреса электронной почты | [Корректный адрес](screenshots/vyatsu/valid_email_input.png) · [Некорректный адрес](screenshots/vyatsu/invalid_email_input.png) |

Для подписки используется проверка текста JavaScript-уведомления. Предусмотрены успешное добавление адреса, сообщение о повторной подписке и ошибка ввода, но Selenium не захватывает нативный диалог браузера обычным скриншотом страницы.

<details>
<summary>Примеры отображения страниц</summary>

**Образовательные стандарты**

![Образовательные стандарты](screenshots/vyatsu/education_standards.png)

**Результаты поиска**

![Результаты поиска](screenshots/vyatsu/search_results.png)

</details>

## Задание 2. Отзовик

**Сайт:** [otzovik.com](https://otzovik.com)  
**Код:** [TestsOtzovik.java](src/test/java/tests/TestsOtzovik.java)

| Сценарий | Проверка | Результат |
|---|---|---|
| 1. Поиск приложения | Ввод слова «яндекс», выбор Yandex Metro для Android, проверка заголовка и количества отзывов | Пройден |
| 2. Неполный отзыв | Выбор ботанического сада ВятГУ в Кирове, заполнение части полей и вызов предпросмотра | Пройден |
| 3*. Полный отзыв | Заполнение обязательных полей, проверка предпросмотра и введённого текста | Пройден |

<details>
<summary>Скриншоты выполнения</summary>

**Поиск и открытие страницы отзывов**

[Выпадающий список результатов поиска](screenshots/otzovik/search_results.png)

![Страница отзывов о Yandex Metro](screenshots/otzovik/metro_reviews.png)

**Проверка обязательных полей**

[Выбор ботанического сада](screenshots/otzovik/garden_search.png) · [Частично заполненная форма](screenshots/otzovik/incomplete_review.png)

![Уведомление об ошибках заполнения](screenshots/otzovik/review_validation.png)

**Успешный предпросмотр**

[Заполненная форма](screenshots/otzovik/completed_form.png)

![Предпросмотр отзыва](screenshots/otzovik/review_preview.png)

</details>

## Задание 3. ЦДС - Selenium

**Сайт:** [m.cdsvyatka.com](https://m.cdsvyatka.com/)  
**Код:** [TestsCDS.java](src/test/java/tests/TestsCDS.java)

| Сценарий | Проверка | Результат |
|---|---|---|
| 1. Карта транспорта | Выбор маршрута, открытие карты, получение модели автобуса, госномера и скорости | Пройден |
| 2. Прогноз прибытия | Выбор маршрута и остановки, получение времени ожидания и госномера автобуса | Пройден |
| 3*. Избранное | Выбор даты, получение расписания и добавление трёх остановок разных маршрутов в избранное | Пройден |


<details>
<summary>Скриншоты выполнения</summary>

**Карта и характеристики автобуса**

[Выбор маршрута](screenshots/cds/map_parameters.png) · [Карта](screenshots/cds/route_map.png)

![Карточка автобуса](screenshots/cds/bus_information.png)

**Прогноз прибытия**

[Выбор остановки](screenshots/cds/prognoz_parameters.png)

![Результат прогноза](screenshots/cds/prognoz_result.png)

**Расписание и избранное**

| Маршрут | Расписание | Добавление в избранное |
|---|---|---|
| № 9 | [Расписание](screenshots/cds/schedule_1009.png) | [Добавление](screenshots/cds/favorite_1009.png) |
| № 23 | [Расписание](screenshots/cds/schedule_1023.png) | [Добавление](screenshots/cds/favorite_1023.png) |
| № 46 | [Расписание](screenshots/cds/schedule_1046.png) | [Добавление](screenshots/cds/favorite_1046.png) |

![Список избранных расписаний](screenshots/cds/favorites_result.png)

</details>

## Задание 4*. ЦДС - Playwright

**Код:** [TestsCDS.py](playwright/TestsCDS.py)

Первые два сценария ЦДС реализованы повторно на Python.

| Сценарий | Проверка | Результат |
|---|---|---|
| 1. Карта транспорта | Открытие карты и получение характеристик автобуса | Пройден |
| 2. Прогноз прибытия | Получение времени ожидания и госномера транспорта | Пройден |
| 3*. Избранное | Добавление расписаний в избранное | - |

<details>
<summary>Скриншоты выполнения</summary>

**Карта транспорта**

[Выбор маршрута](screenshots/playwright/map_parameters.png) · [Карта](screenshots/playwright/route_map.png)

![Карточка автобуса в Playwright](screenshots/playwright/bus_information.png)

**Прогноз прибытия**

[Выбор остановки](screenshots/playwright/prognoz_parameters.png)

![Прогноз прибытия в Playwright](screenshots/playwright/prognoz_result.png)

</details>

## Ошибки, возникшие при тестировании

В процессе разработки были обнаружены следующие проблемы.

| Ошибка | Причина и решение | Скриншот |
|---|---|---|
| Selenium не находил сообщение о незаполненных полях | Изменён XPath для поиска текста внутри вложенных элементов | [Скриншот](screenshots/otzovik/incompleteReviewTest_error.png) |
| Предпросмотр полного отзыва завершался ошибкой | Уточнён CSS-селектор текстового редактора и добавлена проверка введённого текста | [Скриншот](screenshots/otzovik/completeReviewTest_error.png) |
| Selenium не находил кнопку прогноза | Исправлен идентификатор HTML-элемента | [Скриншот](screenshots/cds/prognozTest_error.png) |
| При нажатии на автобус в Playwright открывалась карточка остановки | Отключено отображение остановок, перекрывающих маркер автобуса | - |

В Java-тестах метод `screenshot()` сохраняет изображения на основных этапах сценариев. Обработчик ошибок JUnit автоматически создаёт скриншот при падении теста. Для Playwright снимки шагов создаются методом `page.screenshot()`, а при запуске используется параметр `--screenshot only-on-failure`

## Вывод

В ходе лабораторной работы были изучены Selenium и Playwright. Реализованы автоматические проверки поиска, валидации форм, динамических данных на карте и сохранения расписаний в избранном. Получен опыт работы с ожиданиями элементов, CSS-селекторами, XPath и сохранением скриншотов.

