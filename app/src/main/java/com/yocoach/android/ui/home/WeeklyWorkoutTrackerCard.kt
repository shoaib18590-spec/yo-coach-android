package com.yocoach.android.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import com.yocoach.android.domain.training.WeeklyWorkoutDayStatus
import com.yocoach.android.domain.training.WorkoutDayActivity
import com.yocoach.android.domain.training.WeeklyWorkoutTracker
import com.yocoach.android.ui.theme.YoCoachStatusColors
import java.time.LocalDate

@Composable
fun WeeklyWorkoutTrackerCard(
    today: LocalDate,
    weekStart: LocalDate,
    sessions: List<WorkoutSessionEntity>,
    plannedDates: Set<LocalDate>,
    targetSessions: Int?,
    onTogglePlan: (LocalDate) -> Unit
) {
    val weekDates = (0L..6L).map { weekStart.plusDays(it) }
    val plannedThisWeek = plannedDates.intersect(weekDates.toSet())
    val activities = sessions.map { WorkoutDayActivity(it.localDate, it.status) }
    val completedSessions = sessions.count { it.status == "COMPLETED" }
    val completedPlannedDays = plannedThisWeek.count { date ->
        sessions.any { it.localDate == date.toString() && it.status == "COMPLETED" }
    }
    val progress = WeeklyWorkoutTracker.completionPercent(
        completedSessions = completedSessions,
        targetSessions = targetSessions,
        plannedDayCount = plannedThisWeek.size,
        completedPlannedDays = completedPlannedDays
    )
    val progressLabel = when {
        targetSessions != null && targetSessions in 1..14 ->
            "$completedSessions of $targetSessions workouts completed"
        plannedThisWeek.isNotEmpty() ->
            "$completedPlannedDays of ${plannedThisWeek.size} planned days completed"
        else -> "Set a weekly target in Profile or tap days to plan your workouts."
    }

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Weekly workout checklist", style = MaterialTheme.typography.titleMedium)
                progress?.let { WeeklyProgressRing(progressPercent = it) }
            }
            Text(
                "Tap a day to plan or unplan a workout. Past planned days without a completed session are marked as missed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                weekDates.forEach { date ->
                    val status = WeeklyWorkoutTracker.status(date, activities, plannedThisWeek, today)
                    val color = statusColor(status)
                    val textColor = when (status) {
                        WeeklyWorkoutDayStatus.REST -> MaterialTheme.colorScheme.onSurfaceVariant
                        WeeklyWorkoutDayStatus.INCOMPLETE -> YoCoachStatusColors.onStatus
                        else -> YoCoachStatusColors.onStatus
                    }
                    Column(
                        modifier = Modifier.width(48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            date.dayOfWeek.name.take(3),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onTogglePlan(date) }
                                .semantics {
                                    contentDescription = "${date.dayOfWeek.name.lowercase()}, ${date.dayOfMonth}, ${status.name.lowercase()}. Tap to toggle planned workout."
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).background(color),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(date.dayOfMonth.toString(), color = textColor, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
            if (progress != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(progressLabel, style = MaterialTheme.typography.bodySmall)
                    Text("$progress%", style = MaterialTheme.typography.labelMedium)
                }
                val progressColor = ProgressRingColor.colorFor(progress)
                LinearProgressIndicator(
                    progress = progress / 100f,
                    modifier = Modifier.fillMaxWidth(),
                    color = progressColor,
                    trackColor = progressColor.copy(alpha = 0.18f)
                )
            } else {
                Text(progressLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(YoCoachStatusColors.success, "Done")
                    LegendItem(YoCoachStatusColors.warning, "Incomplete")
                    LegendItem(YoCoachStatusColors.danger, "Missed")
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(YoCoachStatusColors.info, "Planned")
                    LegendItem(MaterialTheme.colorScheme.surfaceVariant, "Rest")
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun statusColor(status: WeeklyWorkoutDayStatus): Color = when (status) {
    WeeklyWorkoutDayStatus.COMPLETED -> YoCoachStatusColors.success
    WeeklyWorkoutDayStatus.INCOMPLETE -> YoCoachStatusColors.warning
    WeeklyWorkoutDayStatus.MISSED -> YoCoachStatusColors.danger
    WeeklyWorkoutDayStatus.PLANNED -> YoCoachStatusColors.info
    WeeklyWorkoutDayStatus.REST -> MaterialTheme.colorScheme.surfaceVariant
}


@Composable
private fun WeeklyProgressRing(progressPercent: Int) {
    val progress = progressPercent.coerceIn(0, 100)
    val progressColor = ProgressRingColor.colorFor(progress)
    Box(
        modifier = Modifier
            .size(76.dp)
            .semantics { contentDescription = "Weekly consistency $progress percent" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(76.dp)) {
            val strokeWidth = 7.dp.toPx()
            drawArc(
                color = progressColor.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            if (progress > 0) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress / 100f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
            }
        }
        Text("$progress%", style = MaterialTheme.typography.titleMedium, color = progressColor)
    }
}
