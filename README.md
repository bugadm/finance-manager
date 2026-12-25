# Personal Finance Manager

Учебный проект в рамках курса ООП на Java. Кроссплатформенное консольное приложение для управления личными финансами с поддержкой многопользовательского режима.

[![CI/CD](https://github.com/bugadm/finance-manager/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/bugadm/finance-manager/actions/workflows/ci-cd.yml)

## Функционал

- Регистрация и вход по логину и паролю.
- Учет баланса, доходов и расходов.
- Бюджеты по категориям расходов.
- Статистика доходов, расходов и бюджетов.
- Оповещения о превышении бюджета и расходов над доходами.
- Переводы между пользователями.
- Сохранение и загрузка данных из файла `finance_data.txt`.
- Проверка пользовательского ввода.

Это учебное приложение: данные и пароли в локальном файле не шифруются. Не используйте реальные пароли и финансовые данные.

## Сборка и запуск

Требования: JDK 17+ и Apache Maven 3.9+.

```bash
mvn clean verify
java -jar target/finance-manager.jar
```

Запуск только автоматических тестов:

```bash
mvn test
```

## CI/CD

Workflow: `.github/workflows/ci-cd.yml`.

- Push, Pull Request и ручной запуск: компиляция, автоматические тесты JUnit, сборка JAR, проверка запуска JAR.
- Maven-зависимости кэшируются по содержимому `pom.xml`.
- После успешных проверок JAR загружается как скачиваемый артефакт в GitHub Actions.
- После Push тега `v*` результат успешной сборки публикуется в GitHub Releases.

Готовые сборки: [Actions](https://github.com/bugadm/finance-manager/actions).
Версии: [Releases](https://github.com/bugadm/finance-manager/releases).

## Запуск через Docker

Локальная сборка:

```bash
docker build -t finance-manager:local .
docker run --rm -it finance-manager:local
```

Скачивание и запуск опубликованного образа:

```bash
docker pull ghcr.io/bugadm/finance-manager:latest
docker run --rm -it ghcr.io/bugadm/finance-manager:latest
```

Docker-образ собирается с использованием multi-stage build.
Сборка выполняется в Maven, финальный образ содержит
Java Runtime 17 и исполняемый JAR.

Публикация выполняется автоматически через GitHub Actions
в GitHub Container Registry (GHCR).
