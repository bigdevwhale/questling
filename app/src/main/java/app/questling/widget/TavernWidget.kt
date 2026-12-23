package app.questling.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import app.questling.AppContainer
import app.questling.MainActivity
import app.questling.R
import app.questling.container
import app.questling.domain.Engine
import app.questling.domain.tr
import app.questling.ui.art.Sky
import app.questling.ui.art.poseNow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The tavern on the home screen (#12): the leader in the room as it is furnished, and a note with the game played last.
 * A tap on the room opens the app, on the note – the start of a session with that game, or the session running.
 */
class TavernWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val c = context.container
        watch(c)
        val pending = goAsync()
        c.scope.launch { try { refresh(c) } finally { pending.finish() } }
    }

    /** Resized: the room is painted again at the new size. */
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) = onUpdate(context, manager, intArrayOf(id))

    companion object {
        private val watching = AtomicBoolean()
        private fun ids(ctx: Context): IntArray = runCatching { AppWidgetManager.getInstance(ctx).getAppWidgetIds(ComponentName(ctx, TavernWidget::class.java)) }.getOrNull() ?: IntArray(0)

        /** While the app is alive every change of the games, sessions, creatures or settings repaints the widget – if there is one. */
        @OptIn(FlowPreview::class)
        fun watch(c: AppContainer) {
            if (ids(c.app).isEmpty() || !watching.compareAndSet(false, true)) return
            c.scope.launch { combine(c.settings.settings, c.dao.games(), c.dao.plays(), c.dao.pets()) { _, _, _, _ -> }.debounce(600).collect { runCatching { refresh(c) } } }
        }

        suspend fun refresh(c: AppContainer) = withContext(Dispatchers.IO) {
            val ctx = c.app; val ids = ids(ctx)
            if (ids.isEmpty()) return@withContext
            val m = AppWidgetManager.getInstance(ctx)
            for (id in ids) {
                val o = m.getAppWidgetOptions(id)
                // upright: the least width goes with the most height
                val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).takeIf { it > 0 } ?: 320
                val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).takeIf { it > 0 } ?: 160
                m.updateAppWidget(id, views(c, w, h))
            }
        }

        /** The widget's views at [w]×[h] dp. */
        suspend fun views(c: AppContainer, w: Int, h: Int): RemoteViews {
            val ctx = c.app; val s = c.settings.now(); val plays = c.dao.playList(); val pets = c.dao.petList(); val today = c.clock()
            val note = Note.of(s, c.dao.gameList(), plays, today)
            val leader = Engine.team(pets).firstOrNull { it.slot == 0 } ?: pets.firstOrNull { it.hatched > 0 }
            val wide = w >= WIDE && h < w * .8f; val tall = !wide && h >= TALL
            val v = RemoteViews(ctx.packageName, if (wide) R.layout.widget_tavern else R.layout.widget_tavern_small)
            // three pixels a dp at most: the launcher takes only so much picture
            val k = ctx.resources.displayMetrics.density.coerceAtMost(if (w > 420) 2f else 3f)
            v.setImageViewBitmap(R.id.room, WidgetArt.room(ctx, (w * k).toInt().coerceIn(200, 1300), (h * k).toInt().coerceIn(200, 1300), k, s, leader, poseNow(s, plays, today), Sky.of(s), wide, if (tall) 72 else 54))
            v.setContentDescription(R.id.room, leader?.name ?: ctx.getString(R.string.app_name))
            v.setTextViewText(R.id.label, note.label.uppercase())
            v.setTextViewText(R.id.title, note.title)
            v.setTextViewText(R.id.line, note.line)
            v.setViewVisibility(R.id.line, if (note.line.isEmpty()) View.GONE else View.VISIBLE)
            v.setViewVisibility(R.id.clock, if (note.live) View.VISIBLE else View.GONE)
            if (note.live) v.setChronometer(R.id.clock, SystemClock.elapsedRealtime() - s.live.played(System.currentTimeMillis()), null, !note.paused)
            if (!wide) v.setViewVisibility(R.id.label, if (tall) View.VISIBLE else View.GONE)
            else {
                val low = h < LOW
                v.setInt(R.id.title, "setMaxLines", if (low) 1 else 2)
                v.setTextViewText(R.id.total, note.total)
                v.setViewVisibility(R.id.total, if (low || note.total.isEmpty()) View.GONE else View.VISIBLE)
                v.setTextViewText(R.id.play, if (note.live) tr("К сессии", "Open") else tr("Играть", "Play"))
                v.setViewVisibility(R.id.play, if (low) View.GONE else View.VISIBLE)
                if (note.game != null && w >= COVER) { v.setImageViewBitmap(R.id.cover, WidgetArt.cover(ctx, note.game)); v.setViewVisibility(R.id.cover, View.VISIBLE) }
                else v.setViewVisibility(R.id.cover, View.GONE)
            }
            v.setOnClickPendingIntent(R.id.root, open(ctx, ""))
            v.setOnClickPendingIntent(R.id.note, open(ctx, if (note.live) "live" else "play:${note.game?.id ?: 0}"))
            return v
        }

        private const val WIDE = 230; private const val TALL = 220; private const val COVER = 290; private const val LOW = 135

        private fun open(ctx: Context, what: String) = PendingIntent.getActivity(ctx, 100 + if (what.isEmpty()) 0 else 1, Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("go", what), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}
