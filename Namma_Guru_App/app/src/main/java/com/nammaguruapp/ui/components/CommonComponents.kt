package com.nammaguruapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nammaguruapp.data.model.User
import com.nammaguruapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillChipRow(
    skills: List<String>,
    selectedSkill: String?,
    onSkillSelected: (String?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        item {
            FilterChip(
                selected = selectedSkill == null,
                onClick = { onSkillSelected(null) },
                label = { Text("All") },
                leadingIcon = if (selectedSkill == null) {{ Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(18.dp)) }} else null
            )
        }
        items(skills) { skill ->
            FilterChip(
                selected = selectedSkill == skill,
                onClick = { onSkillSelected(if (selectedSkill == skill) null else skill) },
                label = { Text(skill) },
                leadingIcon = if (selectedSkill == skill) {{ Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(18.dp)) }} else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = getChipColor(skill),
                    selectedLabelColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

@Composable
fun getChipColor(skill: String): Color {
    return when {
        skill in listOf("Math", "Physics") -> ChipMath
        skill in listOf("Science", "Chemistry", "Biology") -> ChipScience
        skill in listOf("Kannada", "Hindi", "English", "Languages") -> ChipLanguage
        skill in listOf("Art", "Woodwork") -> ChipArt
        skill in listOf("Music", "Singing", "Bhajans") -> ChipMusic
        skill in listOf("Carpentry") -> ChipCarpentry
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuruCard(
    user: User,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Surface(
                modifier = Modifier.size(60.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = user.name.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = user.village,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    user.skills.split(",").take(3).forEach { skill ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(skill.trim(), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(24.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "View",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(text = title, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}
