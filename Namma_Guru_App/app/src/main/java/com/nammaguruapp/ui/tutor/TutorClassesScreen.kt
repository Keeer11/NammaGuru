package com.nammaguruapp.ui.tutor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nammaguruapp.NammaGuruApplication
import com.nammaguruapp.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorClassesScreen(currentUser: User) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val sessions by db.classDao().getSessionsByTutor(currentUser.id).collectAsState(initial = emptyList())

    Scaffold(topBar = { TopAppBar(title = { Text("My Classes", fontWeight = FontWeight.Bold) }) }) { padding ->
        if (sessions.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EventBusy, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    Text("No classes scheduled", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sessions, key = { it.id }) { s ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(s.subject, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Row { Icon(Icons.Default.CalendarToday, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("${s.date} • ${s.time}") }
                            Spacer(Modifier.height(4.dp))
                            Row { Icon(Icons.Default.LocationOn, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary); Spacer(Modifier.width(6.dp)); Text(s.location, color = MaterialTheme.colorScheme.secondary) }
                        }
                    }
                }
            }
        }
    }
}
