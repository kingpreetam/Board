package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DiagramType
import com.example.data.model.SubjectId
import com.example.ui.theme.EnglishRose
import com.example.ui.theme.HindiPlum
import com.example.ui.theme.KannadaGold
import com.example.ui.theme.MathBlue
import com.example.ui.theme.ScienceTeal
import com.example.ui.theme.SocialTerracotta
import com.example.util.ExternalIntents

fun SubjectId.accentColor(): Color = when (this) {
    SubjectId.MATHEMATICS -> MathBlue
    SubjectId.SCIENCE -> ScienceTeal
    SubjectId.SOCIAL_SCIENCE -> SocialTerracotta
    SubjectId.ENGLISH -> EnglishRose
    SubjectId.KANNADA -> KannadaGold
    SubjectId.HINDI -> HindiPlum
}

fun SubjectId.icon(): ImageVector = when (this) {
    SubjectId.MATHEMATICS -> Icons.Filled.Calculate
    SubjectId.SCIENCE -> Icons.Filled.Science
    SubjectId.SOCIAL_SCIENCE -> Icons.Filled.Public
    SubjectId.ENGLISH -> Icons.AutoMirrored.Filled.MenuBook
    SubjectId.KANNADA -> Icons.Filled.Translate
    SubjectId.HINDI -> Icons.Outlined.AutoStories
}

@Composable
fun OfflineStatusBanner(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = !isOnline, modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("offline_status_banner"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = "Offline mode",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Offline Study Mode Active",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "All chapters, MCQs, revision notes, bookmarks & progress work offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.clickable(onClick = onActionClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = actionLabel,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InstagramDeveloperCard(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val context = LocalContext.current
    val instaGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF405DE6),
            Color(0xFF833AB4),
            Color(0xFFD6249F),
            Color(0xFFFD5949)
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("instagram_developer_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(if (compact) 14.dp else 18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_instagram_logo),
                    contentDescription = "Instagram logo",
                    modifier = Modifier
                        .size(if (compact) 46.dp else 54.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Follow on Instagram",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = ExternalIntents.INSTAGRAM_HANDLE,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFD6249F),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Created by ${ExternalIntents.DEVELOPER_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(instaGradient)
                    .clickable { ExternalIntents.openDeveloperInstagram(context) }
                    .testTag("instagram_follow_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Open ${ExternalIntents.INSTAGRAM_HANDLE} on Instagram",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Instagram profile",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MarksBadge(marks: Int, modifier: Modifier = Modifier) {
    val bgColor = when (marks) {
        1 -> Color(0xFF0F766E)
        2 -> Color(0xFF1D4ED8)
        3 -> Color(0xFFB45309)
        else -> Color(0xFF9333EA)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, bgColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = "$marks ${if (marks == 1) "Mark" else "Marks"}",
            style = MaterialTheme.typography.labelSmall,
            color = bgColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(actionText)
                }
            }
        }
    }
}

@Composable
fun ExamDiagramCanvas(
    diagramType: DiagramType,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val subtleColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(14.dp)
    ) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 5f, cap = StrokeCap.Round)

        when (diagramType) {
            DiagramType.OHMS_LAW_CIRCUIT -> {
                val left = w * 0.12f
                val right = w * 0.88f
                val top = h * 0.25f
                val bottom = h * 0.80f
                drawRect(
                    color = lineColor,
                    topLeft = Offset(left, top),
                    size = Size(right - left, bottom - top),
                    style = stroke
                )
                // Resistor zig-zag at top center
                val rStart = w * 0.36f
                val rEnd = w * 0.64f
                val zig = Path().apply {
                    moveTo(rStart, top)
                    val steps = 6
                    val dx = (rEnd - rStart) / steps
                    for (i in 1..steps) {
                        val yOff = if (i % 2 == 1) -14f else 14f
                        lineTo(rStart + dx * (i - 0.5f), top + yOff)
                    }
                    lineTo(rEnd, top)
                }
                drawPath(zig, accentColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                // Voltmeter parallel loop above resistor
                drawLine(tertiaryColor, Offset(rStart, top), Offset(rStart, top - 34f), 4f)
                drawLine(tertiaryColor, Offset(rEnd, top), Offset(rEnd, top - 34f), 4f)
                drawLine(tertiaryColor, Offset(rStart, top - 34f), Offset(rEnd, top - 34f), 4f)
                drawCircle(tertiaryColor, radius = 16f, center = Offset(w * 0.5f, top - 34f))
                // Ammeter on right vertical wire
                drawCircle(accentColor, radius = 18f, center = Offset(right, (top + bottom) / 2f))
                // Battery plates at bottom
                drawLine(lineColor, Offset(w * 0.46f, bottom - 18f), Offset(w * 0.46f, bottom + 18f), 7f)
                drawLine(accentColor, Offset(w * 0.54f, bottom - 10f), Offset(w * 0.54f, bottom + 10f), 10f)
            }

            DiagramType.CONCAVE_MIRROR_RAY -> {
                val axisY = h * 0.55f
                // Principal axis
                drawLine(subtleColor, Offset(w * 0.05f, axisY), Offset(w * 0.92f, axisY), 3f)
                // Concave mirror arc on right
                drawArc(
                    color = lineColor,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(w * 0.68f, h * 0.12f),
                    size = Size(w * 0.22f, h * 0.86f),
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
                val poleX = w * 0.90f
                val fX = w * 0.68f
                val cX = w * 0.46f
                val objX = w * 0.22f
                val objTopY = h * 0.20f
                // Points C and F
                drawCircle(lineColor, 6f, Offset(cX, axisY))
                drawCircle(lineColor, 6f, Offset(fX, axisY))
                // Object arrow AB
                drawLine(tertiaryColor, Offset(objX, axisY), Offset(objX, objTopY), 7f)
                // Parallel ray -> Mirror -> through Focus F
                drawLine(accentColor, Offset(objX, objTopY), Offset(poleX - 10f, objTopY), 4f)
                drawLine(accentColor, Offset(poleX - 10f, objTopY), Offset(w * 0.48f, h * 0.88f), 4f)
                // Ray through C
                drawLine(lineColor, Offset(objX, objTopY), Offset(poleX - 18f, h * 0.80f), 4f)
                // Inverted diminished image between C and F
                drawLine(Color(0xFFC81E1E), Offset(w * 0.56f, axisY), Offset(w * 0.56f, axisY + 34f), 7f)
            }

            DiagramType.TRIG_RIGHT_TRIANGLE -> {
                val pA = Offset(w * 0.20f, h * 0.82f)
                val pB = Offset(w * 0.78f, h * 0.82f)
                val pC = Offset(w * 0.78f, h * 0.18f)
                val tri = Path().apply {
                    moveTo(pA.x, pA.y)
                    lineTo(pB.x, pB.y)
                    lineTo(pC.x, pC.y)
                    close()
                }
                drawPath(tri, lineColor.copy(alpha = 0.10f))
                drawPath(tri, lineColor, style = stroke)
                // 90 degree marker
                drawRect(
                    color = accentColor,
                    topLeft = Offset(pB.x - 22f, pB.y - 22f),
                    size = Size(22f, 22f),
                    style = Stroke(width = 4f)
                )
                // Acute angle theta arc
                drawArc(
                    color = tertiaryColor,
                    startAngle = -35f,
                    sweepAngle = 35f,
                    useCenter = false,
                    topLeft = Offset(pA.x - 40f, pA.y - 40f),
                    size = Size(80f, 80f),
                    style = Stroke(width = 5f)
                )
            }

            DiagramType.CIRCLE_TANGENT_THEOREM -> {
                val center = Offset(w * 0.36f, h * 0.5f)
                val radius = h * 0.36f
                val extP = Offset(w * 0.86f, h * 0.5f)
                drawCircle(lineColor.copy(alpha = 0.08f), radius, center)
                drawCircle(lineColor, radius, center, style = stroke)
                val qPt = Offset(center.x + radius * 0.45f, center.y - radius * 0.89f)
                val rPt = Offset(center.x + radius * 0.45f, center.y + radius * 0.89f)
                // Tangents PQ and PR
                drawLine(accentColor, extP, qPt, 6f)
                drawLine(accentColor, extP, rPt, 6f)
                // Radii OQ, OR and center line OP
                drawLine(tertiaryColor, center, qPt, 4f)
                drawLine(tertiaryColor, center, rPt, 4f)
                drawLine(subtleColor, center, extP, 3f)
                drawCircle(lineColor, 6f, center)
                drawCircle(accentColor, 6f, extP)
            }

            DiagramType.HUMAN_HEART_FLOW -> {
                // Top: Lungs box
                drawRoundRect(
                    color = tertiaryColor.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.34f, h * 0.06f),
                    size = Size(w * 0.32f, h * 0.22f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                )
                // Center: 4-chamber heart grid
                val heartLeft = w * 0.32f
                val heartTop = h * 0.37f
                val heartW = w * 0.36f
                val heartH = h * 0.28f
                drawRect(Color(0xFF3B82F6).copy(alpha = 0.22f), Offset(heartLeft, heartTop), Size(heartW / 2f, heartH))
                drawRect(Color(0xFFEF4444).copy(alpha = 0.22f), Offset(heartLeft + heartW / 2f, heartTop), Size(heartW / 2f, heartH))
                drawRect(lineColor, Offset(heartLeft, heartTop), Size(heartW, heartH), style = Stroke(4f))
                drawLine(lineColor, Offset(heartLeft + heartW / 2f, heartTop), Offset(heartLeft + heartW / 2f, heartTop + heartH), 4f)
                drawLine(lineColor, Offset(heartLeft, heartTop + heartH / 2f), Offset(heartLeft + heartW, heartTop + heartH / 2f), 4f)
                // Bottom: Body organs box
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.34f, h * 0.74f),
                    size = Size(w * 0.32f, h * 0.20f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                )
                // Pulmonary & systemic connecting loops
                drawLine(Color(0xFF2563EB), Offset(w * 0.34f, h * 0.17f), Offset(w * 0.18f, h * 0.17f), 5f)
                drawLine(Color(0xFF2563EB), Offset(w * 0.18f, h * 0.17f), Offset(w * 0.18f, h * 0.84f), 5f)
                drawLine(Color(0xFF2563EB), Offset(w * 0.18f, h * 0.84f), Offset(w * 0.34f, h * 0.84f), 5f)
                drawLine(Color(0xFFDC2626), Offset(w * 0.66f, h * 0.17f), Offset(w * 0.82f, h * 0.17f), 5f)
                drawLine(Color(0xFFDC2626), Offset(w * 0.82f, h * 0.17f), Offset(w * 0.82f, h * 0.84f), 5f)
                drawLine(Color(0xFFDC2626), Offset(w * 0.82f, h * 0.84f), Offset(w * 0.66f, h * 0.84f), 5f)
            }

            DiagramType.PH_SCALE_BAR -> {
                val phColors = listOf(
                    Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFF59E0B),
                    Color(0xFFFACC15), Color(0xFF84CC16), Color(0xFF22C55E),
                    Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF3B82F6),
                    Color(0xFF4F46E5), Color(0xFF7C3AED)
                )
                val segW = (w * 0.90f) / phColors.size
                val startX = w * 0.05f
                phColors.forEachIndexed { idx, color ->
                    drawRect(
                        color = color,
                        topLeft = Offset(startX + idx * segW, h * 0.30f),
                        size = Size(segW - 3f, h * 0.40f)
                    )
                }
                // Neutral center indicator
                val midX = startX + 5.5f * segW
                drawLine(lineColor, Offset(midX, h * 0.15f), Offset(midX, h * 0.85f), 5f)
            }
        }
    }
}
