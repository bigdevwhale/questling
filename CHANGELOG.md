# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.5.0] - 2026-12-23

### Added
- **The tavern on the home screen (#12):** a widget with your main creature in the room as you furnished it, the real sky in the window, and a note with the game played last – its cover, when, how long and the hours in all. A tap on the note starts a session with that game; while a session runs, its clock ticks there and a tap opens it. Resizes from 2×2 up.

### Fixed
- On Android 12 and older, break reminders follow the language chosen in the app.

<!-- tg
Появился виджет «Трактир»: главный питомец в вашей комнате и последняя игра с обложкой и временем.
Нажмите на записку – откроется начало сессии с этой игрой, а во время сессии на виджете тикает таймер.
Напоминания о перерыве теперь приходят на языке, выбранном в приложении.
-->

## [1.4.0] - 2026-12-18

### Added
- **Puzzles timed to the second (#11):** a game tagged «Puzzle» takes minutes and seconds, both when written down by hand and at the end of a live session, where the timer's exact time is filled in. The game page shows the fastest and the last time; the journal shows such sessions as «4:37». Stats, quests and pets still count minutes; the seconds live next to them and go into the backup.

<!-- tg
Головоломки теперь считаются с точностью до секунды – и вручную, и с таймером.
На странице игры видно самое быстрое прохождение и последнее.
-->

## [1.3.4] - 2026-12-08

### Fixed
- **Catalogue search no longer gets stuck (#6):** a request is tried up to three times, each on a fresh connection; a connection kept from an earlier search could be dead and failed every search until the app restarted. Editing the title clears the old error.

### Changed
- **«Put aside» is now «Dropped» (#9):** for games you tried and won't go back to; «On the shelf» stays for those waiting their turn.

<!-- tg
Questling 1.3.4
Поиск в каталоге больше не застревает на ошибке до перезапуска.
Статус «Отложена» теперь называется «Брошена» – для игр, к которым не вернётесь.
-->

## [1.3.3] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.3.2] - 2026-11-27

### Fixed
- **A finished session could go missing.** When the app had been closed in the background during a long session – a late evening on the PC, say – and was opened again to finish it, «Write it down» could lose the session. Now a session is let go only once it is safely written down.

<!-- tg
Исправлено: долгая сессия (например, вечер за ПК) иногда не записывалась после нажатия «Записать», если Questling успел закрыться в фоне. Теперь сессия сохраняется всегда
-->

## [1.3.1] - 2026-11-26

### Added
- **Hours played before Questling (#5):** a game's card takes the hours you had before – thousands from Steam, say – in one go. They count in the game's hours but are not a session and bring no rewards.

### Fixed
- **Phone game sessions could go missing (#4)** when a game switched screens inside itself – an ad, a loader, a login. A game now counts as open while any of its screens is.

<!-- tg
Новое: в карточке игры можно сразу вписать часы, наигранные до Questling, например тысячи часов из Steam. Они войдут в часы игры, но не станут сессией
Исправлено: сессии в играх на телефоне иногда не записывались, если в игре показывалась реклама или менялся экран
-->

## [1.3.0] - 2026-11-20

### Changed
- **The bottom bar is the tavern's counter:** honey planks with a brass trim and rivets, pixel icons for the tavern, the journal, the trophies and the creatures, and a brass medallion in the middle to start a session (an hourglass while one runs). The open tab rises a little in a warm glow.

### Fixed
- **A weekly quest could show as done and not be paid (#3).** Quests are now checked first, on their own, so nothing else can hold back their gold; and a quest the list shows as done but unpaid is settled the moment the list opens. Done quests say what they brought.

<!-- tg
Нижнее меню теперь – трактирная стойка с пиксельными иконками и латунным медальоном «Играть»
Исправлено: задания недели могли показаться выполненными, но не принести золото. Теперь каждое платит сразу, а уже выполненные засчитаются при открытии списка
-->

## [1.2.1] - 2026-11-19

### Fixed
- **The weather service knows who is asking:** the tavern window's weather requests now introduce themselves as Questling, as MET Norway asks every app to do.

### Changed
- **Ready for Google Play:** the first version to go to Google Play, with a privacy policy in English and Russian. The APK on GitHub and the app from Play are signed with the same key and update each other.

<!-- tg
Questling 1.2.1 готовится к выходу в Google Play. Версия из Play и APK с GitHub подписаны одним ключом и обновляют друг друга.
Запросы погоды для окна трактира теперь честно представляются как Questling.
-->

## [1.2.0] - 2026-11-18

### Added
- **Covers and pictures are in the backup:** the backup is now a zip with the journal, the games' covers and the sessions' screenshots and photos, so a restore brings the pictures back too. Older backups (a bare JSON file) still load; the pictures on the phone stay as they are for those.
- **Moving to a new phone through Lingvale:** Lingvale can now gather the backups of all our apps into one file and load them back on another phone. Questling hands it the same backup file the settings save and takes one back the same way. Only Lingvale signed with our key is answered, loading happens only after you confirm it in Lingvale, and nothing leaves the phone.

<!-- tg
В резервную копию теперь попадают обложки игр и снимки сессий. Старые копии по-прежнему читаются.
Переезд на новый телефон через Lingvale: деревня собирает копии всех наших приложений в один файл и возвращает их на новом телефоне.
-->

## [1.1.0] - 2026-11-16

### Added
- **Lingvale, the village of the pets from all our apps:** Questling now has a small read-only bridge, so in Lingvale you can build the tavern and its residents move in with their days. The bridge answers only Lingvale signed with our key; it changes nothing and nothing leaves the phone.

<!-- tg
Питомцы Questling теперь могут жить в Lingvale – общей деревне наших приложений.
В Lingvale для них можно построить таверну, и жильцы переедут туда сами вместе со своими днями.
Данные остаются в Questling: деревня их только читает.
-->

## [1.0.1] - 2026-11-15

- Phone games are found again: on Android 11 and newer the tracker could not see other apps, so no game was ever recognised.
- A session played while Questling stayed in the background is found when you come back to the app, not only after a restart (#1).
- A game still on screen when the app looks is offered later as one whole session instead of being cut in two or lost; going back to a game after a look counts as a new session.

<!-- tg
Questling 1.0.1: игры на телефоне снова находятся сами.
Раньше на Android 11 и новее трекер не видел игры, а сессия, сыгранная при свёрнутом Questling, терялась до перезапуска приложения. Теперь находится каждая сессия, как только вы возвращаетесь в Questling.
-->

## [1.0.0] - 2026-11-14

The first release of Questling.

- A diary of everything you play – video games, board games, card games, tabletop RPGs, phone games – set in a tavern at the crossroads of worlds.
- Sessions with a running clock or written down afterwards: the result, everybody's score, a moment (a boss, a chapter, the credits, 100%), the mood, a note, pictures.
- Games with a catalogue lookup (Wikidata and Wikipedia) for the cover, year, maker and genres; status, a rating out of ten, notes on where you stopped.
- Screenshots made during a session are offered when it ends; photos from the gallery or the phone's own camera; an album.
- Phone game sessions found through usage access, each confirmed with one tap.
- Table tools: dice from d4 to d100, «who goes first», a turn timer, a score sheet.
- Players: hours together and the score between you.
- 36 creatures drawn as pixel art – out of game worlds and ordinary animals – found by the way you play; six stats, a class and a favourite genre each.
- Nearly 300 trophies in four metals, as ladders and secret ones; three weekly quests; a quarterly season of thirty levels; a shop for the tavern. Nothing is sold for money.
- The summary: hours, a calendar, games, genres, platforms, wins and losses, habits, the year in games; nine kinds of share cards.
- The pet yawns after a long stretch without a break; breaks are rewarded, and long days feed the creatures less.

<!-- tg
Questling – дневник всего, во что вы играете: видеоигры, настолки, карточные игры, ролёвки и игры на телефоне.
Запускаете таймер или записываете сессию потом. Приложение запомнит, чем всё закончилось, кто победил и на чём вы остановились, а скриншоты сессии подхватит само.
Пока вы играете, в трактире растут питомцы. Их 36, и каждый приходит за то, как именно вы играете. А ещё здесь почти 300 трофеев, задания недели и сезон.
-->
