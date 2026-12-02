package com.rev0nix.civictrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.model.CivicIssue
import com.rev0nix.civictrack.model.formatIssueId
import com.rev0nix.civictrack.theme.LokifyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ChatMsg(
    val isUser: Boolean,
    val text: String,
    val showReportButton: Boolean = false,
    val timestamp: String = "Just now"
)

private data class QuickPrompt(val text: String, val icon: ImageVector)

private val QUICK_PROMPTS = listOf(
    QuickPrompt("How do pothole complaints get resolved?", Icons.Default.DirectionsCar),
    QuickPrompt("Report a broken streetlight in my area", Icons.Default.Lightbulb),
    QuickPrompt("How is garbage clearance prioritized?", Icons.Default.Delete),
    QuickPrompt("Municipal resolution timelines (SLA)", Icons.Default.Schedule),
    QuickPrompt("How do I track my submitted issues?", Icons.Default.VerifiedUser),
    QuickPrompt("ಕನ್ನಡದಲ್ಲಿ ಮಾಹಿತಿ ನೀಡಿ (Help in Kannada)", Icons.AutoMirrored.Filled.Help)
)

@Composable
fun LokAiScreen(
    issues: List<CivicIssue>,
    currentUserEmail: String,
    currentDeviceId: String,
    currentLocality: String,
    onOpenReport: () -> Unit
) {
    val colors = LokifyTheme.colors
    val messages = remember {
        mutableStateListOf(
            ChatMsg(
                isUser = false,
                text = "Hey, I am Lok! 👋 Welcome to your municipal assistant in Lokify. Ask me anything about filing complaints, live neighborhood stats, resolution timelines, or tracking your civic issues."
            )
        )
    }
    var input by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun generateReply(query: String): Pair<String, Boolean> {
        val q = query.lowercase()
        val myIssues = issues.filter {
            it.deviceId == currentDeviceId ||
                it.userEmail.equals(currentUserEmail, ignoreCase = true)
        }
        val openTotal = issues.count { it.status == "Open" || it.status == "Submitted" }
        val activeTotal = issues.count { it.status == "In Progress" }
        val resolvedTotal = issues.count { it.status == "Resolved" }

        return when {
            q.contains("track") || q.contains("status") || q.contains("my issues") || q.contains("ಸ್ಥಿತಿ") -> {
                if (myIssues.isEmpty()) {
                    "You currently have 0 submitted reports linked to this account/device.\n\nOnce you submit a report, you can track its live progress under Profile → My Reports through:\n1. Reported\n2. Acknowledged\n3. In Progress\n4. Resolved" to true
                } else {
                    val latest = myIssues.first()
                    "You have ${myIssues.size} report(s) in Lokify.\n\nLatest report: ${formatIssueId(latest.id)} — \"${latest.title}\" (Status: ${latest.status}).\n\nOpen Profile → My Reports anytime to view full timelines." to false
                }
            }
            q.contains("summary") || q.contains("feed") || q.contains("area") || q.contains("count") -> {
                "Live summary for $currentLocality:\n• Total reports: ${issues.size}\n• Open: $openTotal\n• In Progress: $activeTotal\n• Resolved: $resolvedTotal" to (issues.isEmpty())
            }
            q.contains("pothole") || q.contains("road") || q.contains("ಗುಂಡಿ") || q.contains("ರಸ್ತೆ") ->
                "Road and pothole hazards are marked as high priority in Lokify. The ward engineering team aims for on-site inspection within 24 hours and cold-mix patch filling within 48 hours.\n\n💡 Tip: Include a photo with clear road landmarks when reporting to accelerate dispatch!" to true
            q.contains("light") || q.contains("streetlight") || q.contains("ದೀಪ") ->
                "Streetlight faults are routed to the ward electrical division. Standard turnaround is 48–72 hours.\n\nWhen reporting, note the nearest pole number or landmark to help the repair team locate the fixture quickly." to true
            q.contains("garbage") || q.contains("waste") || q.contains("trash") || q.contains("ಕಸ") ->
                "Garbage accumulation complaints are dispatched directly to the solid waste management (SWM) supervisor. Routine pickups occur within 24–48 hours." to true
            q.contains("water") || q.contains("drain") || q.contains("sewage") || q.contains("ಚರಂಡಿ") || q.contains("ನೀರು") ->
                "Water supply leaks and underground drainage blocks are forwarded immediately to the municipal water supply and sewerage board. Burst pipes receive emergency same-day dispatch." to true
            q.contains("kannada") || q.contains("ಕನ್ನಡ") ->
                "ನಮಸ್ಕಾರ! ನಾನು \"ಲೋಕ್\" (Lok). ಲೋಕಿಫೈ (Lokify) ಆ್ಯಪ್‌ನಲ್ಲಿ ನಿಮ್ಮ ವಾರ್ಡ್‌ನ ಎಲ್ಲಾ ರೀತಿಯ ಸಮಸ್ಯೆಗಳನ್ನು (ರಸ್ತೆ ಗುಂಡಿ, ಬೀದಿ ದೀಪ, ಕಸ, ಒಳಚರಂಡಿ) ಸುಲಭವಾಗಿ ವರದಿ ಮಾಡಬಹುದು.\n\nಹೊಸ ಸಮಸ್ಯೆಯನ್ನು ದಾಖಲಿಸಲು ಕೆಳಗಿನ \"+\" ಬಟನ್ ಒತ್ತಿ, ಫೋಟೋ ಮತ್ತು ಲೊಕೇಶನ್ ಸೇರಿಸಿ ಕಳುಹಿಸಿ!" to true
            q.contains("timeline") || q.contains("sla") || q.contains("time") || q.contains("ಸಮಯ") ->
                "Standard municipal resolution benchmarks:\n• Potholes & Road Hazards: 24–48 Hours\n• Solid Waste & Garbage: 24–48 Hours\n• Non-functional Streetlights: 48–72 Hours\n• Drainage Clearance: 48–96 Hours\n\nYou will receive updates whenever your report status changes!" to false
            else ->
                "Hey! I am Lok. There are currently ${issues.size} report(s) tracked in $currentLocality ($openTotal open, $activeTotal active, $resolvedTotal fixed).\n\nAsk me about resolution timelines, reporting categories, or your report status!" to true
        }
    }

    fun sendQuery(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || isTyping) return
        messages.add(ChatMsg(isUser = true, text = clean))
        input = ""
        isTyping = true
        scope.launch {
            delay(350)
            val (replyText, showBtn) = generateReply(clean)
            isTyping = false
            messages.add(ChatMsg(isUser = false, text = replyText, showReportButton = showBtn))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgMain)
            .imePadding()
    ) {
        Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colors.success)
                                .border(2.dp, colors.cardBg, CircleShape)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Lok Assistant", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.lightLavender,
                                border = BorderStroke(1.dp, colors.lavenderBorder)
                            ) {
                                Text(
                                    "AI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text("Online · Civic Guide", fontSize = 10.sp, color = colors.secondaryText)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.bgSecondary,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            messages.clear()
                            messages.add(
                                ChatMsg(
                                    isUser = false,
                                    text = "Hey, I am Lok! 👋 Conversation reset. How can I help you today?"
                                )
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(12.dp))
                        Text("Reset", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.secondaryText)
                    }
                }
            }
        }
        HorizontalDivider(color = colors.border)

        Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.primary, modifier = Modifier.size(12.dp))
                    Text("Quick queries:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = colors.secondaryText)
                }
                for (q in QUICK_PROMPTS) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.bgMain,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { sendQuery(q.text) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(q.icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(12.dp))
                            Text(q.text, fontSize = 11.sp, color = colors.primaryText)
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = colors.border)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!msg.isUser) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.cardBg)
                                .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = colors.primary, modifier = Modifier.size(15.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    Column(
                        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start,
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = if (msg.isUser) 18.dp else 4.dp,
                                topEnd = if (msg.isUser) 4.dp else 18.dp,
                                bottomStart = 18.dp,
                                bottomEnd = 18.dp
                            ),
                            color = if (msg.isUser) colors.primary else colors.cardBg,
                            border = if (msg.isUser) null else BorderStroke(1.dp, colors.border)
                        ) {
                            Column(modifier = Modifier.padding(13.dp)) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = if (msg.isUser) Color.White else colors.primaryText
                                )
                                if (msg.showReportButton) {
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = onOpenReport,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                                        contentPadding = PaddingValues(vertical = 8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Report an Issue", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(msg.timestamp, fontSize = 10.sp, color = colors.secondaryText)
                    }

                    if (msg.isUser) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            if (isTyping) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = colors.primary, modifier = Modifier.size(13.dp))
                            Text("Lok is typing...", fontSize = 11.sp, color = colors.secondaryText)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = colors.border)
        Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask a question or request assistance...", fontSize = 12.sp, color = colors.secondaryText) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.cardBg,
                        unfocusedContainerColor = colors.bgMain,
                        focusedTextColor = colors.primaryText,
                        unfocusedTextColor = colors.primaryText
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (input.isNotBlank()) colors.primary else colors.primary.copy(alpha = 0.45f),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = input.isNotBlank()) { sendQuery(input) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}
