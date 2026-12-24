package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensemanager.ui.components.LabeledField
import com.expensemanager.ui.components.PrimaryButton
import com.expensemanager.ui.theme.LocalExtended
import kotlinx.coroutines.launch

@Composable
fun LockScreen(onUnlocked: () -> Unit, onVerify: suspend (String) -> Boolean) {
    val e = LocalExtended.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(e.bg).padding(24.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Enter PIN", style = MaterialTheme.typography.headlineMedium, color = e.textPrimary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(24.dp))
        LabeledField("PIN", pin, { pin = it.take(6); error = false })
        if (error) {
            Spacer(Modifier.height(8.dp))
            Text("Incorrect PIN", color = e.danger, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Unlock", onClick = {
            scope.launch {
                if (onVerify(pin)) onUnlocked() else error = true
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}