package com.example.unitrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.UniTrackColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    totalTasks: Int,
    doneTasks: Int,
    simulateError: Boolean,
    onSimulateErrorChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val inProgressTasks = totalTasks - doneTasks

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UniTrackColors.Background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Профиль",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Normal,
                    color = UniTrackColors.TextPrimary
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, UniTrackColors.Outline)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(UniTrackColors.PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "АХ",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Medium,
                                color = UniTrackColors.TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.size(16.dp))
                        Column {
                            Text(
                                text = "Александр Хандорин",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = UniTrackColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Группа РИ-430947",
                                style = MaterialTheme.typography.bodyMedium,
                                color = UniTrackColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = UniTrackColors.Divider)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "Всего задач", value = totalTasks.toString())
                        StatItem(label = "Сдано", value = doneTasks.toString())
                        StatItem(label = "В работе", value = inProgressTasks.toString())
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Настройки демо",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = UniTrackColors.Primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, UniTrackColors.Outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Имитировать ошибку сети",
                            style = MaterialTheme.typography.bodyLarge,
                            color = UniTrackColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Для показа состояния ошибки",
                            style = MaterialTheme.typography.bodySmall,
                            color = UniTrackColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Switch(
                        checked = simulateError,
                        onCheckedChange = onSimulateErrorChange,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = UniTrackColors.Primary,
                            checkedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFE7E0EC),
                            uncheckedBorderColor = Color(0xFF79747E),
                            uncheckedThumbColor = Color(0xFF79747E)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = UniTrackColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = UniTrackColors.TextPrimary
        )
    }
}