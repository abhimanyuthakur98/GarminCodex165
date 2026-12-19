package com.garmincodex.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*

internal class CardOrigin {
    var rect:Rect?=null
    fun take():Rect?=rect.also { rect=null }
}
internal val LocalCardOrigin=staticCompositionLocalOf<CardOrigin?> { null }

internal class CardAnchor(private val origin:CardOrigin?) {
    private var bounds:LayoutCoordinates?=null
    val modifier=Modifier.onGloballyPositioned { bounds=it }
    fun open(action:()->Unit) {
        origin?.rect=bounds?.takeIf { it.isAttached }?.boundsInWindow()?.takeUnless { it.isEmpty }
        action()
    }
}

@Composable internal fun rememberAnchor():CardAnchor {
    val origin=LocalCardOrigin.current
    return remember(origin) { CardAnchor(origin) }
}

internal fun expansionRect(start:Rect,size:Size,t:Float):Rect =
    androidx.compose.ui.geometry.lerp(start,Rect(Offset.Zero,size),t.coerceIn(0f,1f))

@Composable internal fun MetricWindow(kind:String,origin:Rect?,onClose:()->Unit,content:@Composable (()->Unit)->Unit) {
    val p=LocalPulseStyle.current
    val accent=when(kind) {
        "calories","strain","energy" -> p.warm
        "sleep" -> p.violet
        "hr","hrv","resting" -> Color(0xFFFF759C)
        "recovery" -> p.secondary
        else -> p.primary
    }
    val progress=remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    val close:()->Unit={ closing=true }
    val finish by rememberUpdatedState(onClose)
    LaunchedEffect(closing) {
        progress.animateTo(if(closing)0f else 1f,tween(if(closing)285 else 395,easing=CubicBezierEasing(.25f,.05f,.1f,1f)))
        if(closing)finish()
    }
    Dialog(onDismissRequest=close,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
        val window=(LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(window) {
            window?.setDimAmount(0f)
            window?.setWindowAnimations(0)
            onDispose {}
        }
        Box(Modifier.fillMaxSize().drawWithContent {
            val t=progress.value
            val start=origin ?: Rect(0f,size.height*.72f,size.width,size.height)
            val bounds=expansionRect(start,size,t)
            val path=Path().apply { addRoundRect(RoundRect(bounds,CornerRadius(24.dp.toPx()*(1-t)))) }
            drawRect(Color.Black.copy(alpha=.42f*t))
            clipPath(path) {
                drawRect(p.background.copy(alpha=(t*4).coerceAtMost(1f)))
                drawRect(Brush.verticalGradient(listOf(accent.copy(alpha=.24f*t),Color.Transparent),bounds.top,bounds.top+bounds.height*.58f))
                this@drawWithContent.drawContent()
            }
        }) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                val t=progress.value
                alpha=((t-.12f)/.88f).coerceIn(0f,1f)
                translationY=(origin?.top ?: size.height*.72f)*(1-t)
                translationX=(origin?.left ?: 0f)*(1-t)
                transformOrigin=TransformOrigin(0f,0f)
                scaleX=.83f+.17f*t
                scaleY=scaleX
            }) { content(close) }
        }
    }
}

