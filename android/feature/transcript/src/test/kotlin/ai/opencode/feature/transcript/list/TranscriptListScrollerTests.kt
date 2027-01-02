package ai.opencode.feature.transcript.list

import ai.opencode.feature.transcript.selection.TranscriptReplySelection
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TranscriptListScrollerTests {
    private val working = TranscriptItemID.Working.key
    private val reply = TranscriptItemID.Message("reply").key
    private val older = TranscriptItemID.Message("older").key

    /** Newest first, as the reversed list has them. */
    private val keys = listOf(working, reply, older)

    @Test
    fun aTallReplyGrowsBelowTheReaderWhileWorkingIsOnScreen() {
        assertReplyStaysPut(startHeight = 900)
    }

    @Test
    fun aReplyWhoseTopIsOnScreenGrowsBelowTheReader() {
        assertReplyStaysPut(startHeight = 300)
    }

    @Test
    fun aThoughtExpandedWhileBrowsingGrowsBelowTheReader() {
        assertReplyStaysPut(startHeight = 300, toggled = true)
    }

    private fun assertReplyStaysPut(startHeight: Int, toggled: Boolean = false) {
        var replyHeight by mutableIntStateOf(startHeight)
        var scope: CoroutineScope? = null
        var listScroller: TranscriptListScroller? = null
        val state = LazyListState()
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val view = ComposeView(activity)
        activity.setContentView(view)
        view.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val listScope = rememberCoroutineScope()
                scope = listScope
                val scroller = remember { TranscriptListScroller(state, listScope, TranscriptReplySelection()).also { it.keys = { keys } } }
                listScroller = scroller
                LazyColumn(
                    state = state,
                    reverseLayout = true,
                    modifier = Modifier.size(300.dp, 400.dp).onGloballyPositioned { scroller.onListPositioned(restoring = false) },
                ) {
                    items(keys, key = { it }) { key ->
                        val height = when (key) {
                            working -> 40
                            reply -> replyHeight
                            else -> 1000
                        }
                        Box(Modifier.fillMaxWidth().height(height.dp))
                    }
                }
            }
        }
        drawFrames(view)
        val drag = scope!!.launch {
            state.scroll {
                scrollBy(20f)
                awaitCancellation()
            }
        }
        drawFrames(view)
        drag.cancel()
        drawFrames(view)
        assertEquals("the reader scrolled up a little", 20, state.firstVisibleItemScrollOffset)
        assertEquals("Working is still on screen", working, state.layoutInfo.visibleItemsInfo.first().key)

        val before = top(state, reply)
        if (toggled) {
            // The row has settled, but `toggleEnded` hasn't come yet.
            listScroller!!.rowToggled(reply)
            drawFrames(view)
        }
        for (step in 1..3) {
            replyHeight += 50
            drawFrames(view)
            assertEquals(replyHeight, state.layoutInfo.visibleItemsInfo.first { it.key == reply }.size)
            assertEquals("the reply's top after growth $step", before, top(state, reply))
        }
    }

    /** Robolectric doesn't draw by itself, and Compose lays out changed rows when it draws. */
    private fun drawFrames(view: View) {
        val canvas = Canvas(Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888))
        Snapshot.sendApplyNotifications()
        repeat(5) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
            view.draw(canvas)
        }
    }

    private fun top(state: LazyListState, key: String): Int {
        val row = state.layoutInfo.visibleItemsInfo.first { it.key == key }
        return state.layoutInfo.viewportSize.height - row.offset - row.size
    }
}
