package com.devhub.platform.ui.tools

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devhub.platform.ui.theme.DevHubColors
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

enum class BuiltInToolType(val key: String, val title: String, val subtitle: String) {
    JSON_FORMATTER("json_formatter", "JSON Studio", "Format, minify & validate JSON"),
    JWT_DECODER("jwt_decoder", "JWT Inspector", "Decode header & payload locally"),
    BASE64_CODEC("base64_codec", "Base64 & SHA-256", "Encode, decode & hash text"),
    UUID_GENERATOR("uuid_gen", "UUID Generator", "Generate v4 UUID batches"),
    REGEX_TESTER("regex_tester", "Regex Lab", "Test patterns & inspect matches"),
    COLOR_INSPECTOR("color_inspector", "Theme & Hex Lab", "Preview hex colors & ARGB")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuiltInUtilitySheet(
    toolType: BuiltInToolType,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DevHubColors.CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = DevHubColors.SoftGoldContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "BUILT-IN DEV TOOL",
                            style = MaterialTheme.typography.labelSmall,
                            color = DevHubColors.GoldOnSoft,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(toolType.title, style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
                    Text(toolType.subtitle, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.SlateMuted)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DevHubColors.CreamBorder)

            when (toolType) {
                BuiltInToolType.JSON_FORMATTER -> JsonStudioTool { clipboard.setText(AnnotatedString(it)) }
                BuiltInToolType.JWT_DECODER -> JwtDecoderTool { clipboard.setText(AnnotatedString(it)) }
                BuiltInToolType.BASE64_CODEC -> Base64HashTool { clipboard.setText(AnnotatedString(it)) }
                BuiltInToolType.UUID_GENERATOR -> UuidTool { clipboard.setText(AnnotatedString(it)) }
                BuiltInToolType.REGEX_TESTER -> RegexLabTool()
                BuiltInToolType.COLOR_INSPECTOR -> ColorInspectorTool { clipboard.setText(AnnotatedString(it)) }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun JsonStudioTool(onCopy: (String) -> Unit) {
    var input by remember { mutableStateOf("{\"platform\":\"DevHub\",\"theme\":[\"dark-blue\",\"yellow\",\"cream\"],\"active\":true}") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("JSON Input") },
        minLines = 4,
        maxLines = 8,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                error = null
                runCatching {
                    val trimmed = input.trim()
                    when {
                        trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
                        else -> JSONObject(trimmed).toString(2)
                    }
                }.onSuccess { output = it }.onFailure { error = it.localizedMessage }
            },
            colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
        ) { Text("Pretty Print") }

        OutlinedButton(
            onClick = {
                error = null
                runCatching {
                    val trimmed = input.trim()
                    when {
                        trimmed.startsWith("[") -> JSONArray(trimmed).toString()
                        else -> JSONObject(trimmed).toString()
                    }
                }.onSuccess { output = it }.onFailure { error = it.localizedMessage }
            }
        ) { Text("Minify") }
    }
    ToolOutputBox(output = output, error = error, onCopy = onCopy)
}

@Composable
private fun JwtDecoderTool(onCopy: (String) -> Unit) {
    var token by remember {
        mutableStateOf("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJkZXZfaHViXzAxIiwibmFtZSI6IkRldkh1YiBBZG1pbiIsInJvbGUiOiJhZG1pbiJ9.signature")
    }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    OutlinedTextField(
        value = token,
        onValueChange = { token = it },
        label = { Text("JWT Token") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    Button(
        onClick = {
            error = null
            runCatching {
                val parts = token.trim().split(".")
                require(parts.size >= 2) { "JWT must have at least header and payload segments" }
                fun decodeSeg(seg: String): String {
                    val bytes = Base64.decode(seg, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
                    val raw = String(bytes, Charsets.UTF_8)
                    return JSONObject(raw).toString(2)
                }
                "HEADER:\n${decodeSeg(parts[0])}\n\nPAYLOAD:\n${decodeSeg(parts[1])}"
            }.onSuccess { output = it }.onFailure { error = it.localizedMessage }
        },
        colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
    ) { Text("Decode JWT") }

    ToolOutputBox(output = output, error = error, onCopy = onCopy)
}

@Composable
private fun Base64HashTool(onCopy: (String) -> Unit) {
    var input by remember { mutableStateOf("DevHub Official Platform") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("Input Text") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                error = null
                output = Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            },
            colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
        ) { Text("Encode B64") }

        OutlinedButton(
            onClick = {
                error = null
                runCatching {
                    String(Base64.decode(input.trim(), Base64.DEFAULT), Charsets.UTF_8)
                }.onSuccess { output = it }.onFailure { error = it.localizedMessage }
            }
        ) { Text("Decode B64") }

        OutlinedButton(
            onClick = {
                error = null
                val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
                output = digest.joinToString("") { "%02x".format(it) }
            }
        ) { Text("SHA-256") }
    }
    ToolOutputBox(output = output, error = error, onCopy = onCopy)
}

@Composable
private fun UuidTool(onCopy: (String) -> Unit) {
    var output by remember { mutableStateOf((1..5).joinToString("\n") { UUID.randomUUID().toString() }) }
    Button(
        onClick = { output = (1..5).joinToString("\n") { UUID.randomUUID().toString() } },
        colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
    ) { Text("Generate 5 UUIDs") }
    ToolOutputBox(output = output, error = null, onCopy = onCopy)
}

@Composable
private fun RegexLabTool() {
    var pattern by remember { mutableStateOf("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}") }
    var sample by remember { mutableStateOf("Contact dev@devhub.io or admin@platform.dev for SDK access.") }
    var result by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    OutlinedTextField(
        value = pattern,
        onValueChange = { pattern = it },
        label = { Text("Regex Pattern") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = sample,
        onValueChange = { sample = it },
        label = { Text("Test String") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    Button(
        onClick = {
            error = null
            runCatching {
                val matches = Regex(pattern).findAll(sample).mapIndexed { idx, m ->
                    "${idx + 1}. \"${m.value}\" [${m.range.first}..${m.range.last}]"
                }.toList()
                if (matches.isEmpty()) "No matches found." else "Found ${matches.size} match(es):\n" + matches.joinToString("\n")
            }.onSuccess { result = it }.onFailure { error = it.localizedMessage }
        },
        colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
    ) { Text("Run Match") }

    ToolOutputBox(output = result, error = error, onCopy = null)
}

@Composable
private fun ColorInspectorTool(onCopy: (String) -> Unit) {
    var hex by remember { mutableStateOf("#0B1F3A") }
    val parsedColor = remember(hex) {
        runCatching {
            val clean = hex.trim().removePrefix("#")
            val argb = when (clean.length) {
                6 -> ("FF$clean").toLong(16)
                8 -> clean.toLong(16)
                else -> error("Use 6 or 8 hex digits")
            }
            Color(argb.toInt())
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("#0B1F3A", "#F5B700", "#FCFBF7").forEach { preset ->
            OutlinedButton(onClick = { hex = preset }) { Text(preset) }
        }
    }
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = hex,
        onValueChange = { hex = it },
        label = { Text("Hex Color (#RRGGBB)") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    parsedColor.onSuccess { color ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(DevHubColors.PureWhite, RoundedCornerShape(12.dp))
                .border(1.dp, DevHubColors.CreamBorder, RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color)
                    .border(1.dp, DevHubColors.CreamBorder, RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("Preview", fontWeight = FontWeight.SemiBold, color = DevHubColors.NavyText)
                val r = (color.red * 255).toInt()
                val g = (color.green * 255).toInt()
                val b = (color.blue * 255).toInt()
                Text("rgb($r, $g, $b)", style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
            }
            IconButton(onClick = { onCopy(hex.trim()) }) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Hex")
            }
        }
    }.onFailure {
        Text(it.localizedMessage ?: "Invalid hex", color = DevHubColors.ErrorCrimson)
    }
}

@Composable
private fun ToolOutputBox(output: String, error: String?, onCopy: ((String) -> Unit)?) {
    if (error != null) {
        Spacer(Modifier.height(10.dp))
        Surface(
            color = DevHubColors.SoftRedBg,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Error: $error",
                color = DevHubColors.ErrorCrimson,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
    if (output.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Surface(
            color = DevHubColors.NavyPrimary,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "OUTPUT",
                        style = MaterialTheme.typography.labelSmall,
                        color = DevHubColors.OfficialGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (onCopy != null) {
                        IconButton(onClick = { onCopy(output) }, modifier = Modifier.size(28.dp)) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copy output",
                                tint = DevHubColors.CreamBackground,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = output,
                    color = DevHubColors.CreamBackground,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
