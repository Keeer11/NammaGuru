package com.nammaguruapp.ui.admin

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
import com.nammaguruapp.data.model.UserRole
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen() {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val allUsers by db.userDao().getAllUsers().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var filterRole by remember { mutableStateOf<UserRole?>(null) }

    val filtered = remember(allUsers, filterRole) {
        if (filterRole == null) allUsers else allUsers.filter { it.role == filterRole }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("User Management", fontWeight = FontWeight.Bold) }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(filterRole == null, { filterRole = null }, label = { Text("All") })
                    FilterChip(filterRole == UserRole.TUTOR, { filterRole = if (filterRole == UserRole.TUTOR) null else UserRole.TUTOR }, label = { Text("Tutors") })
                    FilterChip(filterRole == UserRole.STUDENT, { filterRole = if (filterRole == UserRole.STUDENT) null else UserRole.STUDENT }, label = { Text("Students") })
                    FilterChip(filterRole == UserRole.ADMIN, { filterRole = if (filterRole == UserRole.ADMIN) null else UserRole.ADMIN }, label = { Text("Admins") })
                }
                Spacer(Modifier.height(8.dp))
                Text("${filtered.size} users", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            items(filtered, key = { it.id }) { user ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(48.dp), shape = CircleShape, color = when (user.role) {
                            UserRole.TUTOR -> MaterialTheme.colorScheme.primaryContainer
                            UserRole.STUDENT -> MaterialTheme.colorScheme.secondaryContainer
                            UserRole.ADMIN -> MaterialTheme.colorScheme.tertiaryContainer
                        }) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(user.name.take(1).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(user.name, fontWeight = FontWeight.SemiBold)
                            Text("@${user.username} • ${user.role.name}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            if (user.village.isNotBlank()) Text(user.village, style = MaterialTheme.typography.bodySmall)
                        }
                        if (user.role != UserRole.ADMIN) {
                            IconButton(onClick = { scope.launch { db.userDao().delete(user) } }) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
