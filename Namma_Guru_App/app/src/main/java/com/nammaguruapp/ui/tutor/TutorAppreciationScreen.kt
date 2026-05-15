package com.nammaguruapp.ui.tutor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorAppreciationScreen(currentUser: User) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val appreciations by db.appreciationDao().getAppreciationsForTutor(currentUser.id).collectAsState(initial = emptyList())

    Scaffold(topBar = { TopAppBar(title = { Text("My Appreciation \uD83C\uDFC6", fontWeight = FontWeight.Bold) }) }) { padding ->
        if (appreciations.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EmojiEvents, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    Text("No appreciations yet", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(appreciations) { a ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                    Box(contentAlignment = Alignment.Center) { Text(a.studentName.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) }
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(a.studentName, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(a.message, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            Text(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(a.timestamp)),
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}
