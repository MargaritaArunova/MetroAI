# Git Hooks

В этой папке лежат хуки для репозитория.

## Установка

Из корня проекта:

```bash
./scripts/install-hooks.sh
```

или вручную:

```bash
chmod +x .githooks/pre-commit
git config core.hooksPath .githooks
```

## Pre-commit

Перед каждым коммитом выполняются:

- проверка, что в коммит не попадают `local.properties`, `.env`, секреты, keystore;
- запуск unit-тестов: `./gradlew testDebugUnitTest`.

Коммит не пройдёт, если тесты падают или добавлены чувствительные файлы.

## Отключение на один раз

```bash
git commit --no-verify -m "message"
```

Использовать только при необходимости.
