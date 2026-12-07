import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.chessmind.shared.ApiKeyStore
import com.chessmind.shared.ChessMindApp
import kotlinx.browser.document

private class BrowserPreviewKeyStore : ApiKeyStore {
    override val secureStorageAvailable: Boolean = false
    override fun get(name: String): String? = null
    override fun put(name: String, value: String) = Unit
    override fun remove(name: String) = Unit
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(document.body!!) {
        ChessMindApp(store = BrowserPreviewKeyStore(), browserPreview = true)
    }
}
