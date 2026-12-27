package com.chifaa.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.json.JSONObject

private data class Msg(val text: String, val mine: Boolean, val id: String = "",
                       val distress: Boolean = false, val score: Int = 0)

@Composable
fun ChatScreen() {
    var session by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<Msg>()) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val call = rememberCall()

    Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodySmall)
    messages.forEachIndexed { i, m ->
        val colors = CardDefaults.cardColors(containerColor = when {
            m.distress -> MaterialTheme.colorScheme.errorContainer
            m.mine -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        })
        Card(Modifier.fillMaxWidth(), colors = colors) {
            Column(Modifier.padding(12.dp)) {
                if (m.mine) Text(stringResource(R.string.me), style = MaterialTheme.typography.labelSmall)
                Text(m.text)
                if (!m.mine) {
                    Text(stringResource(R.string.rate), style = MaterialTheme.typography.labelSmall)
                    Row {
                        (1..5).forEach { n ->
                            TextButton({
                                call { token ->
                                    request("PUT", "/chat/messages/${m.id}/rating/$n", token = token)
                                    messages = messages.mapIndexed { j, x -> if (j == i) x.copy(score = n) else x }
                                }
                            }, Modifier.weight(1f)) { Text(if (n <= m.score) "★" else "☆") }
                        }
                    }
                }
            }
        }
    }
    OutlinedTextField(input, { input = it.take(1000) }, Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.message)) })
    Button({
        val text = input.trim()
        busy = true
        call { token ->
            try {
                if (session.isEmpty())
                    session = JSONObject(request("POST", "/chat/sessions", token = token)).getString("session_id")
                val r = JSONObject(request("POST", "/chat/sessions/$session/messages",
                    JSONObject().put("text", text), token))
                messages = messages + Msg(text, true) + Msg(r.getString("reply"), false,
                    r.getString("message_id"), r.getBoolean("distress"))
                input = ""
            } finally {
                busy = false
            }
        }
    }, Modifier.fillMaxWidth(), enabled = !busy && input.isNotBlank()) { Text(stringResource(R.string.send)) }
}
