package com.example.carti_api.ui.screens
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.carti_api.data.AlbumDTO
import com.example.carti_api.data.SongDTO
import com.example.carti_api.network.RetrofitClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen() {
    val api = RetrofitClient.api

    var songs by remember { mutableStateOf(listOf<SongDTO>()) }
    var albums by remember { mutableStateOf(listOf<AlbumDTO>()) }
    var loading by remember { mutableStateOf(true) }
    var showForm by remember { mutableStateOf(false) }
    var editingsSong by remember { mutableStateOf<SongDTO?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showSuccess(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }
    fun showError(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun loadGames() {
        loading = true
        try {
            api.getSongs().enqueue(object : Callback<List<SongDTO>> {
                override fun onResponse(call: Call<List<SongDTO>>, response: Response<List<SongDTO>>) {
                    songs = response.body()?.sortedBy { it.id } ?: emptyList()
                    loading = false
                    showSuccess("Juegos cargados")
                }
                override fun onFailure(call: Call<List<SongDTO>>, t: Throwable) {
                    loading = false
                    showError("Error al cargar juegos")
                }
            })
        } catch (e: Exception) {
            loading = false
            showError("Excepción: ${e.message}")
        }
    }

    fun loadDevelopers() {
        try {
            api.getAlbums().enqueue(object : Callback<List<AlbumDTO>> {
                override fun onResponse(call: Call<List<AlbumDTO>>, response: Response<List<AlbumDTO>>) {
                    albums = response.body() ?: emptyList()
                }
                override fun onFailure(call: Call<List<AlbumDTO>>, t: Throwable) { /* noop */ }
            })
        } catch (_: Exception) {}
    }

    LaunchedEffect(Unit) {
        loadDevelopers()
        loadGames()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Juegos") },
                actions = {
                    IconButton(onClick = { loadGames() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editingsSong = null; showForm = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    items(songs) { song ->
                        SongCard (
                            song = song,
                            onEdit = { editingsSong = song; showForm = true },
                            onDelete = {
                                try {
                                    api.deleteSong(song.id).enqueue(object : Callback<Map<String, String>> {
                                        override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                                            songs = songs.filter { it.id != song.id }
                                            showSuccess("Eliminado correctamente")
                                        }
                                        override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                                            showError("Error al eliminar")
                                        }
                                    })
                                } catch (e: Exception) {
                                    showError("Excepción: ${e.message}")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            if (showForm) {
                SongFormDialog (
                    albums = albums,
                    initial = editingsSong,
                    onDismiss = { showForm = false },
                    onSaved = { saved ->
                        val exists = songs.any { it.id == saved.id }
                        songs = if (exists) songs.map { if (it.id == saved.id) saved else it } else (songs + saved).sortedBy { it.id }
                        showForm = false
                        showSuccess(if (exists) "Actualizado correctamente" else "Creado correctamente")
                    }
                )
            }
        }
    }
}
