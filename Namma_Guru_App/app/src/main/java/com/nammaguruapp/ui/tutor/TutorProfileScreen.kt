package com.nammaguruapp.ui.tutor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorProfileScreen(currentUser: User, onLogout: () -> Unit) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(currentUser.name) }
    var email by remember { mutableStateOf(currentUser.email) }
    var phone by remember { mutableStateOf(currentUser.phone) }
    var village by remember { mutableStateOf(currentUser.village) }
    var skills by remember { mutableStateOf(currentUser.skills) }
    var freeHours by remember { mutableStateOf(currentUser.freeHours) }
    var bio by remember { mutableStateOf(currentUser.bio) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                actions = {
                    if (editing) {
                        TextButton(onClick = {
                            scope.launch {
                                db.userDao().update(currentUser.copy(
                                    name = name, 
                                    email = email,
                                    phone = phone, 
                                    village = village, 
                                    skills = skills, 
                                    freeHours = freeHours, 
                                    bio = bio
                                ))
                                editing = false
                            }
                        }) { Text("Save") }
                    } else {
                        IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, "Edit") }
                    }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Logout") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(Modifier.size(100.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Text(currentUser.name.take(1).uppercase(), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(16.dp))

            if (editing) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(village, { village = it }, label = { Text("Village") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(skills, { skills = it }, label = { Text("Skills (comma-separated)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(freeHours, { freeHours = it }, label = { Text("Free Hours") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), minLines = 3)
            } else {
                Text(currentUser.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                ProfileInfoCard("Email", email.ifBlank { "Not set" }, Icons.Default.Email)
                Spacer(Modifier.height(12.dp))
                ProfileInfoCard("About", bio.ifBlank { "No bio yet" }, Icons.Default.Info)
                Spacer(Modifier.height(12.dp))
                ProfileInfoCard("Skills", skills.ifBlank { "No skills listed" }, Icons.Default.AutoAwesome)
                Spacer(Modifier.height(12.dp))
                ProfileInfoCard("Available Hours", freeHours.ifBlank { "Not set" }, Icons.Default.Schedule)
                Spacer(Modifier.height(12.dp))
                ProfileInfoCard("Village", village.ifBlank { "Not set" }, Icons.Default.LocationOn)
                Spacer(Modifier.height(12.dp))
                ProfileInfoCard("Phone", phone.ifBlank { "Not set" }, Icons.Default.Phone)
            }
        }
    }
}

@Composable
fun ProfileInfoCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
