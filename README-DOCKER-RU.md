# SOP — запуск в Docker Desktop и CI/CD через Jenkins

## Что входит в стенд

- 6 Java-приложений: `case-api`, `case-audit-service`, `case-notification-service`, `case-grpc-access-client`, `case-grpc-analytics-server`, `case-grpc-enrichment-client`.
- Prometheus собирает Spring Boot метрики `/actuator/prometheus` и метрики, экспортируемые OpenTelemetry Collector.
- Grafana автоматически получает источники Prometheus, Loki и Tempo.
- OpenTelemetry Java Agent автоматически инструментирует Java-приложения и отправляет трассировки и метрики в OpenTelemetry Collector по OTLP/HTTP.
- Tempo хранит распределённые трассировки.
- Grafana Alloy читает логи контейнеров через Docker Engine API и отправляет их в Loki.
- Jenkins содержит job `SOP-CI-CD` и Pipeline из `Jenkinsfile`: Maven Verify → Docker Build → Deploy.

Это учебный локальный стенд наблюдаемости, не production-конфигурация для реальной эксплуатации. Упрощённое приложение хранит бизнес-данные в памяти; PostgreSQL и RabbitMQ в этой версии не используются.

## Требования

- Windows 10/11 и Docker Desktop с Linux containers (WSL 2 backend).
- Docker Compose v2 (`docker compose version`).
- Интернет при первой сборке: Docker Hub, Maven Central, GitHub (OpenTelemetry Java Agent и Docker Compose plugin для Jenkins).
- Рекомендуется выделить Docker Desktop не менее 6 ГБ RAM и 4 CPU. При нехватке памяти закройте тяжёлые программы.

## Первый запуск вручную

Откройте PowerShell в корневой папке проекта — там, где лежит `docker-compose.yml`.

```powershell
docker version
docker compose version
docker compose config -q
docker compose up -d --build
docker compose ps
```

Первая сборка может занять больше пяти минут: загружаются базовые образы, Maven-зависимости, плагины Jenkins и Java Agent. Повторные сборки используют Docker-кэш.

Проверить логи:

```powershell
docker compose logs --tail=100 case-api
docker compose logs --tail=100 otel-collector
docker compose logs --tail=100 alloy
docker compose logs --tail=100 jenkins
```

Остановить просмотр логов: `Ctrl+C` (контейнеры продолжат работать).

## Адреса

| Компонент | Адрес | Учебный вход |
|---|---|---|
| Основной API | http://localhost:8080/api/cases | — |
| Swagger UI | http://localhost:8080/swagger-ui/index.html | — |
| Аудит | http://localhost:8081/api/audit | — |
| Уведомления | http://localhost:8084/ | — |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3000 | `admin` / `admin` |
| Loki API | http://localhost:3100/ready | — |
| Tempo API | http://localhost:3200/ready | — |
| Jenkins | http://localhost:8088 | `admin` / `admin123` |

Порты `8082`, `8083`, `8085` и gRPC `9090` аналитического сервиса доступны внутри Docker-сети. На компьютере опубликован Prometheus на `9090`; конфликта с внутренним gRPC-портом нет.

## Как проверить каждый компонент

### 1. Контейнеры и здоровье Java-сервисов

```powershell
docker compose ps
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod http://localhost:8081/actuator/health
Invoke-RestMethod http://localhost:8084/actuator/health
Invoke-RestMethod http://localhost:8080/api/cases
```

У шести Java-сервисов в `docker compose ps` статус должен стать `Up` (после старта — `healthy`, если Docker успел выполнить healthcheck). Внутренние gRPC-клиенты также проверяются собственными healthcheck.

### 2. Prometheus

Откройте http://localhost:9090/targets. Все задания `case-*` и `otel-collector` должны иметь состояние `UP`. Вкладка Graph позволяет выполнить запрос `up`.

Прямая проверка метрик:

```powershell
(Invoke-WebRequest http://localhost:8080/actuator/prometheus).StatusCode
```

### 3. Grafana

Войдите на http://localhost:3000 (`admin` / `admin`). В меню Connections → Data sources должны быть заранее добавлены Prometheus, Loki и Tempo. Для проверки метрик откройте Explore → Prometheus и выполните `up`.

### 4. Loki — логи

Сгенерируйте запрос к API и откройте Grafana → Explore → выберите Loki. Введите запрос:

```logql
{job="docker"}
```

Если потоков много, добавьте фильтр по метке сервиса, например `{job="docker", service="case-api"}`. Логи появляются с небольшой задержкой. Alloy читает stdout/stderr контейнеров через Docker socket.

### 5. OpenTelemetry и Tempo — трассировки

Сделайте несколько запросов к API:

```powershell
Invoke-RestMethod http://localhost:8080/api/cases
Invoke-RestMethod http://localhost:8081/actuator/health
```

Подождите 5–15 секунд. В Grafana откройте Explore → Tempo → Search и выберите сервис `case-api`. Должны появиться trace-записи. В Docker-логах Java-приложений также включены поля `trace_id` и `span_id` в шаблоне консольного лога.

Проверить приём OTLP можно по логам:

```powershell
docker compose logs --tail=100 otel-collector
```

### 6. Jenkins — автоматическая сборка и развёртывание

Откройте http://localhost:8088, войдите `admin` / `admin123`. Job `SOP-CI-CD` создаётся автоматически при первом старте Jenkins.

1. Откройте `SOP-CI-CD`.
2. Нажмите **Build Now**.
3. Откройте номер сборки → **Console Output**.
4. Дождитесь зелёного результата.
5. В Stage View должны последовательно завершиться этапы проверки исходников, Maven Build/Test, Docker Build, Deploy и проверки контейнеров.

Pipeline запускает Maven `clean verify`, затем собирает образы шести Java-сервисов и компонентов наблюдаемости и обновляет их через Docker Compose. Сам контейнер Jenkins не пересоздаётся во время собственного Pipeline.

## Как изменить проект и пересобрать

### Изменение Java-кода

1. Измените нужный `.java` файл.
2. Для ручной сборки выполните:

```powershell
docker compose build case-api
docker compose up -d --no-deps case-api
docker compose ps
```

3. Для демонстрации CI/CD вместо ручных команд нажмите **Build Now** в Jenkins. Pipeline выполнит тесты, соберёт образы и развернёт приложение.

### Изменение Dockerfile

После изменения `Dockerfile` запустите в Jenkins **Build Now**. Для ручной проверки:

```powershell
docker compose build case-api
docker compose up -d --no-deps case-api
```

Если меняете общий Dockerfile, пересобирайте тот сервис, который хотите проверить, либо все шесть Java-сервисов.

### Изменение конфигурации наблюдаемости

Конфигурации Prometheus, Grafana, Loki, Alloy, Tempo и Collector копируются в соответствующие образы. После изменения файла пересоберите соответствующий сервис:

```powershell
docker compose build prometheus grafana loki alloy tempo otel-collector
docker compose up -d --no-deps prometheus grafana loki alloy tempo otel-collector
```

## Остановка и очистка

Остановить контейнеры, сохранив данные в volumes:

```powershell
docker compose down
```

Удалить также накопленные данные Prometheus, Grafana, Loki, Tempo и Jenkins:

```powershell
docker compose down -v
```

Не используйте `down -v`, если хотите сохранить историю Jenkins и данные наблюдаемости.

## Перенос на другой компьютер

1. Перед переносом остановите проект: `docker compose down`.
2. Скопируйте всю папку проекта на флешку или отправьте её в Git. В папке должны быть `docker-compose.yml`, `Dockerfile`, `pom.xml`, каталоги всех модулей, `prometheus`, `grafana`, `loki`, `alloy`, `tempo`, `otel`, `jenkins`, `Jenkinsfile`.
3. Не копируйте `.idea` и `target` — они не нужны для сборки. `.dockerignore` исключает их из Docker build context.
4. На новом компьютере установите/запустите Docker Desktop, переключите его на Linux containers и дождитесь состояния Engine running.
5. Откройте PowerShell в корне скопированного проекта и выполните команды из раздела «Первый запуск вручную».
6. При первом запуске требуется интернет для загрузки базовых образов, Maven-зависимостей и плагинов Jenkins.

## Если что-то не запускается

- `port is already allocated`: порт занят другой программой. Закройте её или измените левую часть соответствующего `ports` в Compose.
- Java-контейнер `unhealthy`: посмотрите `docker compose logs --tail=150 ИМЯ_СЕРВИСА`.
- Jenkins не видит Docker: проверьте, что Docker Desktop запущен, доступен `/var/run/docker.sock` и в Compose у Jenkins есть socket volume и `group_add: ["0"]`.
- Jenkins не создал job: проверьте `docker compose logs jenkins`; при первом старте дождитесь окончания установки плагинов. Если Jenkins volume был создан ранее с неудачной инициализацией, остановите проект и удалите только `jenkins-data` через `docker compose down -v` (это удалит историю Jenkins и остальные данные volumes тоже).
- Нет трассировок: сделайте запрос к `case-api`, подождите 15 секунд и проверьте логи `otel-collector` и `tempo`.
- Нет логов: проверьте контейнер Alloy и доступ к Docker socket: `docker compose logs --tail=100 alloy`.
- Ошибка сборки Maven: откройте полный вывод ошибки. Частая причина первой сборки — временно недоступен Maven Central или GitHub.

## Важные особенности учебного приложения

- PostgreSQL и RabbitMQ не запускаются и не требуются этой версии проекта.
- Данные приложения хранятся в памяти и сбрасываются после перезапуска `case-api`.
- `docker compose down` сохраняет named volumes; `docker compose down -v` удаляет их.
- Учебные пароли Grafana и Jenkins заданы явно для простоты демонстрации. Не используйте их в реальной сети или production.
