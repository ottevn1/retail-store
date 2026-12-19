# Учёт продаж и склад розничного магазина

Java 17, Spring Boot 4.1.1, Maven, PostgreSQL 16, Swagger UI (springdoc 3.1.0).
Приложение Spring Boot запускается локально в VS Code на JDK 17. Как в примере лабораторных работ, Docker Compose предусмотрен только для PostgreSQL 16. Вместо контейнера можно использовать обычную PostgreSQL 16 на Windows; Docker для приложения не требуется. Структура соответствует примеру лабораторных работ: API, контроллеры, сервисы, модели, DTO, репозитории, конфигурация, JWT, обработка ошибок и построчный импорт CSV.

## Запуск на Windows в VS Code

### 1. Установить JDK 17

1. Скачай **Eclipse Temurin JDK 17 (LTS)**: https://adoptium.net/temurin/releases/?version=17
2. Выбери Windows, x64, JDK, MSI. Установи, отметив добавление в PATH и установку переменной JAVA_HOME.
3. Полностью закрой VS Code и открой снова (чтобы он получил новые переменные).
4. В PowerShell проверь:

```powershell
java -version
javac -version
$env:JAVA_HOME
where.exe java
```

Ожидается Java 17 и javac 17. JAVA_HOME должен указывать на папку JDK (например C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot), а не на bin или java.exe. Если установлен другой JDK, не обязательно удалять его: укажи JDK 17 в JAVA_HOME, а %JAVA_HOME%\bin поставь раньше других Java в PATH через «Изменение системных переменных среды». Перезапусти терминал и VS Code.

### 2. Запустить PostgreSQL 16 (выбрать один из двух способов)

#### Способ А — PostgreSQL через Docker Compose, как в примере лабораторных работ

1. Установи и открой Docker Desktop: https://docs.docker.com/desktop/setup/install/windows-install/
2. Распакуй архив, открой папку retail-store в VS Code и создай терминал (Terminal → New Terminal). Проверь, что в открытой папке находятся pom.xml и docker-compose.yml.
3. Если прежняя версия проекта с контейнерами app и postgres ещё запущена, останови её командой `docker compose down` из папки **прежней версии**, не добавляя флаг -v. Не удаляй том с данными.
4. Если отдельно установленная PostgreSQL уже занимает порт 5432, используй способ Б или временно останови её службу в services.msc. Не запускай обе базы на одном порту.
5. Из папки новой версии выполни:

```powershell
docker compose up -d
docker compose ps
docker compose exec postgres pg_isready -U retail -d retail_store
```

Дождись результата accepting connections. Если база ещё запускается, повтори последнюю команду. В Docker Desktop будет виден только контейнер PostgreSQL (сервис postgres), а не контейнер приложения. База retail_store, пользователь retail и пароль retail создаются автоматически при инициализации нового тома. Таблицы создаёт Hibernate при запуске Java-приложения.

В docker-compose.yml указан один сервис PostgreSQL 16 (как в образце). Именованный том retail_data сохранён из старой версии для хранения данных между остановками; порт 5432 открыт только на локальном компьютере. Если имя Compose-проекта и том совпадают с прежним проектом, существующий том может быть использован повторно. При необходимости сохранить старую базу сначала проверь наличие резервной копии и правильного тома; перенос данных между разными базами автоматически не выполняется.

Далее переходи к шагу 3: Java запускается отдельно из VS Code. Устанавливать локальную PostgreSQL при этом способе не нужно.

#### Способ Б — обычная PostgreSQL 16 без Docker

Если Docker не используют в группе, можно установить PostgreSQL на Windows и работать только в VS Code. Не запускай одновременно контейнер postgres с тем же портом.

1. Скачай установщик для Windows: https://www.postgresql.org/download/windows/
2. Выбери PostgreSQL 16, установи PostgreSQL Server, pgAdmin 4 и Command Line Tools.
3. При установке задай пароль системного пользователя postgres; запомни его. Порт 5432. Stack Builder не нужен.
4. Открой pgAdmin 4, раскрой Servers → PostgreSQL 16, введи пароль postgres.
5. Выбери Databases → postgres, открой Query Tool (правой кнопкой мыши). Выполни **по отдельности**, с включённым Auto-commit:

```sql
CREATE ROLE retail LOGIN PASSWORD 'retail';
```

```sql
CREATE DATABASE retail_store OWNER retail;
```

Если роль или база уже существуют, повторно создавать их не нужно; проверь владельца, логин и пароль. Не удаляй базу с данными. Для локальной учебной базы используются логин retail и пароль retail. Таблицы создаёт Hibernate при первом запуске. Настройки находятся в src/main/resources/application.yaml.

Альтернативно из PowerShell (если PostgreSQL установлен по стандартному пути):

```powershell
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -p 5432 -U postgres -d postgres -c "CREATE ROLE retail LOGIN PASSWORD 'retail';"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -p 5432 -U postgres -d postgres -c "CREATE DATABASE retail_store OWNER retail;"
```

При запросе Password укажи пароль postgres, выбранный при установке. Проверка соединения с новой базой (пароль retail):

```powershell
Test-NetConnection localhost -Port 5432
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -p 5432 -U retail -d retail_store -c "SELECT current_database(), current_user;"
```

Если PostgreSQL установлен с другим портом или паролем, можно задать параметры в терминале VS Code до запуска, вместо изменения файлов:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/retail_store"
$env:DB_USERNAME="retail"
$env:DB_PASSWORD="retail"
```

### 3. Открыть проект в VS Code

1. Распакуй архив в отдельную папку (не открывай ZIP в редакторе и не объединяй со старой версией). 
2. VS Code → File → Open Folder → выбери вложенную папку retail-store, непосредственно содержащую pom.xml, mvnw.cmd и src.
3. В Extensions установи **Extension Pack for Java** (Microsoft). Дождись завершения импорта Maven и индексации.
4. Ctrl+Shift+P → **Java: Configure Java Runtime**. В Java Projects должен быть выбран JDK 17. Если требуется, добавь установленный JDK 17 в Java Runtimes. Для language server оставь встроенный runtime расширения: современное платформенное расширение Red Hat запускается на встроенном JRE 21, а проект при этом компилируется JDK 17.
5. Terminal → New Terminal. Выполни:

```powershell
.\mvnw.cmd -version
```

Вывод должен показывать Maven 3.9.9 и Java version: 17.x. Отдельно устанавливать Maven не нужно: первый запуск Maven Wrapper скачает Maven и зависимости, поэтому нужен интернет.

### 4. Запустить приложение

Из той же папки в терминале:

```powershell
.\mvnw.cmd spring-boot:run
```

Дождись строки Started RetailStoreApplication и сообщения о порте 8081. Не закрывай терминал, пока работаешь с сайтом. Открой:

- http://localhost:8081/
- http://localhost:8081/swagger-ui/index.html

Можно также открыть src/main/java/ru/university/retailstore/RetailStoreApplication.java и нажать Run над main (или F5 с конфигурацией RetailStoreApplication). Перед этим база PostgreSQL уже должна работать. Не запускай второй экземпляр приложения одновременно.

Для остановки Java-приложения нажми Ctrl+C. Если база запущена в Docker, после остановки приложения можно выполнить `docker compose down`. Именованный том retail_data сохранит данные; не используй `docker compose down -v`, если они нужны. При обычной PostgreSQL ничего дополнительно останавливать необязательно. При переходе между контейнерной и локальной базами данные автоматически не переносятся.

### 5. Если VS Code подчёркивает Java-код красным

1. Убедись, что открыта папка с pom.xml, а не только src или внешний каталог архива.
2. Проверь команды java -version и .\mvnw.cmd -version в терминале VS Code: именно Java 17 должна использоваться для сборки.
3. В Settings (Ctrl+,), вкладки User и Workspace, проверь java.jdt.ls.java.home. Удали ошибочный вручную заданный путь к JDK 17 или отсутствующей Java; платформенное расширение использует встроенный JRE. Не путай JDK сервера языка и JDK Maven-проекта. Если установлен универсальный вариант расширения без встроенной Java, для сервера языка установи требуемый его версией JDK (обычно 21), оставив JDK 17 для проекта.
4. Ctrl+Shift+P → Java: Configure Java Runtime → JDK 17 для проекта.
5. Ctrl+Shift+P → Java: Clean Java Language Server Workspace → Restart and delete.
6. Дождись загрузки зависимостей. Если осталось красное подчёркивание, запусти реальную проверку из корня проекта:

```powershell
.\mvnw.cmd clean test
```

Если появляется BUILD SUCCESS, Java-код и тесты собираются; диагностику редактора нужно проверять отдельно. При BUILD FAILURE скопируй полностью вывод терминала, а также вывод java -version, .\mvnw.cmd -version и скриншот Problems (Ctrl+Shift+M). Не скрывай настоящие ошибки настройками редактора.

### Частые ошибки запуска

| Ошибка | Действия |
|---|---|
| Connection refused / 5432 | При Docker проверь docker compose ps, docker compose logs postgres и pg_isready; при обычной PostgreSQL проверь службу PostgreSQL 16 через services.msc |
| Bind for 127.0.0.1:5432 failed / port is already allocated | Порт занят другой PostgreSQL или контейнером. Останови его либо используй уже работающую локальную базу |
| password authentication failed | Проверь DB_USERNAME, DB_PASSWORD, логин/пароль в pgAdmin |
| database retail_store does not exist | Создай retail_store с владельцем retail |
| Port 8081 was already in use | Останови предыдущий экземпляр. Проверка: Get-NetTCPConnection -LocalPort 8081 |
| release version 17 not supported | Установи полный JDK 17 и проверь JAVA_HOME / mvnw.cmd -version |
| Failed to resolve artifact | Проверь интернет, VPN/прокси и повтори запуск с .\mvnw.cmd -U spring-boot:run |

[Документация расширения Java: JDK Requirements](https://github.com/redhat-developer/vscode-java/wiki/JDK-Requirements)

## Вход в Swagger

Учётные записи создаются при запуске на чистой базе.

| Логин | Пароль | Роль |
|---|---|---|
| admin | Admin12345! | Администратор, все операции |
| cashier1 | Cashier12345! | Кассир |
| cashier2 | Cashier12345! | Кассир |

1. Раскрой первый раздел **Authentication** → **POST /api/auth/login**.
2. Нажми Try it out, укажи тело и Execute:

```json
{
  "username": "admin",
  "password": "Admin12345!"
}
```

3. В ответе будет 200 и токены. Сессия сохраняется в браузере автоматически (HttpOnly cookie access_token и refresh_token). **Кнопку Authorize нажимать не требуется.**
4. Выполни GET /api/auth/info, затем GET /api/products → Try it out → Execute. Ожидается HTTP 200. На чистой базе каталог пуст ([]) до создания или импорта товаров.
5. Если 401 — заново войди на том же адресе localhost:8081. Не переключайся между localhost и 127.0.0.1. Если в прежней версии сохранялся Bearer-токен вручную, очисти старую авторизацию кнопкой Authorize → Logout или открой приватную вкладку.
6. Access-токен действует 15 минут. POST /api/auth/refresh: Try it out → Execute; токен обновления берётся из cookie, а старые токены отзываются. При отсутствии cookie можно передать refreshToken из ответа на вход. Refresh действует 7 дней. POST /api/auth/logout — выход и удаление cookie. PUT /api/auth/change_password меняет пароль и завершает все сессии.

Внешние клиенты API могут передавать Authorization: Bearer <accessToken>. Для браузера достаточно cookie; в локальной учебной конфигурации они предназначены для http://localhost. Не размещай приложение с демонстрационными паролями и JWT-секретом в публичном интернете.

## Порядок разделов Swagger

1. Authentication — смена пароля, обновление токена, выход, логин, информация.
2. Кассиры и пользователи — GET/PUT/DELETE по id, GET список, POST создание.
3. Поставщики — GET/PUT/DELETE по id, GET список, POST создание.
4. Магазины — GET/PUT/DELETE по id, GET список, POST создание.
5. Каталог товаров — GET каталог, PUT, POST, DELETE, POST фото, POST импорт CSV, GET карточка.
6. Категории — GET/PUT/DELETE по id, GET список, POST создание.
7. Продажи — GET история, POST регистрация.
8. Аналитика — топ-10, ABC-анализ.
9. Отчёты — выгрузка Excel.

Администратор управляет всеми данными и пользователями. Управляющий MANAGER управляет справочниками, товарами, фотографиями и импортом. Кассир CASHIER просматривает данные и регистрирует продажи от своего имени. Номер пользователя для чека можно получить в GET /api/auth/info.

## Быстрая проверка учёта

Примеры числовых идентификаторов ниже подходят для новой базы. На существующей базе сначала получи нужные номера через `GET /api/categories`, `/api/suppliers`, `/api/stores`, `/api/users`. Номер созданного товара бери из его ответа `id`.

### Товар и остатки

`POST /api/products`:

```json
{
  "title": "Футболка",
  "categoryId": 1,
  "supplierId": 1,
  "price": 500,
  "stocks": [
    {"storeId": 1, "quantity": 10},
    {"storeId": 2, "quantity": 7}
  ]
}
```

Ответ: `201`, общий остаток `stockQuantity=17`. Цена задаётся в целых рублях. Дата пополнения при отсутствии `lastRestockedAt` устанавливается автоматически.

`GET /api/products` возвращает каталог. Необязательные фильтры: `category`, `supplier`, `lowStock=true`. Малый остаток означает меньше 5 единиц хотя бы в одном магазине. `GET /api/products/{id}` возвращает одну карточку с остатками и `photoUrl`.

`PUT /api/products` принимает номер в теле запроса и полный актуальный список остатков:

```json
{
  "id": 1,
  "title": "Футболка белая",
  "categoryId": 1,
  "supplierId": 1,
  "price": 500,
  "stocks": [
    {"storeId": 1, "quantity": 10},
    {"storeId": 2, "quantity": 7}
  ]
}
```

Остатки магазинов, отсутствующих в новом списке, удаляются; общий остаток пересчитывается. Изменение товара использует ту же блокировку, что и продажа. `DELETE /api/products` принимает номер параметром `id`, например `/api/products?id=1`. Товар с сохранёнными продажами удалить нельзя: API вернёт `409`, сохранив историю.

### Фотография

В `POST /api/products/{id}/photo` укажи номер товара и выбери файл в поле `file`. Поддерживаются реальные JPEG и PNG размером до 5 МБ и 10 миллионов пикселей. Проверяется содержимое изображения. Новая загрузка заменяет предыдущую.

Фото хранится в PostgreSQL и сохраняется после перезапуска. Адрес фото приходит в карточке товара в поле `photoUrl`. После входа открой этот адрес (например, http://localhost:8081/api/products/1/photo) в другой вкладке того же браузера. Служебный GET для чтения фото сохранён, но скрыт в Swagger, чтобы список операций каталога совпадал с примером.

### Импорт товаров из CSV

В каталоге раскрой `POST /api/products/import`, нажми **Try it out**, выбери файл `catalog.csv` из корня проекта и нажми **Execute**. Файл составлен для новой базы; в существующей базе замени номера категории, поставщика и магазина на реальные из справочников.

Формат: UTF-8, запятая, первая строка — заголовок `title,categoryId,supplierId,price,storeId,quantity`. Каждая строка создаёт отдельный товар с остатком в одном магазине. Название с запятой заключай в двойные кавычки. Многострочные поля не поддерживаются. Для существующего товара с несколькими магазинами используй PUT и весь список остатков.

```csv
title,categoryId,supplierId,price,storeId,quantity
"Футболка, хлопок",1,1,750,1,12
Брюки,2,2,1800,2,7
Ошибочная строка,1,1,500,1,-1
```

Ответ при корректных справочниках: total=3, imported=2, failed=1, errors содержит lineNumber=4 и причину. Каждая строка импортируется в собственной транзакции: ошибка в одной строке не отменяет остальные. Импорт доступен администратору и управляющему.

### Продажа и отказ

`POST /api/sales`:

```json
{
  "storeId": 1,
  "cashierId": 1,
  "items": [
    {"productId": 1, "quantity": 7}
  ]
}
```

После ответа `201` повтори получение карточки товара. У первого магазина останется 3, у второго — 7, суммарно — 10. Выручка этой продажи: 3500 рублей. Товар попадёт под `lowStock=true`. После успешной транзакции в терминале также появится WARN о падении остатка ниже 5 шт.

Попытайся продать ещё 100 единиц того же товара. Ожидается `409`; остатки и число продаж не меняются. Для проверки полного отката добавь в один чек два товара: одного должно хватать, второго — не хватать. После `409` не должен списаться ни один из них. Одинаковые товары в нескольких строках чека сначала объединяются по количеству.

### История, аналитика и Excel

- `GET /api/sales`: фильтры `storeId`, `from`, `to`; даты включаются целиком. `page=0` — первая страница, `size=20` — стандартный размер. Сортировка по умолчанию: `soldAt,desc`.
- `GET /api/analytics/top-products?period=month`: топ-10 по выручке за текущий календарный период. Допустимы `day`, `week`, `month`, `year`; неделя начинается с понедельника. Используется сохранённая цена на момент продажи.
- `GET /api/analytics/abc`: анализ всей истории по порогам 80% и 95%; товары без продаж имеют класс C.
- `GET /api/reports/revenue/export?format=xlsx`: скачивание Excel. Необязательные параметры: `from`, `to`, `storeId`. Без дат берётся текущий месяц по сегодня. Листы: **Выручка** и **Тепловая карта**. Отчёт скачивается через авторизованный запрос Swagger, поскольку API требует токен.

## Справочники и пользователи

Тела запросов создания и изменения справочников:

```json
{"name": "Обувь"}
```

Это категория. Для поставщика:

```json
{"name": "Текстиль", "contactInfo": "+7 900 000-00-00"}
```

Для магазина:

```json
{"address": "ул. Садовая, 15"}
```

Создание пользователя через `POST /api/users`:

```json
{
  "username": "manager",
  "password": "Manager12345!",
  "fullName": "Управляющий магазином",
  "role": "MANAGER"
}
```

При изменении пользователя `PUT /api/users/{id}` пароль можно не передавать: текущий сохранится. Изменение логина, роли или пароля завершает существующие сессии этого пользователя. Логины уникальны без учёта регистра. Нельзя удалить себя или понизить роль последнего администратора.

Категории и поставщики, используемые товарами, не удаляются. Магазины с продажами или ненулевыми остатками и пользователи, указанные в продажах, тоже не удаляются. Такие запросы возвращают `409` вместо повреждения истории или скрытого удаления связанных данных.

## Тестирование

```powershell
.\mvnw.cmd clean test
```

Тесты по умолчанию используют отдельную H2 в памяти и не удаляют данные PostgreSQL. Проверяются бизнес-операции, откат, одновременные продажи, история, аналитика, Excel, авторизация через cookie и Bearer, роли, CRUD, фото, импорт CSV и порядок Swagger.

При проверке на Eclipse Temurin 17.0.21.1 и Maven 3.9.9 получен результат: 32 теста, 0 ошибок, 0 падений, BUILD SUCCESS. Те же 32 теста прошли на PostgreSQL 16.16. Дополнительно выполнен вход и получение непустого каталога через запущенный Swagger UI в браузере. В варианте с добавленным Compose-файлом код Java и настройки Spring совпадают с проверенной версией. В среде проверки Docker Engine недоступен, поэтому контейнер отдельно не запускался; подключение к реальной PostgreSQL 16 проверено.

Для проверки на отдельной PostgreSQL сначала создай тестовую базу retail_test с владельцем retail; затем выполни в отдельном терминале:

```powershell
$env:TEST_DB_URL="jdbc:postgresql://localhost:5432/retail_test"
$env:TEST_DB_USERNAME="retail"
$env:TEST_DB_PASSWORD="retail"
$env:TEST_DB_DRIVER="org.postgresql.Driver"
.\mvnw.cmd clean test
```

Внимание: тестовый профиль использует create-drop и очищает таблицы между сценариями, поэтому не указывай рабочую базу retail_store.

## Структура проекта

```text
retail-store/
  .mvn/wrapper/         Maven Wrapper
  .vscode/              настройки VS Code и запуск main
  catalog.csv           пример импорта
  docker-compose.yml    только PostgreSQL 16 (необязательно при локальной БД)
  pom.xml               зависимости, JDK 17
  src/main/java/ru/university/retailstore/
    api/                контракт ProductApi
    config/             Spring Security, OpenAPI, начальные данные
    controller/         HTTP-методы
    dto/                запросы и ответы
    event/              уведомления о малом остатке после продажи
    exception/          обработка ошибок
    model/              сущности базы
    report/             построчный импорт CSV
    repository/         Spring Data JPA
    security/           JWT, cookie, фильтр, текущий пользователь
    service/            бизнес-логика и транзакции
    spec/               фильтры запросов
  src/main/resources/application.yaml
  src/test/             автотесты и отдельные настройки БД
```

Реализованы основные API варианта и дополнения: CSV и лог малых остатков. Необязательный прогноз даты исчерпания остатка не добавлен.
