package com.routerwizard.app.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.routerwizard.app.R
import com.routerwizard.app.i18n.t
import com.routerwizard.app.data.ProviderInfo
import com.routerwizard.app.data.ProviderProfile
import com.routerwizard.app.data.ProviderProfileStore
import com.routerwizard.app.data.Providers

@Composable
fun ProvidersScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val s = t
    val connectionTypes = listOf("DHCP", "PPPoE", "PPTP", "L2TP", s.staticIp)

    var profile by remember { mutableStateOf(ProviderProfileStore.load(context)) }
    var showEdit by remember { mutableStateOf(false) }
    var editSeed by remember { mutableStateOf(ProviderProfile()) }
    var expanded by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    fun copy(value: String, message: String) {
        clipboard.setText(AnnotatedString(value))
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val providersList = Providers.forLanguage(
        com.routerwizard.app.i18n.LocalLanguage.current == com.routerwizard.app.data.AppLanguage.EN
    )

    Scaffold(topBar = { AppTopBar(s.providersTitle, onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                ProfileCard(
                    profile = profile,
                    onEdit = {
                        editSeed = profile
                        showEdit = true
                    },
                    onClear = { confirmClear = true },
                    onCopy = { value, message -> copy(value, message) },
                )
            }

            item { SectionTitle(s.providersPopular) }
            item {
                Text(
                    text = s.providersIntro,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            items(providersList, key = { it.name }) { provider ->
                ProviderCard(
                    provider = provider,
                    expanded = expanded == provider.name,
                    onToggle = {
                        expanded = if (expanded == provider.name) null else provider.name
                    },
                    onApply = {
                        editSeed = ProviderProfile(
                            provider = provider.name,
                            connectionType = provider.connectionType,
                        )
                        showEdit = true
                    },
                )
            }

            item {
                Text(
                    text = s.providersDisclaimer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }

    if (showEdit) {
        ProviderEditDialog(
            initial = editSeed,
            onDismiss = { showEdit = false },
            onSave = { updated ->
                ProviderProfileStore.save(context, updated)
                profile = updated
                showEdit = false
                Toast.makeText(context, s.profileSaved, Toast.LENGTH_SHORT).show()
            },
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(s.providersDeleteTitle) },
            text = { Text(s.providersDeleteText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        ProviderProfileStore.clear(context)
                        profile = ProviderProfile()
                        confirmClear = false
                        Toast.makeText(context, s.profileDeleted, Toast.LENGTH_SHORT).show()
                    },
                ) { Text(s.delete) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(s.cancel) }
            },
        )
    }
}

@Composable
private fun ProfileCard(
    profile: ProviderProfile,
    onEdit: () -> Unit,
    onClear: () -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val s = t
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = s.providersMyProfile,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = s.providersEditProfile)
                }
            }

            if (profile.isEmpty) {
                Text(
                    text = s.providersEmptyProfile,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(s.providersFill) }
            } else {
                Text(
                    text = profile.provider.ifBlank { s.providersNotSet },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = s.providersConnectionPrefix.format(profile.connectionType),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (profile.login.isNotBlank()) {
                    ProfileRow(
                        label = s.profileLogin,
                        value = profile.login,
                        onCopy = { onCopy(profile.login, s.loginCopied) },
                    )
                }
                if (profile.password.isNotBlank()) {
                    ProfileRow(
                        label = s.profilePassword,
                        value = "••••••••",
                        onCopy = { onCopy(profile.password, s.passwordCopied) },
                    )
                }
                if (profile.server.isNotBlank()) {
                    ProfileRow(
                        label = s.profileServer,
                        value = profile.server,
                        onCopy = { onCopy(profile.server, s.serverCopied) },
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(12.dp)) {
                        Text(s.edit)
                    }
                    TextButton(onClick = onClear) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(s.delete)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String, onCopy: () -> Unit) {
    val s = t
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = FontFamily.Monospace,
            )
        }
        IconButton(onClick = onCopy) {
            Icon(
                painter = painterResource(R.drawable.ic_copy),
                contentDescription = s.copyDesc,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ProviderCard(
    provider: ProviderInfo,
    expanded: Boolean,
    onToggle: () -> Unit,
    onApply: () -> Unit,
) {
    val s = t
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = provider.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = provider.connectionType,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                )
            }
            Text(
                text = provider.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (expanded) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = s.providersRequired,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                provider.required.forEach { BulletPoint(it) }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = s.providersTips,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                provider.tips.forEach { BulletPoint(it) }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onApply,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(s.providersFill)
                }
            }
        }
    }
}

@Composable
private fun ProviderEditDialog(
    initial: ProviderProfile,
    onDismiss: () -> Unit,
    onSave: (ProviderProfile) -> Unit,
) {
    val s = t
    var provider by remember(initial) { mutableStateOf(initial.provider) }
    var connectionType by remember(initial) { mutableStateOf(initial.connectionType) }
    var login by remember(initial) { mutableStateOf(initial.login) }
    var password by remember(initial) { mutableStateOf(initial.password) }
    var server by remember(initial) { mutableStateOf(initial.server) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.providersTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = provider,
                        onValueChange = { provider = it },
                        label = { Text(s.providerField) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = s.providersConnectionType,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val allTypes = listOf("DHCP", "PPPoE", "PPTP", "L2TP", s.staticIp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allTypes) { type ->
                            FilterChip(
                                selected = connectionType == type,
                                onClick = { connectionType = type },
                                label = { Text(type) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = login,
                        onValueChange = { login = it },
                        label = { Text(s.profileLogin) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(s.profilePassword) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = server,
                        onValueChange = { server = it },
                        label = { Text(s.serverVlan) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = s.storedOnDevice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        ProviderProfile(
                            provider = provider.trim(),
                            connectionType = connectionType,
                            login = login.trim(),
                            password = password,
                            server = server.trim(),
                        )
                    )
                },
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        },
    )
}
