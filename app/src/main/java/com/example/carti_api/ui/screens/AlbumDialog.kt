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
import com.example.carti_api.data.AlbumRequest
import com.example.carti_api.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun AlbumFormDialog(
    initial: AlbumDTO?,
    onDismiss: () -> Unit,
    onSaved: (AlbumDTO) -> Unit
) {
    val api = RetrofitClient.api
    var album_name by remember { mutableStateOf(initial?.album_name ?: "") }
    var release_date by remember { mutableStateOf(initial?.release_date ?: "") }
    var longText by remember {
        mutableStateOf(if (initial == null || initial.long == 0) "" else initial.long.toString())
    }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var saving by remember { mutableStateOf(false) }

    val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(16.dp).widthIn(min = 300.dp)) {
                Text(if (initial == null) "Crear un album" else "Editar album")
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(album_name, { album_name = it }, label = { Text("Nombre del album") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(release_date, { release_date = it }, label = { Text("Fecha de lanzamiento (YYYY-MM-DD)") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(longText, { longText = it }, label = { Text("Duracion album") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(description, { description = it }, label = { Text("Descripcion") }, singleLine = true)
                Spacer(Modifier.height(16.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cancelar", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cancelar")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        val trimmedDate = release_date.trim()
                        if (album_name.isBlank() || !dateRegex.matches(trimmedDate)) return@Button
                        val parsedLong = longText.trim().toIntOrNull() ?: 0
                        saving = true
                        val body = AlbumRequest(
                            album_name = album_name.trim(),
                            release_date = trimmedDate,
                            long = parsedLong,
                            description = description.takeIf { it.isNotBlank() }
                        )

                        if (initial == null) {
                            api.createAlbum(body).enqueue(object : Callback<AlbumDTO> {
                                override fun onResponse(call: Call<AlbumDTO>, response: Response<AlbumDTO>) {
                                    response.body()?.let(onSaved)
                                    saving = false
                                }
                                override fun onFailure(call: Call<AlbumDTO>, t: Throwable) {
                                    t.printStackTrace()
                                    saving = false
                                }
                            })
                        } else {
                            api.updateAlbum(initial.id, body).enqueue(object : Callback<AlbumDTO> {
                                override fun onResponse(call: Call<AlbumDTO>, response: Response<AlbumDTO>) {
                                    response.body()?.let(onSaved)
                                    saving = false
                                }
                                override fun onFailure(call: Call<AlbumDTO>, t: Throwable) {
                                    t.printStackTrace()
                                    saving = false
                                }
                            })
                        }
                    }) {
                        if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else {
                            Icon(Icons.Default.Done, contentDescription = "Guardar", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}