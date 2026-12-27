package ai.opencode.feature.media

import ai.opencode.core.dependencies.DependencyKey
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import java.io.OutputStream
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Android 7–9: ask for a single writable document instead of access to shared storage. */
class SaveDocumentClient {
    class Cancelled : Exception()

    private var launch: ((Intent) -> Unit)? = null
    private var pending: CompletableDeferred<Uri?>? = null

    fun register(launcher: (Intent) -> Unit): () -> Unit {
        launch = launcher
        return { if (launch === launcher) launch = null }
    }

    fun complete(uri: Uri?) {
        val result = pending
        pending = null
        result?.complete(uri)
    }

    suspend fun save(resolver: ContentResolver, name: String, mime: String, write: (OutputStream) -> Unit) {
        val uri = withContext(Dispatchers.Main.immediate) {
            check(pending == null)
            val launcher = checkNotNull(launch)
            val result = CompletableDeferred<Uri?>()
            pending = result
            try {
                launcher(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(mime).putExtra(Intent.EXTRA_TITLE, name))
            } catch (error: Exception) {
                pending = null
                throw error
            }
            result.await() ?: throw Cancelled()
        }
        withContext(Dispatchers.IO) {
            check(uri.scheme == ContentResolver.SCHEME_CONTENT)
            checkNotNull(resolver.openOutputStream(uri, "wt")).use(write)
        }
    }

    companion object Key : DependencyKey<SaveDocumentClient> {
        override val liveValue by lazy { SaveDocumentClient() }
        override val testValue get() = SaveDocumentClient()
    }
}
