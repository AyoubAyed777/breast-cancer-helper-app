package com.chifaa.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Public reference data only: never put personal or health data in this cache.
private fun cache(c: Context, name: String) = File(c.filesDir, "$name.json")

private fun read(c: Context, name: String): List<JSONObject> = runCatching {
    val a = JSONArray(cache(c, name).readText())
    (0 until a.length()).map { a.getJSONObject(it) }
}.getOrDefault(emptyList())

private fun write(c: Context, name: String, items: List<JSONObject>) =
    cache(c, name).writeText(JSONArray(items).toString())

private fun list(text: String) = JSONArray(text).let { a -> (0 until a.length()).map { a.getJSONObject(it) } }

@Composable
fun LibraryScreen() {
    val context = LocalContext.current
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var offline by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var topic by rememberSaveable { mutableIntStateOf(0) }
    var lang by rememberSaveable { mutableIntStateOf(0) }
    var openId by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            items = list(request("GET", "/content", token = loadToken(context)))
            // refresh consulted sheets and drop those that are no longer approved
            val seen = read(context, "sheets").map { it.getString("content_id") }.toSet()
            write(context, "sheets", items.filter { it.getString("content_id") in seen })
        } catch (e: Exception) {
            items = read(context, "sheets")
            offline = true
        }
    }
    if (offline) Text(stringResource(R.string.offline), color = MaterialTheme.colorScheme.error)

    val sheet = items.find { it.getString("content_id") == openId }
    if (sheet != null) {
        TextButton({ openId = "" }) { Text(stringResource(R.string.library)) }
        if (sheet.getBoolean("is_fictional"))
            Text(stringResource(R.string.fictional), color = MaterialTheme.colorScheme.error)
        Text(sheet.getString("title"), style = MaterialTheme.typography.titleLarge)
        Text(sheet.getString("content_text"))
        Text(stringResource(R.string.source, sheet.getString("source_reference")))
        Text(stringResource(R.string.reviewed, sheet.getString("review_date")))
        Text(stringResource(R.string.evidence, tr(sheet.optString("evidence_level"))))
        return
    }

    val all = stringResource(R.string.all)
    val topics = listOf(all) + items.map { it.getString("topic") }.distinct()
    val langs = listOf(all, "Darija", "French", "MSA")
    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.search)) })
    Picker(R.string.topic, topics, topic.coerceAtMost(topics.lastIndex)) { topic = it }
    Picker(R.string.sheet_lang, langs, lang) { lang = it }
    items.filter {
        (topic == 0 || it.getString("topic") == topics.getOrNull(topic)) &&
            (lang == 0 || it.getString("language") == langs[lang]) &&
            (it.getString("title") + it.getString("content_text")).contains(query, ignoreCase = true)
    }.forEach { s ->
        OutlinedCard({
            openId = s.getString("content_id")
            val saved = read(context, "sheets").filter { it.getString("content_id") != openId }
            write(context, "sheets", saved + s)
        }, Modifier.fillMaxWidth()) { Text(s.getString("title"), Modifier.padding(16.dp)) }
    }
}

private val TYPES = listOf("Oncology", "Psychological", "Legal", "Fertility", "Financial",
    "Peers", "Prosthetics and wigs", "Transport", "CNAM help")

@Composable
fun DirectoryScreen() {
    val context = LocalContext.current
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var offline by remember { mutableStateOf(false) }
    var gov by rememberSaveable { mutableIntStateOf(0) }
    var type by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            items = list(request("GET", "/organisations", token = loadToken(context)))
            write(context, "organisations", items)
        } catch (e: Exception) {
            items = read(context, "organisations")
            offline = true
        }
    }
    if (offline) Text(stringResource(R.string.offline), color = MaterialTheme.colorScheme.error)

    val all = stringResource(R.string.all)
    val govs = listOf(all) + stringArrayResource(R.array.governorates)
    val codes = listOf("") + listOf(11, 12, 13, 14, 21, 22, 23, 31, 32, 33, 34, 41,
        42, 43, 51, 52, 53, 61, 71, 72, 73, 81, 82, 83).map { "TN-$it" }
    val types = listOf(all) + TYPES
    Picker(R.string.governorate, govs, gov) { gov = it }
    Picker(R.string.service_type, types, type) { type = it }
    items.filter {
        (gov == 0 || it.getString("governorate") == codes[gov]) &&
            (type == 0 || it.getString("service_type") == types[type])
    }.forEach { o ->
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                fun field(key: String) = if (o.isNull(key)) "—" else o.getString(key)
                Text(field("org_name"), style = MaterialTheme.typography.titleMedium)
                Text(tr(field("service_type")))
                Text(field("address"))
                Text(field("languages"))
                Text(stringResource(R.string.cost, tr(field("cost"))))
                Text(stringResource(R.string.verified, field("verified_date")))
                val phone = field("contact_phone")
                if (phone != "—") Button({
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                }) { Text("${stringResource(R.string.call)} $phone") }
            }
        }
    }
}
