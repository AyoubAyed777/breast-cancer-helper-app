package com.chifaa.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val GOV_CODES = listOf(11, 12, 13, 14, 21, 22, 23, 31, 32, 33, 34, 41,
    42, 43, 51, 52, 53, 61, 71, 72, 73, 81, 82, 83).map { "TN-$it" }

class MainActivity : ComponentActivity() {
    override fun onStop() {
        super.onStop()
        AppLock.leftAt = android.os.SystemClock.elapsedRealtime()
    }

    override fun attachBaseContext(base: Context) = super.attachBaseContext(localized(base))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) { Locked { Onboarding() } }
                }
            }
        }
    }
}

suspend fun request(method: String, path: String, body: JSONObject? = null, token: String? = null): String =
    withContext(Dispatchers.IO) {
        val c = URL("http://127.0.0.1:8000$path").openConnection() as HttpURLConnection
        try {
            c.requestMethod = method
            c.connectTimeout = 5000
            c.readTimeout = 5000
            token?.let { c.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val ok = c.responseCode < 300
            val text = (if (ok) c.inputStream else c.errorStream).bufferedReader().readText()
            if (!ok) throw ApiError(c.responseCode)
            text
        } finally {
            c.disconnect()
        }
    }

suspend fun post(path: String, body: JSONObject) = JSONObject(request("POST", path, body))

@Composable
fun Onboarding() {
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(if (loadToken(context) == null) "age" else "home") }
    var health by rememberSaveable { mutableStateOf(false) }
    var survey by rememberSaveable { mutableStateOf(false) }

    when (step) {
        "age" -> {
            Question(R.string.age_q, R.string.yes, R.string.no,
                { step = "service" }, { step = "minor" })
            TextButton({ step = "login" }) { Text(stringResource(R.string.have_account)) }
            TextButton({ step = "staff" }) { Text(stringResource(R.string.staff)) }
        }
        "staff" -> BackOffice { step = "age" }
        "minor" -> Text(stringResource(R.string.minor))
        "service" -> {
            Text(stringResource(R.string.disclaimer))
            Question(R.string.c_service, R.string.accept, R.string.refuse,
                { step = "health" }, { step = "blocked" })
        }
        "blocked" -> {
            Text(stringResource(R.string.service_needed))
            Button({ step = "service" }) { Text(stringResource(R.string.new_account)) }
        }
        "health" -> Question(R.string.c_health, R.string.accept, R.string.refuse,
            { health = true; step = "survey" }, { health = false; step = "survey" })
        "survey" -> Question(R.string.c_survey, R.string.accept, R.string.refuse,
            { survey = true; step = "register" }, { survey = false; step = "register" })
        "register" -> Account(true, health, survey) { step = "home" }
        "login" -> {
            Account(false, health, survey) { step = "home" }
            TextButton({ step = "age" }) { Text(stringResource(R.string.new_account)) }
        }
        "home" -> Home { saveToken(context, null); step = "login" }
    }
}

@Composable
fun Question(text: Int, yes: Int, no: Int, onYes: () -> Unit, onNo: () -> Unit) {
    Text(stringResource(text), style = MaterialTheme.typography.titleLarge)
    Button(onYes, Modifier.fillMaxWidth()) { Text(stringResource(yes)) }
    OutlinedButton(onNo, Modifier.fillMaxWidth()) { Text(stringResource(no)) }
}

@Composable
fun Picker(label: Int, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, Modifier.fillMaxWidth()) {
            Text("${stringResource(label)} : ${tr(options[selected])}")
        }
        DropdownMenu(open, { open = false }) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem({ Text(tr(o)) }, { onSelect(i); open = false })
            }
        }
    }
}

@Composable
fun Account(register: Boolean, health: Boolean, survey: Boolean, onDone: () -> Unit) {
    val ages = listOf("18–29", "30–39", "40–49", "50–59", "60+")
    val langs = listOf("Darija", "French", "MSA", "Mixed")
    val govs = stringArrayResource(R.array.governorates).toList()
    var phone by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var sms by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableIntStateOf(0) }
    var gov by rememberSaveable { mutableIntStateOf(0) }
    var lang by rememberSaveable { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun call(block: suspend () -> Unit) {
        scope.launch {
            busy = true
            error = ""
            try {
                block()
            } catch (e: Exception) {
                error = friendly(context, e)
            }
            busy = false
        }
    }

    OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.phone)) })
    Button({ call { sms = post("/auth/code", JSONObject().put("phone", phone)).getString("simulated_sms") } },
        enabled = !busy && phone.length == 8) { Text(stringResource(R.string.get_code)) }
    if (sms.isNotEmpty()) Text(stringResource(R.string.sms, sms))
    OutlinedTextField(code, { code = it }, Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.code)) })
    if (register) {
        Picker(R.string.age_band, ages, age) { age = it }
        Picker(R.string.governorate, govs, gov) { gov = it }
        Picker(R.string.language, langs, lang) { lang = it }
    }
    Button({
        call {
            val body = JSONObject().put("phone", phone).put("code", code)
            if (register) body.put("age_confirmed", true).put("consent_service", true)
                .put("consent_health", health).put("consent_survey", survey)
                .put("age_band", ages[age]).put("governorate", GOV_CODES[gov])
                .put("language", langs[lang])
            val result = post(if (register) "/auth/register" else "/auth/login", body)
            saveToken(context, result.getString("access_token"))
            onDone()
        }
    }, Modifier.fillMaxWidth(), enabled = !busy && code.length == 6) {
        Text(stringResource(if (register) R.string.register else R.string.login))
    }
    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
}
