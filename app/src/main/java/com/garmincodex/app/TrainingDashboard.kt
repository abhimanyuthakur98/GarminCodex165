package com.garmincodex.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import java.time.*
import java.time.format.DateTimeFormatter

@Composable private fun SportIcon(name:String,ink:Color){
    val iconSize=Modifier.size(26.dp)
    if(name=="Walking" || name=="Strength"){
        Icon(painterResource(if(name=="Walking")R.drawable.symbol_directions_walk else R.drawable.symbol_fitness_center),null,iconSize,tint=ink)
        return
    }
    Canvas(iconSize){
        val u=this.size.width/24
        fun point(x:Int,y:Int)=Offset(x*u,y*u)
        fun line(a:Int,b:Int,c:Int,d:Int)=drawLine(ink,point(a,b),point(c,d),2*u,StrokeCap.Round)
        when(name){
            "Overview" -> {line(5,19,5,12);line(12,19,12,4);line(19,19,19,8)}
            "Running" -> {drawCircle(ink,2*u,point(15,3));line(12,7,9,13);line(9,13,15,16);line(15,16,15,22);line(10,12,6,18);line(6,18,2,18);line(12,7,7,7);line(7,7,4,10);line(12,7,16,11);line(16,11,21,11)}
            "Cycling" -> {for(x in listOf(5,19))drawCircle(ink,4*u,point(x,16),style=Stroke(1.6f*u));line(5,16,9,9);line(9,9,13,16);line(13,16,5,16);line(13,16,17,9);line(9,9,17,9);line(19,16,16,5);line(16,5,20,5);line(7,6,10,6)}
            else -> for(x in listOf(5,12,19))drawCircle(ink,1.7f*u,point(x,12))
        }
    }
}
@Composable private fun SessionRow(w:Workout,miles:Boolean,rating:WorkoutCheckIn?,open:(String)->Unit){
    val p=LocalPulseStyle.current
    Row(Modifier.fillMaxWidth().lightCard(p,p.primary,20,.12f).clickable{open(w.id)}.padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
        SportIcon(sportOf(w),p.primary)
        Column(Modifier.weight(1f)){
            Text(w.title.takeUnless{it.isBlank() || it.startsWith("Exercise " ) && w.type.startsWith("EXERCISE_")} ?: sportOf(w),fontWeight=FontWeight.SemiBold)
            Text(Instant.ofEpochMilli(w.start).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM · HH:mm"))+" · "+if(w.source=="FIT")"FIT" else "Health Connect",fontSize=11.sp,color=p.muted)
            rating?.let{Text("Effort ${it.effort}/10 · Soreness ${it.soreness}/10",fontSize=11.sp,color=p.muted)}
        }
        Column(horizontalAlignment=Alignment.End){
            Text(trainingTime(w.end-w.start),color=p.primary)
            w.distanceMeters?.let{Text(RunningMetrics.distance(it,miles),fontSize=12.sp)}
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun TrainingDashboard(raw:List<Workout>,ratings:List<WorkoutCheckIn>,onImport:()->Unit,onPermissions:()->Unit,message:String?,busy:Boolean,miles:Boolean,onMiles:(Boolean)->Unit,onMetrics:()->Unit,grants:Set<String>,open:(String)->Unit){
    val p=LocalPulseStyle.current
    val today=LocalDate.now()
    val zone=ZoneId.systemDefault()
    var sport by rememberSaveable{mutableStateOf("Overview")}
    val focus=LocalFocusDate.current
    var lastFocus by rememberSaveable { mutableLongStateOf(focus.toEpochDay()) }
    var week by rememberSaveable(focus){mutableLongStateOf(focus.minusDays(focus.dayOfWeek.value-1L).toEpochDay())}
    var selected by rememberSaveable(focus){mutableIntStateOf(if(focus==today)-1 else focus.dayOfWeek.value-1)}
    var options by rememberSaveable{mutableStateOf(false)}
    var history by rememberSaveable{mutableStateOf(false)}
    var more by remember{mutableStateOf(false)}
    var calendar by remember{mutableStateOf(false)}
    var combine by rememberSaveable{mutableStateOf(true)}
    var sessions by rememberSaveable{mutableStateOf(false)}
    LaunchedEffect(focus) {
        if(lastFocus!=focus.toEpochDay()){
            lastFocus=focus.toEpochDay()
            week=lastFocus-focus.dayOfWeek.value+1
            selected=if(focus==today)-1 else focus.dayOfWeek.value-1
            sport="Overview"
        }
    }
    val start=LocalDate.ofEpochDay(week)
    val dates=(0..6).map{start.plusDays(it.toLong())}
    val index=remember(ratings){ratings.associateBy{it.workoutId}}
    val originals=remember(raw,today){trainingSessions(raw,System.currentTimeMillis(),false)}
    val unique=remember(originals){trainingSessions(originals,System.currentTimeMillis())}
    val rows=remember(originals,unique,combine,sport,start,zone){
        (if(combine)unique else originals).filter{(sport=="Overview" || sportOf(it)==sport) && it.end>start.atStartOfDay(zone).toInstant().toEpochMilli() && it.start<start.plusDays(7).atStartOfDay(zone).toInstant().toEpochMilli()}
    }
    val times=dates.map{date->rows.sumOf{it.elapsedOn(date,zone)}}
    val counts=dates.map{date->rows.count{it.localDay(zone)==date}.toLong()}
    val values=if(sessions)counts else times
    val peak=values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val main=listOf("Overview","Running","Cycling","Walking","Strength")
    fun choose(name:String){sport=name;selected=-1;more=false}
    val fmt=DateTimeFormatter.ofPattern("d MMM")
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        PageHeading("Workouts","TRAINING LOG",modifier=Modifier.weight(1f))
        TextButton(onClick={options=!options}){Text(if(options)"Done" else "Options")}
    }
    if(options || raw.isEmpty()){
        WorkoutAccess(grants,onMetrics)
        Row{Button(onClick=onImport,enabled=!busy){Text(if(busy)"Importing…" else "Import FIT")};TextButton(onClick=onPermissions){Text("Allow exercise")}}
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(!miles,{onMiles(false)},label={Text("Kilometres")});FilterChip(miles,{onMiles(true)},label={Text("Miles")})}
    }
    message?.let{Text(it,color=p.primary)}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
        (main+"More").forEach{name->
            val active=name==sport || name=="More" && sport !in main
            Box(Modifier.weight(1f).heightIn(min=48.dp).background(if(active)p.primary else p.surface,RoundedCornerShape(17.dp)).selectable(active,role=Role.Tab,onClick={if(name=="More")more=true else choose(name)}).semantics{contentDescription="Sport: $name"},contentAlignment=Alignment.Center){
                SportIcon(name,if(active)tileInk(p.primary) else p.muted)
                if(name=="More")DropdownMenu(more,{more=false}){
                    ((originals.map(::sportOf)+"Swimming").distinct()-main.toSet()).sorted().forEach{label->DropdownMenuItem(text={Text(label)},onClick={choose(label)})}
                }
            }
        }
    }
    var records by rememberSaveable { mutableStateOf(false) }
    PulseTabs(listOf("Week","Records"),if(records)"Records" else "Week",{records=it=="Records"},scrollable=false)
    if(records){
        TrainingRecordsPanel(if(combine)unique else originals,sport,today,zone,miles,open)
        return
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
        IconButton(onClick={week-=7;selected=-1},modifier=Modifier.semantics{contentDescription="Previous training week"}){Text("‹",fontSize=26.sp)}
        TextButton(onClick={calendar=true}){Icon(painterResource(R.drawable.symbol_calendar),null,Modifier.size(18.dp));Text("  "+start.format(fmt)+" – "+dates.last().format(DateTimeFormatter.ofPattern("d MMM yyyy")))}
        IconButton(onClick={week+=7;selected=-1},enabled=dates.last()<today,modifier=Modifier.semantics{contentDescription="Next training week"}){Text("›",fontSize=26.sp)}
    }
    if(dates.last()<today)TextButton(onClick={week=today.minusDays(today.dayOfWeek.value-1L).toEpochDay();selected=-1}){Text("This week")}
    if(calendar){
        val picker=rememberDatePickerState(initialSelectedDateMillis=minOf(today,dates.getOrElse(selected){start}).toEpochDay()*86400000L)
        DatePickerDialog(onDismissRequest={calendar=false},confirmButton={TextButton(enabled=picker.selectedDateMillis?.let{it<=today.toEpochDay()*86400000L}==true,onClick={
            picker.selectedDateMillis?.let{val d=Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate();selected=d.dayOfWeek.value-1;week=d.toEpochDay()-selected};calendar=false
        }){Text("Open day")}},dismissButton={TextButton(onClick={calendar=false}){Text("Cancel")}}){DatePicker(picker,showModeToggle=false)}
    }
    val complete=dates.count{it<today}
    val previous=remember(rows,originals,unique,combine,week,sport,complete,zone){
        (if(combine)unique else originals).filter{sport=="Overview" || sportOf(it)==sport}
            .filter{it.start<start.atStartOfDay(zone).toInstant().toEpochMilli() && it.end>start.minusDays(7).atStartOfDay(zone).toInstant().toEpochMilli()}
            .sumOf{w-> dates.take(complete).sumOf{w.elapsedOn(it.minusDays(7),zone)}}
    }
    val reveal=chartEntrance(Triple(sport,week,sessions))
    Column(Modifier.fillMaxWidth().lightCard(p,p.primary,28,.23f).padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Text(sport,modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold)
            TextButton(onClick={sessions=!sessions}){Text(if(sessions)"Sessions ⇄" else "Elapsed time ⇄")}
        }
        Text(if(sessions)"${counts.sum()} sessions" else trainingTime(times.sum()),fontSize=40.sp,fontWeight=FontWeight.Bold,color=p.primary)
        Text("Sessions · ${counts.sum()}    Training days · ${times.count{it>0}}",fontSize=12.sp,color=p.muted)
        if(!sessions && previous>0 && times.take(complete).sum()>0)
            Text("First $complete completed days · ${trainingTime(times.take(complete).sum())} vs ${trainingTime(previous)} recorded last week",fontSize=12.sp,color=p.muted)
        Row(Modifier.fillMaxWidth()){
            dates.forEachIndexed{i,date->
                val value=values[i]
                val label=if(sessions)"$value sessions" else trainingTime(value)
                Column(Modifier.weight(1f).selectable(selected==i,enabled=date<=today,onClick={selected=if(selected==i)-1 else i}).semantics{contentDescription="Training $date, "+if(date>today)"future" else label},horizontalAlignment=Alignment.CenterHorizontally){
                    Box(Modifier.height(105.dp),contentAlignment=Alignment.BottomCenter){
                        if(date<=today)Box(Modifier.width(18.dp).height((if(value==0L)3f else 5f+95f*reveal*(value.toFloat()/peak)).dp).background(Brush.verticalGradient(if(value==0L)listOf(p.muted,p.muted) else if(selected<0 || selected==i)listOf(p.primary,p.violet.copy(.64f)) else listOf(p.primary.copy(.35f),p.violet.copy(.16f))),RoundedCornerShape(10.dp)))
                    }
                    Text(date.format(DateTimeFormatter.ofPattern("EEE")).take(2),color=if(selected==i)p.primary else p.muted,fontSize=12.sp,modifier=Modifier.padding(top=8.dp))
                }
            }
        }
        if(selected>=0)Text(dates[selected].format(fmt)+" · "+trainingTime(times[selected])+" · ${counts[selected]} starts",color=p.primary)
        if(sport=="Overview" && rows.isNotEmpty()){
            val mix=rows.groupBy(::sportOf).mapValues{(_,group)->group.sumOf{w->dates.sumOf{w.elapsedOn(it,zone)}}}.entries.sortedByDescending{it.value}
            Row(Modifier.fillMaxWidth().padding(top=8.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                mix.forEachIndexed{i,e->Box(Modifier.weight(e.value.toFloat().coerceAtLeast(1f)).height(7.dp).background(listOf(p.primary,p.warm,p.violet,p.secondary)[i%4],RoundedCornerShape(4.dp)))}
            }
            Text(mix.joinToString("  ·  "){it.key+" "+trainingTime(it.value)},fontSize=12.sp)
        }
    }
    if(unique.size<originals.size)TextButton(onClick={combine=!combine}){Text(if(combine)"Similar FIT + Health Connect sessions grouped · Separate" else "Counting both sources · Group matches")}
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Text(if(selected<0)"Recent sessions" else dates[selected].format(fmt),fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
        TextButton(onClick={history=true}){Text("History ›")}
    }
    val visible=if(selected<0)rows.take(3) else rows.filter{it.elapsedOn(dates[selected],zone)>0}
    if(visible.isEmpty())Text(if(raw.isEmpty())"No sessions imported yet. Check exercise sharing or import a FIT file." else "No matching sessions. Try another sport or date.",color=p.muted)
    visible.forEach{SessionRow(it,miles,index[it.id],open)}
    TrainingProgress(if(combine)unique else originals,start,zone,sport,miles,open) {
        week=it.toEpochDay()
        selected=-1
    }
    if(history)Dialog(onDismissRequest={history=false},properties=DialogProperties(usePlatformDefaultWidth=false)){
        Surface(Modifier.fillMaxSize(),color=p.background){
            Column(Modifier.safeDrawingPadding().padding(16.dp)){
                TextButton(onClick={history=false}){Text("‹ Workouts")}
                Text("History",fontSize=28.sp,fontWeight=FontWeight.Bold)
                var query by rememberSaveable{mutableStateOf("")}
                OutlinedTextField(query,{query=it},label={Text("Search sport, title or source")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Text("All dates · original imports",fontSize=12.sp,color=p.muted,modifier=Modifier.padding(vertical=10.dp))
                val matches=remember(originals,query){originals.filter{(it.title+" "+sportOf(it)+" "+it.source.replace('_',' ')).contains(query.trim(),true)}}
                if(matches.isEmpty())Text("No matching workouts")
                LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){
                    matches.groupBy{YearMonth.from(it.localDay(zone))}.forEach{(month,group)->
                        item{Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),color=p.primary)}
                        items(group,key={it.id}){SessionRow(it,miles,index[it.id],open)}
                    }
                }
            }
        }
    }
}
