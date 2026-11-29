package com.example.carti_api.ui.screens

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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.carti_api.data.AlbumDTO
import com.example.carti_api.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.compose.foundation.lazy.items


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevelopersScreen() {
    val api = RetrofitClient.api

    var albums by remember { mutableStateOf(listOf<AlbumDTO>()) }
    var loading by remember { mutableStateOf(true) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<AlbumDTO?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showSuccess(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }
    fun showError(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun loadAlbums() {
        loading = true
        try {
            api.getAlbums().enqueue(object : Callback<List<AlbumDTO>> {
                override fun onResponse(call: Call<List<AlbumDTO>>, response: Response<List<AlbumDTO>>) {
                    albums = response.body()?.sortedBy { it.id } ?: emptyList()
                    loading = false
                    showSuccess("Albums cargadas")
                }
                override fun onFailure(call: Call<List<AlbumDTO>>, t: Throwable) {
                    loading = false
                    showError("Error al cargar Albums")
                }
            })
        } catch (e: Exception) {
            loading = false
            showError("Excepción: ${e.message}")
        }
    }

    LaunchedEffect(Unit) { loadAlbums() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Albums") },
                actions = {
                    IconButton(
                        onClick = { loadAlbums() })
                    {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showForm = true }) {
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
                LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    items(albums) { alb ->
                        AlbumCard (
                            alb,
                            onEdit = { editing = alb; showForm = true },
                            onDelete = {
                                try {
                                    api.deleteAlbum(alb.id).enqueue(object : Callback<Map<String, String>> {
                                        override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                                            albums = albums.filter { it.id != alb.id }
                                            showSuccess("Eliminada correctamente")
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
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            if (showForm) {
                AlbumFormDialog (
                    initial = editing,
                    onDismiss = { showForm = false },
                    onSaved = { saved ->
                        val exists = albums.any { it.id == saved.id }
                        albums = if (exists) albums.map { if (it.id == saved.id) saved else it } else (albums + saved).sortedBy { it.id }
                        showForm = false
                        showSuccess(if (exists) "Actualizado correctamente" else "Creado correctamente")
                    }
                )
            }
        }
    }
}
