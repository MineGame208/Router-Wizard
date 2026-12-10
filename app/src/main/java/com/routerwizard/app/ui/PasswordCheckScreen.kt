package com.routerwizard.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.routerwizard.app.i18n.Strings
import com.routerwizard.app.i18n.t
import com.routerwizard.app.net.PasswordAssessment
import com.routerwizard.app.net.PasswordIssue
import com.routerwizard.app.net.PasswordStrength
import com.routerwizard.app.net.PasswordStrengthChecker

@Composable
fun PasswordCheckScreen(onBack: () -> Unit) {
    val s = t
    val accents = appAccents()
    var password by remember { mutableStateOf("") }
    val assessment = remember(password) { PasswordStrengthChecker.assess(password) }

    Scaffold(topBar = { AppTopBar(s.passwordTitle, onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    s.passwordIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(s.qrPasswordLabel) },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            if (password.isNotEmpty()) {
                item { StrengthCard(assessment, s, accents) }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(s.passwordTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun strengthLabel(s: Strings, strength: PasswordStrength): String = when (strength) {
    PasswordStrength.VERY_WEAK -> s.passwordVeryWeak
    PasswordStrength.WEAK -> s.passwordWeak
    PasswordStrength.MEDIUM -> s.passwordMedium
    PasswordStrength.STRONG -> s.passwordStrong
    PasswordStrength.VERY_STRONG -> s.passwordVeryStrong
}

private fun issueText(s: Strings, issue: PasswordIssue): String = when (issue) {
    PasswordIssue.TOO_SHORT -> s.issueTooShort
    PasswordIssue.ONLY_DIGITS -> s.issueOnlyDigits
    PasswordIssue.COMMON_WORD -> s.issueCommon
    PasswordIssue.REPEATED -> s.issueRepeated
    PasswordIssue.SEQUENCE -> s.issueSequence
    PasswordIssue.NO_VARIETY -> s.issueNoVariety
    PasswordIssue.NO_DIGITS -> s.issueNoDigits
    PasswordIssue.NO_LETTERS -> s.issueNoLetters
}

@Composable
private fun StrengthCard(
    assessment: PasswordAssessment,
    s: Strings,
    accents: com.routerwizard.app.ui.AppAccents,
) {
    val color = when (assessment.strength) {
        PasswordStrength.VERY_WEAK -> accents.bad
        PasswordStrength.WEAK -> accents.bad
        PasswordStrength.MEDIUM -> accents.warn
        PasswordStrength.STRONG -> accents.good
        PasswordStrength.VERY_STRONG -> accents.good
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f)),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = strengthLabel(s, assessment.strength),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = color,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${assessment.score}/100",
                    style = MaterialTheme.typography.bodyMedium,
                    color = color,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { assessment.score / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.15f),
            )
            if (assessment.issues.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                assessment.issues.distinct().forEach { issue ->
                    BulletPoint(issueText(s, issue))
                }
            }
        }
    }
}
