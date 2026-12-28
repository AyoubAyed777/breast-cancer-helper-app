package com.chifaa.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun GameScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val token = remember { loadToken(context) ?: "" }
    val (modules, reload) = rememberList(token, "/game")
    val (questions, _) = rememberList(token, "/game/questions")
    var module by remember { mutableStateOf("") }
    var stage by remember { mutableIntStateOf(0) }  // 0 before, 1 lesson, 2 after
    var before by remember { mutableStateOf(listOf<Int>()) }
    var answers by remember { mutableStateOf(mapOf<Int, Int>()) }
    var result by remember { mutableStateOf<JSONObject?>(null) }
    val call = rememberCall()

    if (module.isEmpty()) {
        modules.forEach { m ->
            OutlinedButton({
                module = m.getString("module_id"); stage = 0; answers = emptyMap(); result = null
            }, Modifier.fillMaxWidth()) {
                Text("${m.getString("title")} · ${m.getString("topic")} · ${if (m.isNull("best")) "—" else m.getString("best")}")
            }
        }
        return
    }
    result?.let { r ->
        Text(stringResource(R.string.score, r.getInt("before"), r.getInt("after")))
        val errors = r.getJSONArray("errors")
        for (i in 0 until errors.length()) Text(errors.getString(i))
        Button({ module = ""; reload() }) { Text(stringResource(R.string.back)) }
        return
    }
    if (stage == 1) {
        Text(stringResource(R.string.lesson))
        Button({ stage = 2 }) { Text(stringResource(R.string.next)) }
        return
    }
    Text(stringResource(if (stage == 0) R.string.pre else R.string.post), style = MaterialTheme.typography.titleMedium)
    questions.forEachIndexed { i, q ->
        Text(q.getString("question"))
        val choices = q.getJSONArray("choices")
        for (c in 0 until choices.length())
            Check(choices.getString(c), answers[i] == c) { answers = answers + (i to c) }
    }
    Button({
        val list = questions.indices.map { answers.getValue(it) }
        if (stage == 0) {
            before = list; answers = emptyMap(); stage = 1
        } else call { t ->
            result = JSONObject(request("POST", "/game/$module",
                JSONObject().put("before", JSONArray(before)).put("after", JSONArray(list)), t))
        }
    }, enabled = questions.isNotEmpty() && answers.size == questions.size) { Text(stringResource(R.string.next)) }
}

@Composable
fun SurveyScreen() {
    val needs = listOf("Information", "Emotional", "Financial", "Legal", "Fertility", "Practical", "Other")
    val sources = listOf("Family", "Peers", "Association", "Clinician", "Online", "CHIFAA")
    var need by remember { mutableIntStateOf(0) }
    var source by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(2) }
    var comment by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    val call = rememberCall()
    if (sent) {
        Text(stringResource(R.string.saved))
        return
    }
    Picker(R.string.need, needs, need) { need = it }
    Picker(R.string.support, sources, source) { source = it }
    Picker(R.string.satisfaction, listOf("1", "2", "3", "4", "5"), score) { score = it }
    Field(R.string.comment, comment) { comment = it.take(500) }
    Button({
        call { t ->
            request("POST", "/survey", JSONObject().put("need", needs[need]).put("source", sources[source])
                .put("satisfaction", score + 1).put("comment", comment), t)
            sent = true
        }
    }) { Text(stringResource(R.string.send)) }
}

@Composable
fun Steward(token: String) {
    var tab by remember { mutableIntStateOf(0) }
    listOf(R.string.requests, R.string.log, R.string.dashboard).forEachIndexed { i, label ->
        FilterChip(tab == i, { tab = i }, { Text(stringResource(label)) })
    }
    val path = listOf("/staff/requests", "/staff/access-log", "/staff/dashboard")[tab]
    key(tab) {
        val (items, reload) = rememberList(token, path)
        val call = rememberCall()
        items.forEach { o ->
            when (tab) {
                0 -> {
                    val id = o.getString("request_id")
                    Text("$id · ${tr(o.getString("record_type"))} · ${o.getString("received_at")}")
                    if (o.isNull("closed_at")) TextButton({
                        call { request("POST", "/staff/requests/$id/close", token = token); reload() }
                    }) { Text(stringResource(R.string.close)) }
                    else Text(o.getString("outcome"))
                }
                1 -> Text("${o.getString("accessed_at").take(16)} · ${o.getString("staff_id")} · " +
                    "${o.getString("action")} ${o.getString("table_name")} · ${o.getString("purpose")}")
                else -> Text("${o.getString("label")} : ${o.getString("value")}")
            }
            HorizontalDivider()
        }
    }
}
