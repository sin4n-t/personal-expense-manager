package com.expensemanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expensemanager.ui.theme.LocalExtended

@Composable fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val e = LocalExtended.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(e.surface)
            .border(1.dp, e.border, RoundedCornerShape(12.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable fun PrimaryButton(
    text: String, onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier
) {
    val e = LocalExtended.current
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = e.button, contentColor = e.buttonText,
            disabledContainerColor = e.border, disabledContentColor = e.textTertiary
        )
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val e = LocalExtended.current
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, e.border),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = e.surface, contentColor = e.textPrimary)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable fun TopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    val e = LocalExtended.current
    Row(
        modifier = Modifier.fillMaxWidth().background(e.bg).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = e.textPrimary)
            }
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = e.textPrimary, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    val e = LocalExtended.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = e.textTertiary,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 8.dp)
    )
}

@Composable fun StatBlock(label: String, value: String, accent: Boolean = false, modifier: Modifier = Modifier) {
    val e = LocalExtended.current
    Column(modifier) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge,
            color = if (accent) e.textPrimary else e.textPrimary,
            fontWeight = FontWeight.SemiBold)
    }
}

@Composable fun Divider() {
    val e = LocalExtended.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(e.divider))
}

@Composable fun EmptyState(icon: ImageVector, title: String, subtitle: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val e = LocalExtended.current
    Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = e.textTertiary, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = e.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = e.textSecondary, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            PrimaryButton(action, onAction)
        }
    }
}

@Composable fun LabeledField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val e = LocalExtended.current
    Column(modifier) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange, singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = e.textPrimary, unfocusedBorderColor = e.border,
                focusedTextColor = e.textPrimary, unfocusedTextColor = e.textPrimary,
                cursorColor = e.textPrimary, focusedContainerColor = e.surface, unfocusedContainerColor = e.surface
            )
        )
    }
}
@androidx.compose.runtime.Composable
fun ConfirmDelete(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { androidx.compose.material3.Text("Confirm deletion") },
        text = { androidx.compose.material3.Text("Delete this item? This action cannot be undone.") },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onConfirm) { androidx.compose.material3.Text("Delete") } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { androidx.compose.material3.Text("Cancel") } }
    )
}
