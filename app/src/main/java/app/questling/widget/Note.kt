package app.questling.widget

import app.questling.data.Game
import app.questling.data.Play
import app.questling.data.Settings
import app.questling.domain.cap
import app.questling.domain.dur
import app.questling.domain.playLen
import app.questling.domain.relDay
import app.questling.domain.tr

/** What the note on the tavern wall says: the session running, else the game played last. [game] null when there is nothing to play yet. */
data class Note(val label: String, val title: String, val line: String, val total: String, val game: Game?, val live: Boolean = false, val paused: Boolean = false) {
    companion object {
        fun of(s: Settings, games: List<Game>, plays: List<Play>, today: Long): Note {
            val byId = games.associateBy { it.id }
            fun total(g: Game): String {
                val min = plays.filter { it.gameId == g.id }.sumOf { it.minutes } + g.earlier
                return if (min > 0) tr("Всего ", "In all ") + dur(min * 60) else ""
            }
            if (s.live.on) {
                val g = byId[s.live.gameId]; val paused = s.live.pausedSince > 0
                return Note(if (paused) tr("Перерыв", "On a break") else tr("Идёт сессия", "Playing now"), g?.title ?: tr("Сессия", "A session"), "", g?.let(::total).orEmpty(), g, true, paused)
            }
            val last = plays.filter { it.gameId in byId }.maxByOrNull { it.start }
            if (last != null) {
                val g = byId.getValue(last.gameId)
                return Note(tr("Последняя игра", "Last played"), g.title, relDay(last.day, today).cap() + " · " + playLen(last), total(g), g)
            }
            val g = games.filter { it.status == Game.PLAYING }.maxByOrNull { it.id }
                ?: return Note(tr("Трактир", "The tavern"), tr("Во что играем?", "What are we playing?"), tr("Сессий пока нет", "No sessions yet"), "", null)
            return Note(tr("Сейчас играю", "Playing now"), g.title, tr("Сессий пока нет", "No sessions yet"), total(g), g)
        }
    }
}
