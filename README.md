# PiQuest

[![Paper](https://img.shields.io/badge/Paper-26.2-2f6fb3?style=flat-square)](https://papermc.io/)
![Minecraft](https://img.shields.io/badge/Minecraft-26.2-3fa34d?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![Version](https://img.shields.io/badge/version-1.3.0-blue?style=flat-square)

Плагин квестов и достижений: начисляет репутацию PiSocialCredit за полученные достижения. Можно выбрать, какие достижения учитывать, отключить рецепты, настроить уведомления и автозащиту от повторной выдачи.

[Скачать последний релиз](https://github.com/InkVortexOff/PiQuest/releases/latest) · [Все релизы](https://github.com/InkVortexOff/PiQuest/releases) · [Сообщить о проблеме](https://github.com/InkVortexOff/PiQuest/issues)

## Возможности

- **Начисление кредита за достижения** — `settings.amount-per-quest` (1) кредита за достижение.
- **Однократность** — защита от повторной выдачи одного достижения (`one-time`).
- **Фильтры** — исключение рецептов (`ignore-recipes`), списки `excluded`/`included`, скрытых и корневых достижений.
- **Интеграция с PiSocialCredit** — прямое обращение к плагину.
- **Меню и список** — `/piq menu`, `/piq list [игрок]`.
- **Ручная выдача** — `/piq add <игрок>` с отдельным правом `piquest.grant`.
- **Уведомления** — чат, broadcast, actionbar и звук уровня.
- **Автосохранение и перезагрузка** — `/piq reload`.

## Команды

| Команда | Описание |
| --- | --- |
| `/piq help` | Справка (алиасы: `piquest`, `quests`) |
| `/piq status [игрок]` | Статус игрока |
| `/piq list [игрок]` | Список достижений |
| `/piq menu` | Меню (алиас: `gui`) |
| `/piq add <игрок>` | Ручное начисление квеста |
| `/piq reset <игрок>` | Сброс квестов игрока |
| `/piq reload` | Перезагрузка конфигурации |

## Права

| Право | Назначение |
| --- | --- |
| `piquest.use` | `/piq status` и `/piq list` (по умолчанию все) |
| `piquest.grant` | `/piq add` — ручное начисление |
| `piquest.admin` | `/piq reset`, `/piq reload` |

## Установка

1. Скачайте `PiQuest-1.3.0.jar` со страницы релизов.
2. Положите jar в папку `plugins/` сервера Paper.
3. Установите библиотеки [PiLib](https://github.com/InkVortexOff/PiLib) и [PiSocialCredit](https://github.com/InkVortexOff/PiSocialCredit).
4. Запустите сервер и настройте `plugins/PiQuest/config.yml`.

## Конфигурация

```yaml
settings:
  amount-per-quest: 1
  one-time: true
  ignore-roots: true
  ignore-hidden: true
  grant-on-criterion: false
  autosave: true

socialcredit:
  plugin: PiSocialCredit

filters:
  ignore-recipes: true
  excluded:
    - "minecraft:adventure/kill_all_mobs"
```

## Сборка из исходников

```bash
mvn clean package
```

Готовый jar появится в `target/PiQuest-1.3.0.jar`. Перед сборкой установите `pi-lib` и `pisocialcredit` (`mvn install`).

## Автор

Разработано студией **InkVortexOff** — автор **f1xal**.

## Лицензия

MIT — см. файл [LICENSE](LICENSE).
