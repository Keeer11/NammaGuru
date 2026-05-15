package com.nammaguruapp.ui.admin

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
import com.nammaguruapp.data.model.ClassSession
import com.nammaguruapp.data.model.User
import com.nammaguruapp.data.model.UserRole
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassManagementScreen() {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val sessions by db.classDao().getAllSessions().collectAsState(initial = emptyList())
    val tutors by db.userDao().getUsersByRole(UserRole.TUTOR).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Class Management", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Add") }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sessions, key = { it.id }) { s ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.title, fontWeight = FontWeight.Bold)
                            Text("${s.subject} • ${s.tutorName}", style = MaterialTheme.typography.bodySmall)
                            Text("${s.date} ${s.time}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(s.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = { scope.launch { db.classDao().delete(s) } }) {
                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (showAdd) {
            var title by remember { mutableStateOf("") }
            var subject by remember { mutableStateOf("") }
            var date by remember { mutableStateOf("") }
            var time by remember { mutableStateOf("") }
            var location by remember { mutableStateOf("Samudaya Bhavana") }
            var desc by remember { mutableStateOf("") }
            var selectedTutor by remember { mutableStateOf<User?>(null) }
            var expanded by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Add Class Session") },
                text = {
                    Column {
                        OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        ExposedDropdownMenuBox(expanded, { expanded = it }) {
                            OutlinedTextField(selectedTutor?.name ?: "", {}, readOnly = true, label = { Text("Tutor") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp))
                            ExposedDropdownMenu(expanded, { expanded = false }) {
                                tutors.forEach { t -> DropdownMenuItem(text = { Text(t.name) }, onClick = { selectedTutor = t; expanded = false }) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(time, { time = it }, label = { Text("Time") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 2)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        selectedTutor?.let { t ->
                            scope.launch {
                                db.classDao().insert(ClassSession(title = title, subject = subject, tutorId = t.id, tutorName = t.name, date = date, time = time, location = location, description = desc))
                                showAdd = false
                            }
                        }
                    }, enabled = title.isNotBlank() && selectedTutor != null) { Text("Add") }
                },
                dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
            )
        }
    }
}
