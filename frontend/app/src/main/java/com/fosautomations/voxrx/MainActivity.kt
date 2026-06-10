package com.fosautomations.voxrx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.fosautomations.voxrx.ui.theme.FrontendTheme
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SearchResult(val medicine_name: String, val search_score: Double)

@Serializable
data class SearchResponse(val results: List<SearchResult>)

class MainActivity : ComponentActivity() {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            FrontendTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    SearchScreen(client, modifier = Modifier.padding(innerPadding))
//                }
//            }
            Text("hello")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        client.close()
    }
}

@Composable
fun SearchScreen(client: HttpClient, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SearchResult>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var hasSearched by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val popularMedicines = listOf(
        "Dolo 650",
        "Pan 40",
        "Azithromycin 500",
        "Cetirizine",
        "Limcee",
        "Shelcal",
        "Augmentin",
        "Crocin",
        "Calpol",
        "Montek LC"
    )

    var recentMedicines by remember {
        mutableStateOf(
            listOf<String>()
        )
    }

    val focusRequester = remember {
        FocusRequester()
    }

    // Use 10.0.2.2 to reach host machine from Android emulator (not 127.0.0.1)
    val baseURL = "http://10.0.2.2:8000"

    fun performSearch(searchQuery: String) {
//        if (searchQuery !in recentMedicines) {
//            recentMedicines =
//                listOf(searchQuery) + recentMedicines
//
//            if (recentMedicines.size > 5) {
//                recentMedicines = recentMedicines.take(5)
//            }
//        }

        if (searchQuery.isBlank()) {
            results = emptyList()
            errorMessage = null
            hasSearched = false
            return
        }
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            hasSearched = true
            try {
                val response: SearchResponse = client.get("$baseURL/search") {
                    url { parameters.append("q", searchQuery) }
                }.body()
                results = response.results

                errorMessage = "Found ${results.size} results"
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Could not connect to server. Make sure the backend is running."
                results = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    fun addRecentMedicine(medicine_name: String) {

        recentMedicines =
            listOf(medicine_name) +
                    recentMedicines.filter {
                        it != medicine_name
                    }

        recentMedicines = recentMedicines.take(5)
    }

    LaunchedEffect(Unit) {
        delay(100)
        focusRequester.requestFocus()
    }
    // Auto-search as user types (debounced)
//    LaunchedEffect(query) {
//       if (query.isBlank() || results.isEmpty()) {
//            results = emptyList()
//            errorMessage = null
//            hasSearched = false
//            return@LaunchedEffect
//        }
//        delay(300)
//        performSearch(query)
//    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            placeholder = { Text("Search medicines...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = { performSearch(query) }
            )
        )

        Button(
            onClick = {
                performSearch(query)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Search")
        }

        Text(
            text = "Query=$query Results=${results.size}",
            modifier = Modifier.padding(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
                }
            }
            errorMessage != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = errorMessage!!,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            results.isEmpty() && hasSearched -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Text(
                        text = "No medicines found for \"$query\"",
                        modifier = Modifier.padding(top = 32.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {

                    if (query.isBlank() || results.isEmpty()) {

                        item {
                            Text(
                                text = "Recent Medicines",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        items(recentMedicines) { medicine ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    query = medicine
                                }
                            ) {
                                Text(
                                    text = medicine,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        item {
                            Text(
                                text = "Popular Medicines",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        items(popularMedicines) { medicine ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    query = medicine
                                }
                            ) {
                                Text(
                                    text = medicine,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                    } else {

                        items(results) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    addRecentMedicine(item.medicine_name)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = item.medicine_name,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
