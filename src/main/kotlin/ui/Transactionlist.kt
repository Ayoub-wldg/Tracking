package ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import model.Sentiment
import model.Transaction

@Composable
fun TransactionList(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier
) {
    var filterSentiment by remember { mutableStateOf<Sentiment?>(null) }
    val filtered = if (filterSentiment == null) transactions
    else transactions.filter { it.sentiment == filterSentiment }

    Column(modifier) {
        // Filter chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            FilterChip("All", filterSentiment == null, Color(0xFF546E7A)) {
                filterSentiment = null
            }
            Sentiment.values().forEach { s ->
                FilterChip(s.label, filterSentiment == s, s.color) {
                    filterSentiment = if (filterSentiment == s) null else s
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { tx ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically()
                ) {
                    TransactionRow(tx)
                }
            }
        }
    }
}

@Composable
fun TransactionRow(tx: Transaction) {
    val amountColor = if (tx.amount >= 0) Color(0xFF43A047) else Color(0xFFE53935)
    val amountPrefix = if (tx.amount >= 0) "+" else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tx.sentiment.bgColor)
            .border(1.dp, tx.sentiment.color.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sentiment indicator dot
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tx.sentiment.color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(tx.sentiment.emoji, fontSize = 20.sp)
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                tx.description,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tx.date, style = MaterialTheme.typography.labelSmall, color = Color(0xFF90A4AE))
                Text("•", color = Color(0xFF546E7A), fontSize = 10.sp)
                Text(tx.category, style = MaterialTheme.typography.labelSmall, color = Color(0xFF78909C))
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text      = "$amountPrefix${"%.2f".format(tx.amount)} DZD",
                color     = amountColor,
                style     = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text  = tx.category,
                style = MaterialTheme.typography.labelSmall,
                color = tx.sentiment.color.copy(alpha = 0.7f),
                fontSize = 10.sp
            )

        }
    }
}

@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val bgColor = if (selected) color.copy(alpha = 0.25f) else Color(0xFF1E2D35)
    val border  = if (selected) color else Color(0xFF37474F)

    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) color else Color(0xFF90A4AE),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}