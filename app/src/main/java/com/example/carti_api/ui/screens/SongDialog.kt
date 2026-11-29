package com.example.carti_api.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.carti_api.data.AlbumDTO
import com.example.carti_api.data.SongDTO
import com.example.carti_api.data.SongRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.carti_api.network.RetrofitClient


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongFormDialog(
    albums: List<AlbumDTO>,
    initial: SongDTO?,
    onDismiss: () -> Unit,
    onSaved: (SongDTO) -> Unit
) {
    val api = RetrofitClient.api
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var duration by remember { mutableStateOf(initial?.duration?.toString() ?: "") }
    var lyrics by remember { mutableStateOf(initial?.lyrics ?: "") }
    var selectedAlbum by remember {
        mutableStateOf<AlbumDTO?>(
            initial?.album ?: albums.firstOrNull()
        )
    }
    var expandedAlb by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium, shadowElevation = 8.dp) {
            Column(modifier = Modifier.padding(16.dp).widthIn(min = 300.dp)) {
                Text(
                    text = if (initial == null) "Crear Cancion" else "Editar Cancion",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Título") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { it.isDigit() } },
                    label = { Text("Duracion") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { duration = it },
                    label = { Text("Letras") })
                Spacer(Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expandedAlb,
                    onExpandedChange = { expandedAlb = !expandedAlb }) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedAlbum?.album_name ?: "Seleccionar Album",
                        onValueChange = {},
                        label = { Text("Albums") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAlb) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAlb,
                        onDismissRequest = { expandedAlb = false }) {
                        albums.forEach { alb ->
                            DropdownMenuItem(text = { Text(alb.album_name) }, onClick = {
                                selectedAlbum = alb
                                expandedAlb = false
                            })
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cancelar",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Cancelar")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        if (name.isBlank() || selectedAlbum == null) return@Button
                        saving = true
                        val body = SongRequest(
                            name = name,
                            duration = duration.toIntOrNull() ?: 0,
                            lyrics = lyrics,
                            album_id = selectedAlbum!!.id
                        )

                        if (initial == null) {
                            api.createSong(body).enqueue(object : Callback<SongDTO> {
                                override fun onResponse(
                                    call: Call<SongDTO>,
                                    response: Response<SongDTO>
                                ) {
                                    response.body()?.let { onSaved(it) }
                                    saving = false
                                }

                                override fun onFailure(call: Call<SongDTO>, t: Throwable) {
                                    saving = false
                                }
                            })
                        } else {
                            api.updateSong(initial.id, body).enqueue(object : Callback<SongDTO> {
                                override fun onResponse(
                                    call: Call<SongDTO>,
                                    response: Response<SongDTO>
                                ) {
                                    response.body()?.let { onSaved(it) }
                                    saving = false
                                }

                                override fun onFailure(call: Call<SongDTO>, t: Throwable) {
                                    saving = false
                                }
                            })
                        }
                    }) {
                        if (saving) CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        else {
                            Icon(
                                Icons.Default.Done,
                                contentDescription = "Guardar",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}