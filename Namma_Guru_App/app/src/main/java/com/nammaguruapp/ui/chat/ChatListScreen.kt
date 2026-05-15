package com.nammaguruapp.ui.chat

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nammaguruapp.NammaGuruApplication
import com.nammaguruapp.data.model.ChatMessage
import com.nammaguruapp.data.model.User
import com.nammaguruapp.data.model.UserRole
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ChatPartner(val user: User, val lastMessage: ChatMessage?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(currentUser: User, onChatClick: (Long) -> Unit) {
    val context = LocalContext.current
    val db = (context.applicationContext as NammaGuruApplication).database
    var partners by remember { mutableStateOf<List<ChatPartner>>(emptyList()) }
    val scope = rememberCoroutineScope()

    // Also show all available chat targets
    val targetRole = if (currentUser.role == UserRole.STUDENT) UserRole.TUTOR else UserRole.STUDENT
    val availableUsers by db.userDao().getUsersByRole(targetRole).collectAsState(initial = emptyList())

    LaunchedEffect(currentUser, availableUsers) {
        val ids = db.chatDao().getChatPartnerIds(currentUser.id)
        val list = mutableListOf<ChatPartner>()
        for (id in ids) {
            val user = db.userDao().getUserById(id)
            val last = db.chatDao().getLastMessage(currentUser.id, id)
            if (user != null) list.add(ChatPartner(user, last))
        }
        // Add users with no existing chat
        availableUsers.forEach { u ->
            if (list.none { it.user.id == u.id }) {
                list.add(ChatPartner(u, null))
            }
        }
        partners = list.sortedByDescending { it.lastMessage?.timestamp ?: 0 }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Messages", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        if (partners.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ChatBubbleOutline, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    Text("No conversations yet", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(partners) { cp ->
                    Card(
                        onClick = { onChatClick(cp.user.id) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(Modifier.size(52.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(cp.user.name.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cp.user.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    cp.lastMessage?.message ?: "Start a conversation",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            cp.lastMessage?.let {
                                Text(
                                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(it.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
