package id.my.byhilwa.preelovamoments

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import id.my.byhilwa.preelovamoments.ui.AppRoot
import id.my.byhilwa.preelovamoments.ui.theme.PreelovaTheme
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("preelova_settings", MODE_PRIVATE)
        setContent {
            PreelovaTheme {
                val vm: MemoryViewModel = viewModel(
                    factory = MemoryViewModel.factory(application, prefs)
                )
                AppRoot(viewModel = vm)
            }
        }
    }
}
