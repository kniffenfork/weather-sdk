# Weather SDK (Quarkus)

Небольшой сервис на Quarkus, который предоставляет REST‑эндпоинт для получения текущей погоды по названию города. Данные берутся из OpenWeather API, результаты кэшируются в памяти и могут периодически обновляться фоновым заданием.

Основной эндпоинт: `GET /weather?city={имя_города}`

- Формат ответа — JSON
- Автогенерируемая Swagger UI: `/swagger-ui` (включена по умолчанию в dev/prod через флаг `SWAGGER_UI_ENABLED`)


## Содержание

- [Что внутри](#что-внутри)
- [Быстрый старт](#быстрый-старт)
- [Конфигурация](#конфигурация)
- [API](#api)
- [Примеры](#примеры)
- [Кэш и фоновое обновление](#кэш-и-фоновое-обновление)
- [Сборка и запуск](#сборка-и-запуск)
- [Тестирование](#тестирование)
- [Траблшутинг](#траблшутинг)


## Что внутри

Ключевые классы:

- `com.example.controller.WeatherController` — REST‑контроллер `GET /weather`.
- `com.example.service.WeatherService` — доменная логика работы с погодой (через клиентов внешних API).
- `com.example.client.GeocodingApiClient` — клиент геокодинга (получение координат по названию города).
- `com.example.client.OpenWeatherApiClient` — клиент OpenWeather One Call API (погода по координатам).
- `com.example.cache.CacheConfig` — конфигурация Guava `LoadingCache<String, WeatherResponse>` для кэширования.
- `com.example.job.CachePollingJob` — периодическое обновление кэша (опционально).

Схема конфигурации — `src/main/resources/application.yaml`.


## Быстрый старт

1) Установите переменную окружения с ключом OpenWeather:

```bash
export OPENWEATHER_API_KEY=ваш_ключ
```

2) Запустите в dev‑режиме (горячая перезагрузка):

```bash
./gradlew quarkusDev
```

3) Откройте:

- API: `http://localhost:8080/weather?city=Berlin`
- Swagger UI: `http://localhost:8080/swagger-ui`
- Dev UI (только в dev): `http://localhost:8080/q/dev/`


## Конфигурация

Конфиг по умолчанию: `src/main/resources/application.yaml`

```yaml
openweather-api:
  apiKey: ${OPENWEATHER_API_KEY}

quarkus:
  rest-client:
    geocoding-api:
      url: http://api.openweathermap.org/geo/1.0/direct
      logging:
        scope: request-response
        body-limit: 100
    openweather-api:
      url: https://api.openweathermap.org/data/3.0/onecall
      logging:
        scope: request-response
        body-limit: 100
  swagger-ui:
    enabled: ${SWAGGER_UI_ENABLED:true}
    path: /swagger-ui

cache:
  ttl: 10m
  max-size: 10
  polling:
    enabled: ${POLLING_ENABLED:true}
    period: 20s
```

Переменные окружения:

- `OPENWEATHER_API_KEY` — обязательный API‑ключ OpenWeather.
- `SWAGGER_UI_ENABLED` — включает/выключает Swagger UI (по умолчанию `true`).
- `POLLING_ENABLED` — включает/выключает фоновое обновление кэша (по умолчанию `true`).

Параметры кэша:

- `cache.ttl` — время жизни записей в кэше (например, `10m`).
- `cache.max-size` — максимальное количество записей.
- `cache.polling.enabled` — включить периодическое обновление.
- `cache.polling.period` — период фоновой синхронизации (например, `20s`).


## API

GET `/weather`

Параметры query:

- `city` — обязательный, название города (строка, не пустая).

Коды ответов:

- `200 OK` — успешный ответ с погодой.
- `400 Bad Request` — невалидные параметры.
- `404 Not Found` — координаты города не найдены.
- `502 Bad Gateway` — ошибка при обращении к внешним API.

Контракты ответов:

- Успех — `WeatherResponse`:
  - `weather` (`WeatherData`): общее описание (список условий/иконок может быть агрегирован в поле `description`).
  - `temperature` (`TemperatureData`): текущая температура, ощущается как, минимальная/максимальная (если доступны).
  - `visibility` (`Integer`): видимость в метрах.
  - `wind` (`WindData`): скорость/направление ветра.
  - `datetime` (`UnixTimestamp`): время наблюдения (Unix epoch сек.).
  - `sys` (`SysData`): восход/закат.
  - `timezone` (`Integer`): смещение таймзоны в секундах.
  - `name` (`String`): нормализованное название населенного пункта.

- Ошибка — `ErrorResponse`:
  - `message` — человекочитаемое описание.


## Примеры

Запрос:

```bash
curl "http://localhost:8080/weather?city=mosc"
```

Успешный ответ (примерная структура):

```json
{
  "weather": {
    "main": "Clear",
    "description": "clear sky"
  },
  "temperature": {
    "temp": 274.62,
    "feels_like": 272.34
  },
  "visibility": 10000,
  "wind": {
    "speed": 3.5
  },
  "datetime": 1731901200,
  "sys": {
    "sunrise": 1763450632,
    "sunset": 1763482069
  },
  "timezone": 3600,
  "name": "Moscow"
}
```

Ошибка 404:

```json
{
  "message": "Coordinates for city 'FooBarBaz' not found"
}
```


## Кэш и фоновое обновление

Сервис использует `Guava LoadingCache<String, WeatherResponse>`:

- При первом запросе по городу данные извлекаются из OpenWeather и записываются в кэш.
- Повторные запросы в пределах `cache.ttl` отдают результат из кэша.
- Если включён `cache.polling.enabled`, то `CachePollingJob` периодически обновляет записи, чтобы кэш оставался «тёплым» и свежим без задержек для клиента.


## Сборка и запуск

Dev‑режим:

```bash
./gradlew quarkusDev
```

Обычная сборка (JAR):

```bash
./gradlew build
java -jar build/quarkus-app/quarkus-run.jar
```

Uber‑JAR:

```bash
./gradlew build -Dquarkus.package.jar.type=uber-jar
java -jar build/*-runner.jar
```

Native (GraalVM):

```bash
./gradlew build -Dquarkus.native.enabled=true
# или в контейнере, если GraalVM не установлен локально
./gradlew build -Dquarkus.native.enabled=true -Dquarkus.native.container-build=true
```

Docker (пример для JVM):

```bash
# соберёт образ c именем weather-sdk:latest
./gradlew quarkusBuild
docker build -f src/main/docker/Dockerfile.jvm -t weather-sdk:latest .

# запуск
docker run --rm -p 8080:8080 \
  -e OPENWEATHER_API_KEY=$OPENWEATHER_API_KEY \
  -e SWAGGER_UI_ENABLED=true \
  -e POLLING_ENABLED=true \
  weather-sdk:latest
```


## Тестирование

Тесты лежат в `src/test/java`.

Запуск:

```bash
./gradlew test
```


## Траблшутинг

- Ошибка 401/403 от OpenWeather — проверьте `OPENWEATHER_API_KEY`.
- Ошибка 404 — проверьте корректность параметра `city` и наличие координат для этого города в OpenWeather Geocoding API.
- Долгая первая загрузка — ожидаемо при холодном кэше; можно включить `cache.polling.enabled` для проактивного прогрева.
- Не открывается Swagger UI — убедитесь, что `SWAGGER_UI_ENABLED=true` и путь `/swagger-ui` не перекрывается прокси/ингрессом.

Полезные ссылки:

- Quarkus: https://quarkus.io/
- OpenWeather Geocoding API: https://openweathermap.org/api/geocoding-api
- OpenWeather One Call API 3.0: https://openweathermap.org/api/one-call-3
