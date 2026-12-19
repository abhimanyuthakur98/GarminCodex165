package com.garmincodex.app

import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*
import kotlin.random.Random

internal val Lime = Color(0xFF88B5FF)
internal val Orange = Color(0xFFFFB28D)
private val Fog = Color(0xFFA9B5CA)
private val Slate = Color(0xFF171E2B)
private val Mint = Color(0xFF8FD8CE)
private fun fmt(n: Double) = String.format(Locale.US, "%.1f", n)
private fun time(t: Long) = Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
@Composable private fun InsightPanel(content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalPulseStyle.current
 Column(Modifier.fillMaxWidth().padding(vertical=10.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content) }
@Composable private fun Caption(text: String) {
    val palette = LocalPulseStyle.current
    val Fog = palette.muted
 Text(text.uppercase(), color = Fog, fontSize = 10.sp, letterSpacing = 1.6.sp) }

@Composable internal fun GoalRingCard(title: String, value: Double?, goal: Int, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit, onEdit: () -> Unit, totalCalories: Double? = null, onPermissions: (() -> Unit)? = null) {
    val palette = LocalPulseStyle.current
    val Fog = palette.muted
    val Slate = palette.surface

    val entrance = chartEntrance()
    val progress by animateFloatAsState(((value ?: 0.0) / goal).toFloat().coerceIn(0f, 1f), label = "goal")
    Column(modifier.testTag("goal-$title").background(Brush.verticalGradient(listOf(color.copy(alpha = .12f).compositeOver(Slate), Slate)), RoundedCornerShape(25.dp)).border(1.dp, color.copy(alpha = .13f), RoundedCornerShape(25.dp)).clickable(onClickLabel = "Open $title details", onClick = onClick).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(title.uppercase(), fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold); TextButton(onClick = onEdit, contentPadding = PaddingValues(0.dp), modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)) { Text("Edit", fontSize = 11.sp, color = color) } }
        Box(Modifier.fillMaxWidth().aspectRatio(1f).semantics { contentDescription = "$title ${value?.roundToInt() ?: "unavailable"}, goal $goal" }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(9.dp)) {
                val side = min(size.width, size.height); val origin = Offset((size.width - side) / 2, (size.height - side) / 2)
                drawArc(color.copy(alpha = .12f), -90f, 360f, false, topLeft = origin, size = Size(side, side), style = Stroke(8.dp.toPx()))
                drawArc(color, -90f, 360f * progress * entrance, false, topLeft = origin, size = Size(side, side), style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
            }
            Column(Modifier.fillMaxWidth(.68f), horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText(value?.roundToInt()?.let { String.format(Locale.US, "%,d", it) } ?: "\u2014", modifier = Modifier.fillMaxWidth(), style = TextStyle(color = color, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 28.sp))
                Text(if (value == null) "NOT SHARED" else "${(value / goal * 100).roundToInt()}%", fontSize = 9.sp, color = Fog, maxLines = 1)
            }
        }
        Text("of ${String.format(Locale.US, "%,d", goal)} ${if (title == "Steps") "steps" else "active kcal"}", color = Fog, fontSize = 10.sp)
        if (title == "Calories") {
            Text(totalCalories?.roundToInt()?.let { "$it kcal total" } ?: "Total not shared", color = Fog, fontSize = 11.sp)
            if (value == null && onPermissions != null) TextButton(onClick = onPermissions, contentPadding = PaddingValues(0.dp)) { Text("Check access", color = color, fontSize = 11.sp) }
        }
        Spacer(Modifier.weight(1f))
        Text("Hourly details  ↗", color = color, fontSize = 11.sp)
    }
}
@Composable internal fun GoalEditor(kind: String, goals: PersonalGoals, onClose: () -> Unit, onSave: (PersonalGoals) -> Unit) {
    val palette = LocalPulseStyle.current
    val Fog = palette.muted
    val Slate = palette.surface

    var text by rememberSaveable(kind) { mutableStateOf(when (kind) { "steps" -> goals.steps.toString(); "calories" -> goals.activeCalories.toString(); else -> goals.age?.toString() ?: "" }) }
    val value = text.toIntOrNull(); val range = when (kind) { "steps" -> 1000..100000; "calories" -> 100..5000; else -> 18..100 }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxWidth().imePadding().padding(24.dp), color = Slate, shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(22.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(when (kind) { "steps" -> "Your daily step goal"; "calories" -> "Your active-calorie goal"; else -> "Your chronological age" }, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(if (kind == "age") "Used for the experimental Fitness Age comparison. Stored on your phone." else "Your ring updates immediately. A personal target, not a medical recommendation.", color = Fog, fontSize = 13.sp)
                OutlinedTextField(text, { text = it.filter(Char::isDigit).take(6) }, label = { Text(if (kind == "age") "Age in years" else if (kind == "steps") "Steps / day" else "Active kcal / day") }, modifier = Modifier.fillMaxWidth().testTag("goal-input"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, isError = value !in range)
                Text("Allowed: ${range.first}–${range.last}", color = Fog, fontSize = 11.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onClose) { Text("Cancel") }
                    Button(enabled = value in range, onClick = { onSave(when (kind) { "steps" -> goals.copy(steps = value!!); "calories" -> goals.copy(activeCalories = value!!); else -> goals.copy(age = value!!) }); onClose() }) { Text(if (kind == "age") "Save age" else "Save goal") }
                }
            }
        }
    }
}
@Composable internal fun MetricDetails(kind: String, d: ConnectedDay?, goals: PersonalGoals, need: Int, maximum: Int, resting: Int, onGoals: (PersonalGoals) -> Unit, sync:SyncState=SyncState(), onPermissions:()->Unit={}, onSettings:()->Unit={}, onSourceApp:()->Unit={}, onSync:()->Unit={}, history:List<ConnectedDay> = emptyList(), initialDate:String=d?.date ?: java.time.LocalDate.now().toString(), origin:androidx.compose.ui.geometry.Rect?=null, onClose: () -> Unit) {
    val palette = LocalPulseStyle.current
    val Lime = palette.primary
    val Orange = palette.warm
    val Fog = palette.muted

    var selectedDate by rememberSaveable(kind,initialDate){mutableStateOf(initialDate)}
    var range by rememberSaveable(kind){mutableIntStateOf(1)}
    val original=d
    val detailHistory=if(history.isEmpty())listOfNotNull(original) else history
    val shown=detailHistory.firstOrNull{it.date==selectedDate}
    var edit by remember { mutableStateOf(false) }

    MetricWindow(kind,origin,onClose) { close ->
        Surface(Modifier.fillMaxSize(),color=Color.Transparent,contentColor=Color.White) {
            Column(Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val d=shown
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { TextButton(onClick = close) { Text("‹ Back") }; Spacer(Modifier.weight(1f)); if (kind == "steps" || kind == "calories") TextButton(onClick = { edit = true }) { Text("Edit goal") } }
                if (edit) InlineGoalForm(kind, goals, onGoals) { edit = false }
                Text(detailMetric(kind).title,fontSize=34.sp,fontWeight=FontWeight.Bold)
                MetricNavigation(selectedDate,{selectedDate=it},range,{range=it})
                val displayMetric=if(kind=="calories" && d?.activeCalories==null && d?.calories!=null)TrendMetric.ENERGY else detailMetric(kind)
                val source=d?.activitySource ?: sync.stepSource
                val matchingHistory=metricHistory(detailHistory,displayMetric,source)
                if(sync.lastError.isNotBlank() || unavailableForMetric(sync,if(displayMetric==TrendMetric.ENERGY)"energy" else kind)) {
                    Row {
                        TextButton(onClick=onSync,enabled=!sync.busy){Text(if(sync.busy)"Refreshing…" else "Retry import")}
                        TextButton(onClick=onSettings){Text("Review sharing")}
                    }
                }
                if(range>1 && kind in setOf("steps","calories","energy")) Text(if(source=="legacy")"Activity source not confirmed" else StepWindows.label(source)+" · Health Connect",fontSize=11.sp,color=Lime)
                if(range>1 && kind in setOf("steps","calories","sleep")) MetricGoalSummary(matchingHistory,displayMetric,LocalDate.parse(selectedDate),range,goals,need)
                if(range>1) TrendPlot(matchingHistory,displayMetric,range,false,{selectedDate=it;range=1},java.time.LocalDate.parse(selectedDate))
                else when (kind) {
                    "steps", "calories" -> {
                        val steps = kind == "steps"; val color = if (steps) Lime else Orange
                        val showTotal = !steps && d?.activeCalories == null && d?.calories != null
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) { Text((if (steps) d?.steps?.toDouble() else if (showTotal) d?.calories else d?.activeCalories)?.roundToInt()?.let { String.format(Locale.US, "%,d", it) } ?: "—", fontSize = 49.sp, fontWeight = FontWeight.Bold, color = color); Text(if (steps) "steps" else if (showTotal) "total kcal" else "active kcal", color = Fog, modifier = Modifier.padding(bottom = 12.dp)) }
                        Text(if(showTotal)"Active goal ${goals.activeCalories} kcal · active calories not shared" else "Daily goal ${if (steps) goals.steps else goals.activeCalories} · tap Edit goal to change", color = Fog, fontSize = 12.sp)
                        if (!steps && d?.activeCalories==null) CalorieRepair(d,sync,onPermissions,onSettings,onSourceApp,onSync)
                        if (steps) ChartExplanation("Daily totals use the full calendar day. Cumulative records are not spread across hours. Choose your activity source in Settings → Connections & imports.")
                        InsightPanel {
                            Caption("Hourly ${if (steps) "steps" else if (showTotal) "total energy" else "active energy"}")
                            HourlyChart(HourBucket.decode(d?.hourly ?: ""), steps, color, showTotal,metricSource(d,kind))
                            ChartExplanation("Tap or drag across a bar to inspect its time interval. Empty intervals are missing, not zero. Cumulative step records stay in the daily total without an invented hourly breakdown.")
                        }
                        if (!steps) CalorieBreakdown(d)
                    }
                    "resting", "hrv", "energy" -> { val metric=detailMetric(kind);InsightPanel { Caption(metric.title);Text(metric.format(d?.let(metric::value)),fontSize=32.sp);Text("Imported daily measurement",color=Fog) } }
                    "hr" -> { InsightPanel { Caption("Heart rate • tap or scrub"); InteractiveHeart(d) }; HeartPanel(d); InsightPanel { Caption("Resting heart rate & HRV"); Text("Resting HR: ${d?.restingHr?.roundToInt()?.let { "$it bpm" } ?: "Not shared"}"); Text("HRV: ${d?.hrv?.roundToInt()?.let { "$it ms RMSSD" } ?: "Not shared"}"); Text("Imported daily measurements. Availability depends on your device app.",color=Fog,fontSize=12.sp) }; Text("Chart values are five-minute averages; daily low/high use original imported samples. Long gaps are not interpolated.", color = Fog, fontSize = 12.sp) }
                    "sleep" -> { SleepPanel(d,need,false);SleepStageExplorer(d) }
                    "recovery" -> { RecoveryPanel(d); InsightPanel { Caption("How this score is built"); Text("Resting HR: ${d?.restingHr?.roundToInt()?.toString() ?: "Not supplied"} · HRV: ${d?.hrv?.roundToInt()?.toString() ?: "Not supplied"}", color = Fog, fontSize = 12.sp); Text("40% sleep goal completion\n20% sleep efficiency\n40% overnight HR versus your baseline", lineHeight = 27.sp); Text("Requires 3 previous baseline nights. Missing stages or insufficient HR keep the score unavailable. HRV and Body Battery are not fabricated.", color = Fog, fontSize = 12.sp) } }
                    else -> { StrainPanel(d, maximum, resting); InsightPanel { Caption("HR reserve contribution"); Text("Each minute has a zone weight: 0, 1, 2, 3, 5, 8 or 12. Accumulated weighted minutes map onto a bounded 0–21 score.", color = Fog); Text("${d?.coveredMinutes ?: 0} minutes of measured coverage", color = Lime) } }
                }
                if(range==1) {
                    Text(comparisonText(recentComparison(detailHistory,LocalDate.parse(selectedDate),displayMetric),displayMetric,LocalDate.parse(selectedDate)),fontSize=14.sp,color=Fog)
                    if(kind in setOf("steps","calories","sleep")) MetricGoalSummary(matchingHistory,displayMetric,LocalDate.parse(selectedDate),range,goals,need)
                    MetricRecordInfo(d,sync,kind)
                }
                if(range==1 && kind in setOf("steps","calories","sleep")) DetailWeek(detailHistory,LocalDate.parse(selectedDate),displayMetric){selectedDate=it}
                Text("Health Connect · ${d?.date ?: "No data"}", color = Fog, fontSize = 10.sp)
            }
        }

    }
}
@Composable private fun CalorieBreakdown(d: ConnectedDay?) {
    val palette = LocalPulseStyle.current
    val Orange = palette.warm
    val Fog = palette.muted

    InsightPanel {
        Caption("Calorie breakdown")
        val nonActive = EnergyBreakdown.nonActive(d?.calories, d?.activeCalories)
        listOf("Active" to d?.activeCalories, "Resting / other · total minus active" to nonActive, "Total burned" to d?.calories, "Basal energy · reported BMR" to d?.basalCalories).forEach { (label, value) -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = Fog, fontSize = 11.sp, modifier = Modifier.weight(1f)); Text(value?.roundToInt()?.let { "$it kcal" } ?: "—", fontWeight = FontWeight.SemiBold) } }
        Text("Resting/other is derived only when total and active are both present and consistent. It is not a BMR measurement. Basal energy is shown separately only if your device app supplies BMR records, and is for the imported portion of the day.", color = Fog, fontSize = 11.sp)
        if (d?.activeCalories == null) Text("Active energy unavailable. Review the new active-calorie read permission in Connect, then sync. Your device app must also share this category.", color = Orange, fontSize = 12.sp)
    }
}
@Composable private fun HourlyChart(hours: List<HourBucket>, steps: Boolean, color: Color, total: Boolean = false,source:String="Health Connect") {
    val palette = LocalPulseStyle.current
    val Fog = palette.muted

    val entrance = chartEntrance(hours)
    var selected by remember(hours, steps,total) { mutableIntStateOf(-1) }
    fun value(h: HourBucket) = if (steps) h.steps?.toDouble() else if (total) h.total else h.active
    val data = hours.filter { value(it) != null }
    val peak = data.maxByOrNull { value(it) ?: 0.0 }
    val chosen = hours.getOrNull(selected)
    Text(if (chosen == null) peak?.let { "Most active: ${time(it.start)} · ${value(it)!!.roundToInt()} ${if (steps) "steps" else "kcal"}" } ?: "No hourly records" else "${Instant.ofEpochMilli(chosen.start).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm XXX"))} · ${value(chosen)?.roundToInt()?.toString() ?: "No record"} ${if (steps) "steps" else "kcal"}", color = color, fontSize = 14.sp)
    Text(source,color=Fog,fontSize=11.sp)
    if(chosen!=null) Text("Interval ${time(chosen.start)}–${time(chosen.end)}",color=Fog,fontSize=11.sp)
    Canvas(Modifier.fillMaxWidth().height(160.dp).semantics { contentDescription = "Hourly activity chart. Use the hour selector below for accessible values." }.chartScrub(Triple(hours,steps,total)){selected=chartIndex(it,hours.size)}) {
        if (hours.isEmpty()) return@Canvas
        val max = (data.maxOfOrNull { value(it) ?: 0.0 } ?: 1.0).coerceAtLeast(1.0); val width = size.width / hours.size
        repeat(4) { drawLine(Color.White.copy(alpha = .05f), Offset(0f, it * size.height / 4), Offset(size.width, it * size.height / 4), 1f) }
        hours.forEachIndexed { i, h -> val v = value(h); val height = if (v == null) 3.dp.toPx() else (v / max * entrance * (size.height - 10)).toFloat().coerceAtLeast(3.dp.toPx()); drawRoundRect(if (v == null) Color.White.copy(alpha = .08f) else if (i == selected) Color.White else color, Offset(i * width + 2, size.height - height), Size((width - 4).coerceAtLeast(1f), height), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())) }
    }
    if (hours.isNotEmpty()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(time(hours.first().start), color = Fog, fontSize = 10.sp); Text(time(hours.last().end), color = Fog, fontSize = 10.sp) }
        if (hours.size > 1) Slider(value = selected.coerceAtLeast(0).toFloat(), onValueChange = { selected = it.roundToInt() }, valueRange = 0f..hours.lastIndex.toFloat(), steps = (hours.size - 2).coerceAtLeast(0), modifier = Modifier.semantics { contentDescription = "Select activity hour" })
    }
}
@Composable internal fun InteractiveHeart(d: ConnectedDay?,sourceLabel:String="Health Connect · nearest recorded 5-minute average") {
    val palette = LocalPulseStyle.current
    val Fog = palette.muted
    val Mint = palette.secondary

    val points = remember(d?.chart) { d?.chart?.split(';')?.mapNotNull { val p = it.split(','); if (p.size == 2) runCatching { HrPoint(p[0].toLong(), p[1].toInt()) }.getOrNull() else null }?.sortedBy { it.time } ?: emptyList() }
    val entrance = chartEntrance()
    var selected by remember(points) { mutableIntStateOf(0) }
    val point = points.getOrNull(selected)
    Text(point?.let { "${it.bpm} bpm  ·  ${time(it.time)}" } ?: "No heart-rate records", color = Mint, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    Text(sourceLabel,color=Fog,fontSize=11.sp)
    Canvas(Modifier.fillMaxWidth().height(180.dp).semantics{contentDescription="Heart-rate chart"}.chartScrub(points) { fraction -> if(points.isNotEmpty()){val target=points.first().time.toDouble()+fraction.toDouble()*(points.last().time-points.first().time);selected=points.indices.minBy{abs(points[it].time-target)}} }) {
        if (points.isEmpty()) return@Canvas
        fun x(p: HrPoint) = (p.time - points.first().time).toFloat() / (points.last().time - points.first().time).coerceAtLeast(1) * size.width
        fun y(p: HrPoint) = size.height * (1 - (p.bpm - 30) / 190f).coerceIn(0f, 1f)
        repeat(4) { drawLine(Color.White.copy(alpha = .07f), Offset(0f, it * size.height / 4), Offset(size.width, it * size.height / 4), 1f) }
        clipRect(right = size.width * entrance) { points.zipWithNext().forEach { (a,b) -> if (b.time - a.time <= 600000) drawLine(Mint, Offset(x(a), y(a)), Offset(x(b), y(b)), 2.dp.toPx()) } }
        point?.let { drawLine(Fog, Offset(x(it), 0f), Offset(x(it), size.height), 1.dp.toPx()); drawCircle(Color.White, 5.dp.toPx(), Offset(x(it), y(it))) }
    }
    if (points.size > 1) Slider(value = selected.toFloat(), onValueChange = { selected = it.roundToInt() }, valueRange = 0f..points.lastIndex.toFloat(), modifier = Modifier.semantics { contentDescription = "Select heart-rate sample" })
}

@Composable private fun InlineGoalForm(kind: String, goals: PersonalGoals, onSave: (PersonalGoals) -> Unit, onClose: () -> Unit) {
    var value by remember { mutableStateOf(if (kind == "steps") goals.steps.toString() else goals.activeCalories.toString()) }
    val parsed = value.toIntOrNull(); val valid = parsed != null && parsed in if (kind == "steps") 1000..100000 else 100..5000
    InsightPanel {
        Caption("Edit daily goal")
        OutlinedTextField(value, { value = it.filter(Char::isDigit).take(6) }, modifier = Modifier.fillMaxWidth().testTag("goal-input"), label = { Text(if (kind == "steps") "Steps / day" else "Active kcal / day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, isError = !valid)
        Row { Button(enabled = valid, onClick = { onSave(if (kind == "steps") goals.copy(steps = parsed!!) else goals.copy(activeCalories = parsed!!)); onClose() }) { Text("Save goal") }; TextButton(onClick = onClose) { Text("Cancel") } }
    }
}

/** One-shot animations use Compose's duration scale, including the system's disabled animations. */
@Composable internal fun chartEntrance(identity:Any=Unit): Float {
    val progress = remember(identity) { Animatable(0f) }
    LaunchedEffect(identity) { progress.animateTo(1f, tween(900, delayMillis=60, easing = CubicBezierEasing(.22f, .8f, .25f, 1f))) }
    return progress.value
}
