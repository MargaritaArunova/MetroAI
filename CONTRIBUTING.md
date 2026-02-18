# Руководство по контрибуции

## Перед началом

1. **Установите Git hooks** (проверки перед коммитом и единый стиль):

   ```bash
   ./scripts/install-hooks.sh
   ```

2. Убедитесь, что проект собирается и тесты проходят:

   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```

## Ветки

- `main` — стабильная ветка, в неё попадают только проверенные изменения (через PR).
- `develop` — разработка (опционально).
- Фичи/баги — ветки от `main` или `develop`, например: `feature/issue-123`, `fix/login`.

## Коммиты

- Пишите осмысленные сообщения коммитов на русском или английском.
- Рекомендуемый формат: `тип: краткое описание` (например: `fix: исправлена отправка черновика без сети`).

## Pull Request

1. Создайте ветку от актуальной `main`/`develop`.
2. Внесите изменения, убедитесь, что проходят тесты и pre-commit.
3. Откройте PR в `main` (или `develop`).
4. CI (GitHub Actions) должен пройти: сборка, тесты, lint.

## CI/CD

- **GitHub Actions** (`.github/workflows/android-ci.yml`):
  - при `push` и `pull_request` в `main`/`develop`: сборка debug, unit-тесты, lint;
  - при `push` в `main`: дополнительно собирается unsigned release APK (артефакт).

- Артефакты (APK) доступны во вкладке Actions после успешного прогона.

## Стиль кода

- В проекте используется **EditorConfig** (`.editorconfig`): отступы, пробелы, окончания строк.
- Kotlin: следуйте [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html).
