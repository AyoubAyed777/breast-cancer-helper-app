package com.chifaa.app

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val AGES = listOf("18–29", "30–39", "40–49", "50–59", "60+")
private val LANGS = listOf("Darija", "French", "MSA", "Mixed")
private val CANCERS = listOf("Breast", "Cervical", "Other", "Prefer not to say")
private val PHASES = listOf("Diagnosis", "Treatment", "Follow-up", "Survivorship", "Prefer not to say")
private val PERIODS = listOf("", "<1 yr", "1–2 yrs", "3–5 yrs", ">5 yrs")
private val FACILITIES = listOf("Public hospital", "Private clinic", "Abroad", "Prefer not to say")
private val TREATMENTS = listOf("Surgery", "Reconstruction", "Chemotherapy", "Radiotherapy",
    "Hormone therapy", "Targeted therapy", "Immunotherapy", "Prefer not to say")
private val EFFECTS = listOf("Fatigue", "Nausea", "Pain", "Hair loss", "Insomnia", "Anxiety")
private val GOVS = listOf(11, 12, 13, 14, 21, 22, 23, 31, 32, 33, 34, 41,
    42, 43, 51, 52, 53, 61, 71, 72, 73, 81, 82, 83).map { "TN-$it" }

/** Runs a network call and returns a function to start it, showing any error. */
@Composable
fun rememberCall(): ((suspend (String) -> Unit) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf("") }
    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
    return { block ->
        scope.launch {
            error = ""
            try {
                block(loadToken(context) ?: "")
            } catch (e: Exception) {
                error = friendly(context, e)
            }
        }
    }
}

@Composable
fun Home(onLogout: () -> Unit) {
    var page by rememberSaveable { mutableStateOf("menu") }
    var healthAllowed by remember { mutableStateOf(false) }
    var surveyAllowed by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val call = rememberCall()
    LaunchedEffect(page) {
        call { token ->
            val list = JSONArray(request("GET", "/me/consents", token = token))
            healthAllowed = (0 until list.length()).map { list.getJSONObject(it) }.any {
                it.getString("consent_purpose") == "Health data" && it.getString("consent_status") == "Given"
            }
            surveyAllowed = (0 until list.length()).map { list.getJSONObject(it) }.any {
                it.getString("consent_purpose") == "Survey" && it.getString("consent_status") == "Given"
            }
        }
    }
    if (page != "menu") TextButton({ page = "menu" }) { Text(stringResource(R.string.back)) }
    when (page) {
        "profile" -> ProfileScreen()
        "health" -> HealthScreen()
        "library" -> LibraryScreen()
        "chat" -> ChatScreen()
        "data" -> DataScreen()
        "game" -> GameScreen()
        "survey" -> SurveyScreen()
        "directory" -> DirectoryScreen()
        else -> {
            Text(stringResource(R.string.welcome), style = MaterialTheme.typography.headlineSmall)
            Button({ page = "profile" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.profile)) }
            if (healthAllowed) Button({ page = "health" }, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.health))
            }
            Button({ page = "chat" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.chat)) }
            Button({ page = "library" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.library)) }
            Button({ page = "directory" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.directory)) }
            Button({ page = "game" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.game)) }
            if (surveyAllowed) Button({ page = "survey" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.survey)) }
            Button({ page = "data" }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.my_data)) }
            OutlinedButton({ toggleLanguage(context); (context as Activity).recreate() }) {
                Text(stringResource(R.string.switch_lang))
            }
            OutlinedButton({ nextTextSize(context); (context as Activity).recreate() }) {
                Text(stringResource(R.string.text_size))
            }
            LockSwitch()
            TextButton(onLogout) { Text(stringResource(R.string.logout)) }
        }
    }
}

@Composable
fun ProfileScreen() {
    var age by remember { mutableIntStateOf(0) }
    var gov by remember { mutableIntStateOf(0) }
    var lang by remember { mutableIntStateOf(0) }
    var loaded by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    val call = rememberCall()
    LaunchedEffect(Unit) {
        call { token ->
            val p = JSONObject(request("GET", "/me/profile", token = token))
            age = AGES.indexOf(p.getString("age_band")).coerceAtLeast(0)
            gov = GOVS.indexOf(p.getString("governorate")).coerceAtLeast(0)
            lang = LANGS.indexOf(p.getString("preferred_language")).coerceAtLeast(0)
            loaded = true
        }
    }
    if (!loaded) return
    Picker(R.string.age_band, AGES, age) { age = it; saved = false }
    Picker(R.string.governorate, stringArrayResource(R.array.governorates).toList(), gov) { gov = it; saved = false }
    Picker(R.string.language, LANGS, lang) { lang = it; saved = false }
    Button({
        call { token ->
            request("PUT", "/me/profile", JSONObject().put("age_band", AGES[age])
                .put("governorate", GOVS[gov]).put("preferred_language", LANGS[lang]), token)
            saved = true
        }
    }) { Text(stringResource(if (saved) R.string.saved else R.string.save)) }
}

@Composable
fun Check(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, null)
        Text(label)
    }
}

@Composable
fun HealthScreen() {
    var cancer by remember { mutableIntStateOf(3) }
    var phase by remember { mutableIntStateOf(4) }
    var period by remember { mutableIntStateOf(0) }
    var facility by remember { mutableIntStateOf(3) }
    var year by remember { mutableStateOf("") }
    var fertility by remember { mutableStateOf(false) }
    var treatments by remember { mutableStateOf(setOf<String>()) }
    var effects by remember { mutableStateOf(setOf<String>()) }
    var history by remember { mutableStateOf(listOf<Pair<String, List<String>>>()) }
    var loaded by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    val call = rememberCall()
    val effectNames = stringArrayResource(R.array.effects)

    suspend fun loadHistory(token: String) {
        val a = JSONArray(request("GET", "/me/checkins", token = token))
        history = (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            val e = o.getJSONArray("side_effects")
            o.getString("checkin_date") to (0 until e.length()).map { e.getString(it) }
        }
    }
    LaunchedEffect(Unit) {
        call { token ->
            val j = JSONObject(request("GET", "/me/journey", token = token))
            if (j.length() > 0) {
                fun index(list: List<String>, key: String, default: Int) =
                    list.indexOf(j.optString(key)).let { if (it < 0) default else it }
                cancer = index(CANCERS, "cancer_type", 3)
                phase = index(PHASES, "care_phase", 4)
                period = index(PERIODS, "diagnosis_period_band", 0)
                facility = index(FACILITIES, "facility_type", 3)
                year = if (j.isNull("diagnosis_year")) "" else j.getString("diagnosis_year")
                fertility = j.optBoolean("fertility_info_interest")
                val t = j.getJSONArray("treatments")
                treatments = (0 until t.length()).map { t.getString(it) }.toSet()
            }
            loadHistory(token)
            loaded = true
        }
    }
    if (!loaded) return

    Picker(R.string.cancer, stringArrayResource(R.array.cancers).toList(), cancer) { cancer = it; saved = false }
    Picker(R.string.phase, stringArrayResource(R.array.phases).toList(), phase) { phase = it; saved = false }
    Picker(R.string.since, stringArrayResource(R.array.periods).toList(), period) { period = it; saved = false }
    OutlinedTextField(year, { year = it.filter(Char::isDigit).take(4); saved = false },
        label = { Text(stringResource(R.string.year)) })
    Picker(R.string.facility, stringArrayResource(R.array.facilities).toList(), facility) { facility = it; saved = false }
    Text(stringResource(R.string.treatments), style = MaterialTheme.typography.titleMedium)
    stringArrayResource(R.array.treatment_names).forEachIndexed { i, name ->
        Check(name, TREATMENTS[i] in treatments) { on ->
            treatments = if (on) treatments + TREATMENTS[i] else treatments - TREATMENTS[i]
            saved = false
        }
    }
    Check(stringResource(R.string.fertility), fertility) { fertility = it; saved = false }
    Button({
        call { token ->
            val body = JSONObject().put("cancer_type", CANCERS[cancer]).put("care_phase", PHASES[phase])
                .put("facility_type", FACILITIES[facility]).put("fertility_info_interest", fertility)
                .put("treatments", JSONArray(treatments.toList()))
            if (period > 0) body.put("diagnosis_period_band", PERIODS[period])
            if (year.isNotEmpty()) body.put("diagnosis_year", year.toInt())
            request("PUT", "/me/journey", body, token)
            saved = true
        }
    }) { Text(stringResource(if (saved) R.string.saved else R.string.save)) }

    Text(stringResource(R.string.checkin), style = MaterialTheme.typography.titleMedium)
    effectNames.forEachIndexed { i, name ->
        Check(name, EFFECTS[i] in effects) { on ->
            effects = if (on) effects + EFFECTS[i] else effects - EFFECTS[i]
        }
    }
    Button({
        call { token ->
            request("POST", "/me/checkins", JSONObject().put("side_effects", JSONArray(effects.toList())), token)
            effects = emptySet()
            loadHistory(token)
        }
    }, enabled = effects.isNotEmpty()) { Text(stringResource(R.string.save)) }

    Text(stringResource(R.string.history), style = MaterialTheme.typography.titleMedium)
    history.take(10).forEach { (day, list) ->
        Text("$day : ${list.joinToString { effectNames.getOrElse(EFFECTS.indexOf(it)) { _ -> it } }}")
        LinearProgressIndicator({ list.size / EFFECTS.size.toFloat() }, Modifier.fillMaxWidth())
    }
}
