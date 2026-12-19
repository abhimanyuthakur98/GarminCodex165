package com.garmincodex.app

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.InputStream

internal data class SetupBackup(
    val goals:PersonalGoals,val dashboard:DashboardPreferences,val colour:String,
    val source:String,val miles:Boolean,val sleepNeed:Int,val maximumHr:Int,val restingHr:Int
) {
    fun validate() {
        goals.validate()
        require(sleepNeed in 300..720 && maximumHr in 100..230 && restingHr in 30..100 && maximumHr>restingHr)
        require(PulseStyle.fromId(colour).name==colour)
        require(source.length<=255 && (source.isEmpty() || source.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)*"))))
        require(dashboard.startPage in 0..5)
        require(dashboard.order.distinct().size==dashboard.order.size && dashboard.order.all{it in DashboardPreferences.CARDS})
        require(dashboard.homeOrder.distinct().size==dashboard.homeOrder.size && dashboard.homeOrder.all{it in DashboardPreferences.HOME_CARDS})
        require(dashboard.hidden.all{it in DashboardPreferences.CARDS} && dashboard.homeHidden.all{it in DashboardPreferences.HOME_CARDS})
    }
    fun encode():String {
        validate()
        return JSONObject().put("format","pulse-settings").put("version",1)
            .put("goals",JSONObject().put("steps",goals.steps).put("activeCalories",goals.activeCalories).put("age",goals.age ?: JSONObject.NULL).put("wakeMinute",goals.wakeMinute))
            .put("layout",JSONObject().put("order",JSONArray(dashboard.order)).put("hidden",JSONArray(dashboard.hidden.toList())).put("startPage",dashboard.startPage).put("homeOrder",JSONArray(dashboard.homeOrder)).put("homeHidden",JSONArray(dashboard.homeHidden.toList())))
            .put("colour",colour).put("source",source).put("miles",miles).put("sleepNeed",sleepNeed).put("maximumHr",maximumHr).put("restingHr",restingHr).toString(2)
    }
    companion object {
        const val MAX_BYTES=65536
        fun read(input:InputStream):SetupBackup {
            val output=java.io.ByteArrayOutputStream()
            val buffer=ByteArray(4096)
            while(true) {val count=input.read(buffer);if(count<0)break;require(output.size()+count<=MAX_BYTES){"Settings file is too large"};output.write(buffer,0,count)}
            return decode(output.toString(Charsets.UTF_8.name()))
        }
        fun decode(text:String):SetupBackup {
            require(text.toByteArray(Charsets.UTF_8).size<=MAX_BYTES)
            val tokener=JSONTokener(text)
            val root=tokener.nextValue() as? JSONObject ?: error("Not a settings backup")
            require(tokener.nextClean()=='\u0000')
            require(root.get("format")=="pulse-settings" && root.int("version")==1){"Unsupported settings backup"}
            val goals=root.getJSONObject("goals");val layout=root.getJSONObject("layout")
            val value=SetupBackup(PersonalGoals(goals.int("steps"),goals.int("activeCalories"),if(goals.has("age") && goals.isNull("age"))null else goals.int("age"),goals.int("wakeMinute")),
                DashboardPreferences(layout.strings("order"),layout.strings("hidden").toSet(),layout.int("startPage"),layout.strings("homeOrder"),layout.strings("homeHidden").toSet()),
                root.get("colour") as String,root.get("source") as String,root.get("miles") as Boolean,root.int("sleepNeed"),root.int("maximumHr"),root.int("restingHr"))
            value.validate()
            return value.copy(dashboard=value.dashboard.normalized())
        }
        private fun JSONObject.int(key:String):Int {
            val value=get(key)
            require(value is Int || value is Long)
            val number=(value as Number).toLong();require(number in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong())
            return number.toInt()
        }
        private fun JSONObject.strings(key:String):List<String> {
            val array=getJSONArray(key);require(array.length()<=32)
            return (0 until array.length()).map{array.get(it) as String}
        }
    }
}
