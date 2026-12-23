package app.questling

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import app.questling.data.Live
import app.questling.data.DemoSeed
import app.questling.domain.Lang
import app.questling.widget.TavernWidget
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** The widget at its sizes, and its picture for the launcher's list. Not a test: `-Prender --tests '*RenderWidget*'`, into build/art/widget. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h800dp-xxhdpi", application = android.app.Application::class)
class RenderWidget {
    @Test fun render() = runBlocking {
        val out = File(System.getProperty("render.out") ?: "build/art", "widget").apply { mkdirs() }
        val ctx = RuntimeEnvironment.getApplication(); val c = AppContainer(ctx); Lang.ru = true
        DemoSeed.seedIfEmpty(c)
        suspend fun shot(name: String, w: Int, h: Int) {
            val k = ctx.resources.displayMetrics.density
            val v = TavernWidget.views(c, w, h).apply(ctx, FrameLayout(ctx))
            val pw = (w * k).toInt(); val ph = (h * k).toInt()
            v.measure(View.MeasureSpec.makeMeasureSpec(pw, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(ph, View.MeasureSpec.EXACTLY)); v.layout(0, 0, pw, ph)
            val b = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888); v.draw(Canvas(b))
            File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        shot("4x2", 340, 170); shot("4x2low", 330, 112); shot("3x2", 250, 170); shot("2x2", 160, 170); shot("2x2low", 150, 110); shot("4x4", 340, 360)
        shot("2x3", 160, 260); shot("preview-ru", 330, 170); Lang.ru = false; shot("preview", 330, 170)
        Lang.ru = true; val g = c.dao.gameList().first { it.title.length > 18 }
        c.settings.update { it.copy(live = Live(start = System.currentTimeMillis() - 47 * 60_000L, gameId = g.id)) }; shot("live", 340, 170); shot("live2x2", 160, 170)
    }
}
