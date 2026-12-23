package li.auna.librewellbeing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import li.auna.librewellbeing.domain.repository.CollectionController
import li.auna.librewellbeing.ui.app.LibreWellbeingApp
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val collection: CollectionController by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LibreWellbeingApp() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) { collection.onAppVisible() }
        }
    }
}
