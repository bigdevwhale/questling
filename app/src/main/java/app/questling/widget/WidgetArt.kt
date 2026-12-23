package app.questling.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.graphics.ColorUtils
import app.questling.data.Game
import app.questling.data.Media
import app.questling.data.Pet
import app.questling.data.Settings
import app.questling.domain.Genres
import app.questling.domain.Kinds
import app.questling.domain.Stage
import app.questling.domain.stage
import app.questling.ui.art.Art
import app.questling.ui.art.Pose
import app.questling.ui.art.Sky
import app.questling.ui.art.drawNight
import app.questling.ui.art.drawRoom
import app.questling.ui.art.frameOf
import app.questling.ui.art.shinyMatrix

/** The widget's pictures: the room with the leader in it, and the game's cover. */
object WidgetArt {
    /**
     * The room cropped to [w]×[h], furnished, with the leader large in front: at the left when a note hangs at the right
     * ([wide]), else in the middle above the note, [note] dp high. [k] pixels a dp.
     */
    fun room(ctx: Context, w: Int, h: Int, k: Float, s: Settings, leader: Pet?, pose: Pose, sky: Sky, wide: Boolean, note: Int = 0): Bitmap {
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(out)
        c.clipPath(Path().apply { addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), 22 * k, 22 * k, Path.Direction.CW) })
        // the whole room covers the widget; what doesn't fit goes off the top, and off both sides
        val rh = maxOf(h.toFloat(), w / 1.5f); val rw = rh * 1.5f
        val x = if (wide) 0f else (w - rw) / 2; val y = h - rh
        val r = RectF(x, y, x + rw, y + rh)
        drawRoom(ctx, c, r, s, sky, .3f)
        drawNight(c, r, sky, .5f)
        if (leader != null) {
            // clear of the note: in the left part of the room, or standing on the note's top edge
            if (wide) pet(ctx, c, leader, pose, w * .215f, h * .95f, minOf(h * .74f, w * .37f))
            else { val foot = h - note * k; pet(ctx, c, leader, pose, w / 2f, foot, minOf(foot * .9f, w * .8f, 190 * k)) }
        }
        return out
    }

    private fun pet(ctx: Context, c: Canvas, p: Pet, pose: Pose, cx: Float, foot: Float, size: Float) {
        val st = p.stage()
        val img = (if (st == Stage.EGG) Art.egg(ctx, p.species) else Art.pet(ctx, p.species, frameOf(st, pose)))?.asAndroidBitmap() ?: return
        val f = size * (if (st == Stage.EGG || st == Stage.BABY) .74f else if (st == Stage.TEEN) .86f else 1f) / maxOf(img.width, img.height)
        val w = img.width * f; val h = img.height * f
        c.drawOval(RectF(cx - w * .36f, foot - h * .05f, cx + w * .36f, foot + h * .04f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44000000 })
        c.drawBitmap(img, null, RectF(cx - w / 2, foot - h, cx + w / 2, foot), Paint(Paint.FILTER_BITMAP_FLAG).apply { if (p.shiny && st != Stage.EGG) colorFilter = ColorMatrixColorFilter(shinyMatrix()) })
    }

    /** The cover as on the shelf: the picture cropped to fill, or a box in the genre's colour with the title's first letters. */
    fun cover(ctx: Context, g: Game): Bitmap {
        val w = 180; val h = 240; val r = RectF(0f, 0f, w.toFloat(), h.toFloat())
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(out)
        c.clipPath(Path().apply { addRoundRect(r, 22f, 22f, Path.Direction.CW) })
        val img = Media.coverBitmap(ctx, g.cover)
        if (img != null) {
            val s = maxOf(w / img.width.toFloat(), h / img.height.toFloat()); val sw = (w / s).toInt(); val sh = (h / s).toInt()
            val x = (img.width - sw) / 2; val y = (img.height - sh) / 2
            c.drawBitmap(img, Rect(x, y, x + sw, y + sh), r, Paint(Paint.FILTER_BITMAP_FLAG))
            return out
        }
        val col = (Genres.of(g.genreList.firstOrNull())?.color ?: Kinds.color(g.kind)).toInt()
        c.drawRect(r, Paint().apply { shader = LinearGradient(0f, 0f, r.right, r.bottom, ColorUtils.blendARGB(col, -1, .12f), ColorUtils.blendARGB(col, 0xFF000000.toInt(), .28f), Shader.TileMode.CLAMP) })
        val letters = g.title.split(' ', '-', ':').filter { it.isNotBlank() }.take(3).joinToString("") { it.first().uppercase() }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = -1; textAlign = Paint.Align.CENTER; textSize = 64f; typeface = Typeface.DEFAULT_BOLD }
        c.drawText(letters, w / 2f, h / 2f - (p.ascent() + p.descent()) / 2, p)
        return out
    }
}
