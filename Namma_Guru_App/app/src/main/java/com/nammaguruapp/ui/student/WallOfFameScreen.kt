package com.nammaguruapp.ui.student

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
import com.nammaguruapp.data.model.Appreciation
import com.nammaguruapp.data.model.User
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallOfFameScreen(currentUser: User) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val appreciations by db.appreciationDao().getAllAppreciations().collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var tutors by remember { mutableStateOf<List<User>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val tutorFlow = db.userDao().getUsersByRole(com.nammaguruapp.data.model.UserRole.TUTOR)
    val tutorList by tutorFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Wall of Fame \uD83C\uDFC6", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Default.Favorite, null) },
                text = { Text("Thank a Guru") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (appreciations.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Text("Be the first to thank a Guru! \uD83D\uDE4F", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            items(appreciations) { a ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                Box(contentAlignment = Alignment.Center) { Text(a.studentName.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(a.studentName, fontWeight = FontWeight.SemiBold)
                                Text("to ${a.tutorName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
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

        if (showDialog) {
            var selectedTutor by remember { mutableStateOf<User?>(null) }
            var message by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Thank a Guru \uD83D\uDE4F") },
                text = {
                    Column {
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                            OutlinedTextField(value = selectedTutor?.name ?: "", onValueChange = {}, readOnly = true,
                                label = { Text("Select Guru") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp))
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                tutorList.forEach { t ->
                                    DropdownMenuItem(text = { Text(t.name) }, onClick = { selectedTutor = t; expanded = false })
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = message, onValueChange = { message = it },
                            label = { Text("Your message") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp), minLines = 3)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        selectedTutor?.let { t ->
                            scope.launch {
                                db.appreciationDao().insert(Appreciation(
                                    studentId = currentUser.id, studentName = currentUser.name,
                                    tutorId = t.id, tutorName = t.name, message = message))
                                showDialog = false
                            }
                        }
                    }, enabled = selectedTutor != null && message.isNotBlank()) { Text("Post") }
                },
                dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
            )
        }
    }
}
