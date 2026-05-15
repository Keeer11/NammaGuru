package com.nammaguruapp.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.nammaguruapp.data.model.UserRole
import com.nammaguruapp.ui.components.StatCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(currentUser: User, onLogout: () -> Unit) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val scope = rememberCoroutineScope()
    var tutorCount by remember { mutableStateOf(0) }
    var studentCount by remember { mutableStateOf(0) }
    var sessionCount by remember { mutableStateOf(0) }
    var appreciationCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        tutorCount = db.userDao().countByRole(UserRole.TUTOR)
        studentCount = db.userDao().countByRole(UserRole.STUDENT)
        sessionCount = db.classDao().countSessions()
        appreciationCount = db.appreciationDao().countAppreciations()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Dashboard", fontWeight = FontWeight.Bold)
                        Text("Welcome, ${currentUser.name}", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                actions = { IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Logout") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text("Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Gurus", "$tutorCount",
                    icon = { Icon(Icons.Default.School, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f))
                StatCard("Students", "$studentCount",
                    icon = { Icon(Icons.Default.People, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.secondary) },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Classes", "$sessionCount",
                    icon = { Icon(Icons.Default.CalendarMonth, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.tertiary) },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f))
                StatCard("Thanks", "$appreciationCount",
                    icon = { Icon(Icons.Default.Favorite, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.error) },
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(24.dp))
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Platform: Namma Guru", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Connecting retired professionals with students for community mentorship.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Spacer(Modifier.height(8.dp))
                    Text("Impact Goals:", fontWeight = FontWeight.SemiBold)
                    Text("• Quality Education - Supplementing school learning", style = MaterialTheme.typography.bodySmall)
                    Text("• Active Aging - Meaningful contribution by retirees", style = MaterialTheme.typography.bodySmall)
                    Text("• Knowledge Society - Gyaan-Daan culture", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
