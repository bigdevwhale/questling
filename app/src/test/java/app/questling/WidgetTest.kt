package app.questling

import android.view.View
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.TextView
import app.questling.data.Game
import app.questling.data.Live
import app.questling.data.Pet
import app.questling.data.Play
import app.questling.data.Settings
import app.questling.domain.Lang
import app.questling.widget.Note
import app.questling.widget.TavernWidget
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The widget (#12): what the note says, and that its views fill in at every size. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class WidgetTest {
    @Before fun up() { Lang.ru = true }

    private val hades = Game(id = 1, title = "Hades", added = 0, earlier = 60)
    private val catan = Game(id = 2, title = "Catan", kind = Game.BOARD, added = 0)
    private fun play(game: Long, day: Long, start: Long, min: Int, secs: Int = 0) = Play(gameId = game, day = day, start = start, minutes = min, secs = secs)

    @Test fun theLastGameByTheClock() {
        val plays = listOf(play(1, 99, 500, 80), play(2, 98, 400, 45), play(1, 90, 100, 60), play(7, 100, 900, 30))   // the last one's game is gone
        val n = Note.of(Settings(), listOf(hades, catan), plays, 100)
        assertEquals("Hades", n.title); assertEquals("Вчера · 1 ч 20 мин", n.line)
        assertEquals("Всего 3 ч 20 мин", n.total)   // with the hours from before Questling
        assertEquals("Сегодня · 4:37", Note.of(Settings(), listOf(catan), listOf(play(2, 100, 1, 5, 277)), 100).line)   // a puzzle, to the second
    }

    @Test fun nothingPlayedYet() {
        assertNull(Note.of(Settings(), emptyList(), emptyList(), 100).game)
        assertEquals("Catan", Note.of(Settings(), listOf(hades.copy(status = Game.SHELF), catan), emptyList(), 100).title)
    }

    @Test fun aSessionRunningComesFirst() {
        val n = Note.of(Settings(live = Live(start = 1, gameId = 2)), listOf(hades, catan), listOf(play(1, 99, 500, 80)), 100)
        assertTrue(n.live && !n.paused); assertEquals("Catan", n.title)
        assertTrue(Note.of(Settings(live = Live(start = 1, gameId = 2, pausedSince = 5)), listOf(catan), emptyList(), 100).paused)
    }

    @Test fun theViewsFillInAtEverySize() = runBlocking {
        val ctx = RuntimeEnvironment.getApplication(); val c = AppContainer(ctx)
        val g = c.dao.insert(Game(title = "Hades", added = 0))
        suspend fun at(w: Int, h: Int): View = TavernWidget.views(c, w, h).apply(ctx, FrameLayout(ctx))
        assertEquals("Hades", at(320, 170).findViewById<TextView>(R.id.title).text.toString())   // no creature yet
        c.dao.insert(Pet(species = "questling", name = "Q", found = 0, hatched = 1, slot = 0, shiny = true))
        c.dao.insert(play(g, c.clock(), 1, 90))
        for ((w, h) in listOf(110 to 100, 160 to 160, 229 to 400, 230 to 110, 320 to 170, 700 to 500)) {
            val v = at(w, h); assertEquals("$w×$h", "Сегодня · 1 ч 30 мин", v.findViewById<TextView>(R.id.line).text.toString())
        }
        c.settings.update { it.copy(live = Live(start = System.currentTimeMillis() - 60_000, gameId = g)) }
        assertEquals(View.VISIBLE, at(320, 170).findViewById<Chronometer>(R.id.clock).visibility)
        c.settings.update { Settings() }; c.db.close()
    }
}
