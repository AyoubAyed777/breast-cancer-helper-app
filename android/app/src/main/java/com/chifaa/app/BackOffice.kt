package com.chifaa.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun Field(label: Int, value: String, secret: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(stringResource(label)) },
        visualTransformation = if (secret) PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None)
}

@Composable
fun BackOffice(onExit: () -> Unit) {
    var token by remember { mutableStateOf("") }  // never stored on the phone
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val call = rememberCall()
    TextButton(onExit) { Text(stringResource(R.string.logout)) }
    if (token.isEmpty()) {
        Field(R.string.username, login) { login = it }
        Field(R.string.password, password, true) { password = it }
        Button({
            call {
                token = post("/staff/login", JSONObject().put("login", login.trim()).put("password", password))
                    .getString("access_token")
            }
        }) { Text(stringResource(R.string.login)) }
        return
    }
    // the role only chooses the screen: the API enforces the rights
    val role = remember(token) {
        JSONObject(String(android.util.Base64.decode(token.split(".")[1], android.util.Base64.URL_SAFE))).getString("role")
    }
    when (role) {
        "Content team" -> { Sheets(token, false); Directory(token) }
        "Clinical reviewer" -> Sheets(token, true)
        "Safety reviewer" -> Safety(token)
        "Data steward", "Admin" -> Steward(token)
        else -> Text(role)
    }
}

@Composable
fun rememberList(token: String, path: String): Pair<List<JSONObject>, () -> Unit> {
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var version by remember { mutableIntStateOf(0) }
    val call = rememberCall()
    LaunchedEffect(version) {
        call {
            val a = JSONArray(request("GET", path, token = token))
            items = (0 until a.length()).map { a.getJSONObject(it) }
        }
    }
    return items to { version++ }
}

@Composable
private fun Sheets(token: String, canReview: Boolean) {
    val (items, reload) = rememberList(token, "/staff/content")
    val call = rememberCall()
    var title by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var lang by remember { mutableIntStateOf(1) }
    var replaces by remember { mutableStateOf("") }
    val langs = listOf("Darija", "French", "MSA")

    Field(R.string.title, title) { title = it }
    Field(R.string.topic, topic) { topic = it }
    Field(R.string.text, text) { text = it }
    Picker(R.string.sheet_lang, langs, lang) { lang = it }
    Button({
        call {
            val body = JSONObject().put("title", title).put("topic", topic).put("content_text", text)
                .put("language", langs[lang])
            if (replaces.isNotEmpty()) body.put("replaces", replaces)
            request("POST", "/staff/content", body, token)
            title = ""; topic = ""; text = ""; replaces = ""
            reload()
        }
    }) { Text("${stringResource(R.string.new_draft)} $replaces") }

    items.take(20).forEach { s ->
        val id = s.getString("content_id")
        val status = s.getString("approval_status")
        fun act(action: String) = call { request("POST", "/staff/content/$id/$action", token = token); reload() }
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("$id ${s.getString("content_version")} · ${tr(status)}")
                Text(s.getString("title"), style = MaterialTheme.typography.titleMedium)
                Text(s.getString("content_text"))
                Row {
                    TextButton({ replaces = id; title = s.getString("title"); text = s.getString("content_text") }) {
                        Text(stringResource(R.string.edit))
                    }
                    if (canReview && status == "Draft") TextButton({ act("approve") }) { Text(stringResource(R.string.approve)) }
                    if (canReview && status != "Retired") TextButton({ act("retire") }) { Text(stringResource(R.string.retire)) }
                }
            }
        }
    }
}

@Composable
private fun Safety(token: String) {
    val (items, reload) = rememberList(token, "/staff/safety-events")
    val call = rememberCall()
    items.forEach { e ->
        fun set(status: String, action: String) = call {
            request("PUT", "/staff/safety-events/${e.getString("event_id")}",
                JSONObject().put("event_status", status).put("action_taken", action), token)
            reload()
        }
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("${tr(e.getString("severity"))} · ${tr(e.getString("event_status"))}")
                Text(e.getString("flagged_at").take(16))
                if (!e.isNull("resolved_at")) {
                    val minutes = java.time.Duration.between(
                        java.time.OffsetDateTime.parse(e.getString("flagged_at")),
                        java.time.OffsetDateTime.parse(e.getString("resolved_at"))).toMinutes()
                    Text("$minutes min")
                }
                Row {
                    TextButton({ set("In progress", "Human contacted") }) { Text(stringResource(R.string.take)) }
                    TextButton({ set("Resolved", "Human contacted") }) { Text(stringResource(R.string.resolve)) }
                }
            }
        }
    }
}

@Composable
private fun Directory(token: String) {
    val (items, reload) = rememberList(token, "/staff/organisations")
    val call = rememberCall()
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var gov by remember { mutableStateOf("TN-11") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Text(stringResource(R.string.directory), style = MaterialTheme.typography.titleLarge)
    Field(R.string.name, name) { name = it }
    Field(R.string.service_type, type) { type = it }
    Field(R.string.governorate, gov) { gov = it }
    Field(R.string.phone, phone) { phone = it }
    Field(R.string.text, address) { address = it }
    Button({
        call {
            val body = JSONObject().put("org_name", name).put("service_type", type)
                .put("governorate", gov).put("contact_phone", phone).put("address", address)
            if (id.isEmpty()) request("POST", "/staff/organisations", body, token)
            else request("PUT", "/staff/organisations/$id", body, token)
            id = ""; name = ""; type = ""; phone = ""; address = ""
            reload()
        }
    }) { Text("${stringResource(R.string.verify)} $id") }

    items.forEach { o ->
        fun field(k: String) = if (o.isNull(k)) "" else o.getString(k)
        OutlinedCard({
            id = field("org_id"); name = field("org_name"); type = field("service_type")
            gov = field("governorate"); phone = field("contact_phone"); address = field("address")
        }, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(field("org_name"))
                if (o.optBoolean("outdated"))
                    Text(stringResource(R.string.outdated), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
