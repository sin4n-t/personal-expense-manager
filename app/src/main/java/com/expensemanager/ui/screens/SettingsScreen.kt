package com.expensemanager.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val dark by vm.darkTheme.collectAsStateWithLifecycle()
    val amoled by vm.amoled.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val pin by vm.pinEnabled.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val n = vm.exportCsv(uri, ctx)
                exportMessage = "Exported $n transactions"
            }
        }
    }

    Column(Modifier.fillMaxSize().background(e.bg).verticalScroll(rememberScrollState())) {
        TopBar("Settings", onBack = { nav.popBackStack() })
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

            SectionHeader("Appearance")
            ToggleRow("Dark theme", dark) { vm.setDark(it) }
            ToggleRow("AMOLED black", amoled) { vm.setAmoled(it) }

            SectionHeader("Privacy")
            ToggleRow("Hide amounts", hide) { vm.setHideAmounts(it) }
            ToggleRow("PIN lock", pin) { enabled ->
                if (enabled) showPinDialog = true else vm.clearPin()
            }

            SectionHeader("Currency")
            Row(Modifier.fillMaxWidth().clickable { showCurrencyDialog = true }.padding(vertical = 12.dp)) {
                Text("Currency symbol", modifier = Modifier.weight(1f), color = e.textPrimary)
                Text(currency, color = e.textSecondary)
            }

            SectionHeader("Backup")
            Row(Modifier.fillMaxWidth().clickable { csvLauncher.launch("expense_backup_${System.currentTimeMillis()}.csv") }.padding(vertical = 12.dp)) {
                Text("Export CSV", color = e.textPrimary)
            }
            exportMessage?.let {
                Text(it, color = e.success, style = MaterialTheme.typography.bodySmall)
            }

            SectionHeader("Danger zone")
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text("All data is stored locally on this device only. No cloud, no internet.",
                    color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showCurrencyDialog) {
        var cur by remember { mutableStateOf(currency) }
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Currency symbol") },
            text = { LabeledField("Symbol", cur, { cur = it }) },
            confirmButton = { TextButton(onClick = { vm.setCurrency(cur); showCurrencyDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showCurrencyDialog = false }) { Text("Cancel") } }
        )
    }
    if (showPinDialog) {
        var pinVal by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set PIN") },
            text = { LabeledField("4-6 digit PIN", pinVal, { pinVal = it.take(6) }) },
            confirmButton = { TextButton(onClick = {
                if (pinVal.length >= 4) { vm.setPin(pinVal); showPinDialog = false }
            }) { Text("Set") } },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val e = LocalExtended.current
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), color = e.textPrimary)
        Switch(checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = e.buttonText, checkedTrackColor = e.textPrimary))
    }
}