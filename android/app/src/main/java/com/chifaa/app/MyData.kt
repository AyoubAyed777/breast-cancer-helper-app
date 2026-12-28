package com.chifaa.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import org.json.JSONArray
import org.json.JSONObject

private val PURPOSES = listOf("Service use", "Health data", "Survey")

@Composable
fun DataScreen() {
    val context = LocalContext.current
    var consents by remember { mutableStateOf(listOf<JSONObject>()) }
    var export by remember { mutableStateOf("") }
    var exported by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var requestId by remember { mutableStateOf("") }
    val call = rememberCall()
    val names = stringArrayResource(R.array.purposes)

    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(export.toByteArray())
                exported = true
            }
        }
    }
    suspend fun load(token: String) {
        val a = JSONArray(request("GET", "/me/consents", token = token))
        consents = (0 until a.length()).map { a.getJSONObject(it) }
    }
    suspend fun askDeletion(token: String) {
        requestId = JSONObject(request("POST", "/me/deletion-request", token = token)).getString("request_id")
    }
    LaunchedEffect(Unit) { call { load(it) } }

    consents.forEach { c ->
        val purpose = c.getString("consent_purpose")
        val given = c.getString("consent_status") == "Given"
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Text("${names.getOrElse(PURPOSES.indexOf(purpose)) { purpose }} (${c.getString("consent_version")})")
                Text("${c.getString("given_at").take(10)} · ${tr(c.getString("consent_status"))}")
                if (given) TextButton({
                    call { token ->
                        request("DELETE", "/me/consents/${c.getString("consent_id")}", token = token)
                        // without the service consent the account cannot be kept
                        if (purpose == "Service use") askDeletion(token)
                        load(token)
                    }
                }) { Text(stringResource(R.string.withdraw)) }
            }
        }
    }
    Button({
        call { token ->
            export = request("GET", "/me/export", token = token)
            exported = false
            save.launch("chifaa-data.json")
        }
    }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.export)) }
    if (exported) Text(stringResource(R.string.exported))
    OutlinedButton({
        if (confirm) call { askDeletion(it) } else confirm = true
    }, Modifier.fillMaxWidth()) {
        Text(stringResource(if (confirm) R.string.confirm else R.string.delete))
    }
    if (requestId.isNotEmpty()) Text(stringResource(R.string.requested, requestId))
}
