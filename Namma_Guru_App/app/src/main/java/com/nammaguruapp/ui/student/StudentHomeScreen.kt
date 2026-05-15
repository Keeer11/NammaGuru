package com.nammaguruapp.ui.student

import android.app.Application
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
import com.nammaguruapp.data.model.UserRole
import com.nammaguruapp.ui.components.GuruCard
import com.nammaguruapp.ui.components.SkillChipRow
import com.nammaguruapp.util.Constants
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    currentUser: User,
    onGuruClick: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    var selectedSkill by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val tutorsFlow: Flow<List<User>> = remember(selectedSkill) {
        if (selectedSkill != null) {
            db.userDao().getTutorsBySkill(UserRole.TUTOR, selectedSkill!!)
        } else {
            db.userDao().getUsersByRole(UserRole.TUTOR)
        }
    }
    val tutors by tutorsFlow.collectAsState(initial = emptyList())

    val filteredTutors = remember(tutors, searchQuery) {
        if (searchQuery.isBlank()) tutors
        else tutors.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.village.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text("Namaste, ${currentUser.name.split(" ").first()}! \uD83D\uDE4F",
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Find a Guru near you", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name or village...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }

            // Skill filter chips
            item {
                Text("Filter by Skill", style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
                    fontWeight = FontWeight.SemiBold)
                SkillChipRow(
                    skills = Constants.ALL_SKILLS,
                    selectedSkill = selectedSkill,
                    onSkillSelected = { selectedSkill = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Results header
            item {
                Text(
                    "${filteredTutors.size} Guru${if (filteredTutors.size != 1) "s" else ""} found",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // Guru cards
            items(filteredTutors, key = { it.id }) { guru ->
                GuruCard(user = guru, onClick = { onGuruClick(guru.id) })
            }

            if (filteredTutors.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SearchOff, contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No gurus found", style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}
