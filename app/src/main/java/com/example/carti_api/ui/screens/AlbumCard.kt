package com.example.carti_api.ui.screens

import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import com.example.carti_api.data.AlbumDTO
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AlbumCard(album: AlbumDTO, onEdit : () -> Unit, onDelete : () -> Unit) {
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(Modifier.height(4.dp)) {
            Text(album.album_name, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text("")
        }
    }
}