package com.linksi.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linksi.app.data.repository.LinkRepository
import com.linksi.app.domain.model.Link
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class BrokenLinksState(
    val scanning: Boolean = false,
    val checked: Int = 0,
    val total: Int = 0,
    val unsure: Int = 0,
    val broken: List<Pair<Link, String>> = emptyList(),
    val offline: Boolean = false
)

private enum class LinkHealth { OK, NOT_FOUND, NO_SITE, UNSURE }

@HiltViewModel
class BrokenLinksViewModel @Inject constructor(
    private val repository: LinkRepository
) : ViewModel() {
    private val _state = MutableStateFlow(BrokenLinksState())
    val state = _state.asStateFlow()

    private val client = OkHttpClient.Builder()
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    fun scan() {
        if (_state.value.scanning) return
        _state.value = BrokenLinksState(scanning = true)
        viewModelScope.launch {
            // Without internet every site would look broken, so test that first
            if (health("https://www.google.com/generate_204") != LinkHealth.OK) {
                _state.value = BrokenLinksState(offline = true)
                return@launch
            }
            // true = leave out links inside locked folders
            val links = repository.getAllLinks(true).first()
            _state.update { it.copy(total = links.size) }
            val limit = Semaphore(5)
            coroutineScope {
                links.map { link ->
                    async {
                        val result = limit.withPermit { health(link.url) }
                        _state.update {
                            val reason = when (result) {
                                LinkHealth.NOT_FOUND -> "Page not found"
                                LinkHealth.NO_SITE -> "Website not found"
                                else -> null
                            }
                            it.copy(
                                checked = it.checked + 1,
                                unsure = it.unsure + if (result == LinkHealth.UNSURE) 1 else 0,
                                broken = if (reason != null) it.broken + (link to reason) else it.broken
                            )
                        }
                    }
                }.awaitAll()
            }
            _state.update { it.copy(scanning = false) }
        }
    }

    private suspend fun health(url: String): LinkHealth = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Android) Linksi")
                .build()
            client.newCall(request).execute().use { response ->
                when {
                    response.code == 404 || response.code == 410 -> LinkHealth.NOT_FOUND
                    response.isSuccessful -> LinkHealth.OK
                    else -> LinkHealth.UNSURE
                }
            }
        } catch (e: UnknownHostException) {
            LinkHealth.NO_SITE
        } catch (e: Exception) {
            LinkHealth.UNSURE
        }
    }

    fun moveToTrash(link: Link) {
        viewModelScope.launch {
            repository.moveToBin(link.id)
            _state.update { s -> s.copy(broken = s.broken.filterNot { it.first.id == link.id }) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrokenLinksScreen(
    onBack: () -> Unit,
    viewModel: BrokenLinksViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Broken link checker") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back") }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.scan() },
                    enabled = !state.scanning,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (state.scanning) "Checking..." else "Check my links") }

                if (state.scanning) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text("${state.checked} of ${state.total} checked")
                } else if (state.offline) {
                    Text("No internet. Connect and try again.")
                } else if (state.checked > 0) {
                    Text("${state.broken.size} broken, ${state.unsure} could not be checked")
                }
                Text(
                    "Links in locked folders are skipped. Open a link before deleting it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(Modifier.fillMaxSize()) {
                items(state.broken, key = { it.first.id }) { (link, reason) ->
                    ListItem(
                        headlineContent = {
                            Text(link.title.ifBlank { link.url }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        },
                        supportingContent = {
                            Text("$reason\n${link.url}", maxLines = 3, overflow = TextOverflow.Ellipsis)
                        },
                        trailingContent = {
                            IconButton(onClick = { viewModel.moveToTrash(link) }) {
                                Icon(Icons.Outlined.Delete, "Move to trash")
                            }
                        },
                        modifier = Modifier.clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                            }
                        }
                    )
                }
            }
        }
    }
}
