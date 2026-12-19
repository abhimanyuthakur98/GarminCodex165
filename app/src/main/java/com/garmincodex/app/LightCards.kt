package com.garmincodex.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp

internal fun Modifier.lightCard(p:PulseStyle,accent:Color,radius:Int=26,intensity:Float=.18f):Modifier {
    val shape=RoundedCornerShape(radius.dp)
    return clip(shape).background(p.surface).drawWithCache {
        val glow=Brush.radialGradient(listOf(accent.copy(alpha=intensity),accent.copy(alpha=0f)),
            Offset(size.width*.87f,size.height*.88f),maxOf(1f,size.minDimension*1.03f))
        val haze=Brush.verticalGradient(listOf(Color.White.copy(.035f),Color.Transparent,Color.Black.copy(.23f)))
        onDrawBehind { drawRect(haze);drawRect(glow) }
    }.border(1.dp,Color.White.copy(.075f),shape)
}

@Composable internal fun GoalGauge(progress:Float?,ink:Color,steps:Boolean) {
    Canvas(Modifier.fillMaxWidth().height(32.dp)) {
        val f=progress?.coerceIn(0f,1f) ?: 0f
        val w=size.width
        val h=size.height
        val track=Color.White.copy(.12f)
        if(steps) {
            val pitch=w/10
            repeat(10) { i ->
                val x=i*pitch
                val width=pitch*.77f
                val height=h*(.45f+i*.055f)
                val top=h-height
                val r=CornerRadius(3.dp.toPx())
                drawRoundRect(track,Offset(x,top),Size(width,height),r)
                val fill=(10*f-i).coerceIn(0f,1f)
                if(fill>0) {
                    drawCircle(ink.copy(.05f),pitch,Offset(x+width/2,h*.62f))
                    clipRect(top=h-height*fill) {
                        drawRoundRect(Brush.verticalGradient(listOf(lerp(ink,Color.White,.45f),ink,lerp(ink,Color.Blue,.45f)),top,h),Offset(x,top),Size(width,height),r)
                    }
                }
            }
        } else {
            val inset=6.dp.toPx()
            fun point(t:Float)=Offset(inset+t*(w-2*inset),h*(.79f-2.1f*t*(1f-t)))
            fun curve(t:Float)=Path().apply {
                moveTo(inset,h*.79f)
                val end=point(t)
                quadraticBezierTo(inset+(w-2*inset)*t/2,h*(.79f-1.05f*t),end.x,end.y)
            }
            fun stroke(width:Float)=Stroke(width.dp.toPx(),cap=StrokeCap.Round)
            drawPath(curve(1f),track,style=stroke(6f))
            if(f>0) {
                val path=curve(f)
                drawPath(path,ink.copy(.13f),style=stroke(16f))
                drawPath(path,Brush.horizontalGradient(listOf(Color(0xFFFF486D),ink,Color(0xFFFFDA72))),style=stroke(6f))
                drawCircle(Brush.radialGradient(listOf(ink,Color.Transparent),point(f),h*.6f),h*.6f,point(f))
                drawCircle(Color.White,4.dp.toPx(),point(f))
            }
        }
    }
}
