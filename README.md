<h1 align="center">PuffPipe</h1>

<p align="center">YouTube-клиент для Android без аккаунта и рекламы Google</p>

<p align="center">
  <a href="https://github.com/TeamNewPipe/NewPipe"><img src="https://img.shields.io/badge/основа-NewPipe_0.29.3-CD201F?style=for-the-badge" alt="основа: NewPipe 0.29.3"></a>
  <img src="https://img.shields.io/badge/лицензия-GPL--3.0-333333?style=for-the-badge" alt="лицензия: GPL-3.0">
</p>

Форк [NewPipe](https://github.com/TeamNewPipe/NewPipe) 0.29.3 с новым интерфейсом и дополнительными функциями.
PuffPipe не связан с командой NewPipe: об ошибках форка им сообщать не нужно.

## Что изменено

- **Интерфейс**: Material 3, крупные скруглённые карточки и кнопки с объёмной нижней гранью, панель вкладок внизу, новые светлая, тёмная и чёрная темы.
- **Анонимный режим**: не сохраняет историю, позиции просмотра, запросы и кэш, скрывает превью в списке недавних приложений. IP-адрес он не скрывает.
- **Таймер сна**: 15–90 минут или до конца видео.
- **Ускорение удержанием**: долгое нажатие на видео включает 2×, пока палец на экране.
- **Пропуск рекламных вставок** через SponsorBlock, по умолчанию выключен.
- **Цвета обоев** на Android 12 и новее.

Отдельный идентификатор `app.puffpipe` позволяет держать приложение рядом с NewPipe.

## Сборка

```bash
./gradlew :app:assembleContinuous
```

## Лицензия

GPL-3.0-or-later, как и у NewPipe, см. [LICENSE](LICENSE). Исходное описание: [README NewPipe](https://github.com/TeamNewPipe/NewPipe#readme).
