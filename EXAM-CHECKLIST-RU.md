# Шпаргалка к зачёту — SOP Docker

## До зачёта

- [ ] Скопировать всю папку проекта на флешку и дополнительно сохранить архив.
- [ ] Проверить, что в корне лежат `docker-compose.yml`, `Dockerfile`, `pom.xml`, `Jenkinsfile`.
- [ ] На своём компьютере выполнить `docker compose config -q`.
- [ ] Убедиться, что Docker Desktop работает с Linux containers.
- [ ] Запомнить адреса: API `localhost:8080`, Grafana `localhost:3000`, Prometheus `localhost:9090`, Jenkins `localhost:8088`.

## На компьютере университета

1. Запустить Docker Desktop и дождаться `Engine running`.
2. Скопировать папку проекта с флешки в простое место, например `C:\SOP-project-main`.
3. Открыть PowerShell в папке проекта.
4. Проверить Docker:

```powershell
docker version
docker compose version
docker compose config -q
```

5. Собрать и запустить всё:

```powershell
docker compose up -d --build
```

6. Проверить состояние:

```powershell
docker compose ps
```

7. Открыть основной API `http://localhost:8080/swagger-ui/index.html` и Grafana `http://localhost:3000`.
8. В Prometheus `http://localhost:9090/targets` показать `UP`.
9. В Grafana → Explore показать запросы Loki `{job="docker"}` и поиск трассировок в Tempo.
10. Открыть Jenkins `http://localhost:8088`, войти `admin` / `admin123`, открыть `SOP-CI-CD`, нажать **Build Now**.
11. Показать этапы Pipeline и успешный Console Output.

## Если преподаватель попросит изменить код

1. Открыть Java-файл в нужном модуле и внести изменение.
2. Сохранить файл.
3. Открыть Jenkins → `SOP-CI-CD` → **Build Now**.
4. Показать этап Maven Verify, затем Docker Build и Deploy.
5. После зелёной сборки обновить страницу API и показать результат.

## Если преподаватель попросит изменить Dockerfile

1. Открыть корневой `Dockerfile`.
2. Показать этап `builder` (Maven собирает JAR) и runtime-этап (JRE запускает JAR от непривилегированного пользователя `app`).
3. При необходимости изменить инструкцию.
4. Запустить `SOP-CI-CD` через **Build Now**.
5. Показать, что Docker Build создаёт новый образ, а Deploy обновляет контейнер.

## Команды, которые стоит запомнить

```powershell
# Проверить конфигурацию
docker compose config -q

# Собрать и запустить весь проект
docker compose up -d --build

# Посмотреть контейнеры
docker compose ps

# Посмотреть логи сервиса
docker compose logs -f case-api

# Пересобрать один сервис вручную
docker compose build case-api
docker compose up -d --no-deps case-api

# Остановить проект
docker compose down
```

## Что сказать преподавателю

- Docker Compose описывает многоконтейнерное приложение и сеть между сервисами.
- Dockerfile собирает Java-приложение в два этапа: Maven builder и небольшой JRE runtime. В runtime запускается только готовый JAR.
- Prometheus собирает метрики, Grafana отображает метрики, логи и трассировки.
- OpenTelemetry Agent автоматически инструментирует Java-приложения и отправляет OTLP-данные в Collector.
- Tempo хранит распределённые трассировки.
- Grafana Alloy собирает stdout/stderr контейнеров и передаёт их в Loki.
- Jenkins выполняет CI/CD Pipeline: Maven Verify → Docker Build → Deploy.
- Docker volumes сохраняют данные компонентов наблюдаемости и Jenkins между перезапусками.

## Если возникла проблема

Не удалять volumes и не запускать `docker compose down -v` без необходимости. Сначала показать преподавателю конкретную ошибку командой `docker compose logs --tail=100 ИМЯ_СЕРВИСА`.
