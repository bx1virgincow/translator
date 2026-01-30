import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.translator.feature.translator.data.repository.TranslationRepository
import com.example.translator.feature.translator.factory.TranslationViewModelFactory
import com.example.translator.feature.translator.viewmodel.TranslationViewModel
import com.google.mlkit.nl.translate.TranslateLanguage

@Composable
fun TranslationScreen() {
    val context = LocalContext.current

    // Create database, dao, and repository
    val database = remember {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "translations_db"
        ).build()
    }

    val dao = remember { database.translationDao() }
    val repository = remember { TranslationRepository(dao) }

    // Create ViewModel using factory
    val viewModel: TranslationViewModel = viewModel(
        factory = TranslationViewModelFactory(repository)
    )

    var text by remember { mutableStateOf("") }
    val result by viewModel.translation.collectAsState()
    val history by viewModel.history.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Enter text") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.translateText(
                    text,
                    TranslateLanguage.ENGLISH,
                    TranslateLanguage.SPANISH
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Translate EN -> ES")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Result: $result", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(24.dp))
        Text("History", style = MaterialTheme.typography.titleMedium)

        LazyColumn {
            items(history) { item ->
                Text("${item.original} -> ${item.translated} :: ${item.id}")
            }
        }
    }
}