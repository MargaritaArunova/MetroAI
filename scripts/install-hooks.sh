#!/bin/sh
# Устанавливает Git hooks из .githooks
# Запуск: ./scripts/install-hooks.sh или из корня: sh scripts/install-hooks.sh

set -e

HOOKS_DIR=".githooks"
GIT_DIR=".git"

if [ ! -d "$GIT_DIR" ]; then
  echo "Not a git repository. Run from project root."
  exit 1
fi

if [ ! -d "$HOOKS_DIR" ]; then
  echo "Directory $HOOKS_DIR not found."
  exit 1
fi

# Сделать хуки исполняемыми
chmod +x "$HOOKS_DIR"/* 2>/dev/null || true

# Назначить .githooks как директорию для hooks
git config core.hooksPath "$HOOKS_DIR"
echo "Git hooks installed. Hooks path: $HOOKS_DIR"
echo "Pre-commit will run: unit tests and basic checks."
