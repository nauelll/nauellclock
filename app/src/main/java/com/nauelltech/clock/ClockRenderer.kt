package com.nauelltech.clock

import android.graphics.*
import java.util.Calendar
import kotlin.math.*

object ClockRenderer {
    private const val N = 720
    private val gold = Color.rgb(231, 185, 75)
    private val paleGold = Color.rgb(255, 224, 133)
    fun render(): Bitmap {
        val b = Bitmap.createBitmap(N, N, Bitmap.Config.ARGB_8888)
        val c = Canvas(b); val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val cx = N/2f; val cy = N/2f
        p.color = Color.argb(90,0,0,0); c.drawCircle(cx,cy+8f,346f,p)
        p.shader = RadialGradient(cx-65,cy-75,420f,
            intArrayOf(Color.rgb(255,232,153),Color.rgb(150,99,25),Color.rgb(245,205,99),Color.rgb(75,43,12)),
            floatArrayOf(0f,.35f,.78f,1f),Shader.TileMode.CLAMP)
        c.drawCircle(cx,cy,350f,p); p.shader=null
        p.style=Paint.Style.STROKE; p.strokeWidth=9f; p.color=Color.rgb(255,226,139); c.drawCircle(cx,cy,337f,p)
        p.style=Paint.Style.FILL
        p.shader=RadialGradient(cx-60,cy-80,330f,intArrayOf(Color.rgb(35,74,157),Color.rgb(7,25,76),Color.rgb(3,12,42)),null,Shader.TileMode.CLAMP)
        c.drawCircle(cx,cy,322f,p); p.shader=null
        for(i in 0 until 16) {
            c.save(); c.rotate(i*22.5f,cx,cy)
            p.color=if(i%2==0) Color.argb(85,68,119,207) else Color.argb(65,40,91,177)
            val path=Path().apply {
                moveTo(cx,cy-38f); cubicTo(cx-25,cy-100,cx-18,cy-160,cx,cy-204)
                cubicTo(cx+18,cy-160,cx+25,cy-100,cx,cy-38); close()
            }
            c.drawPath(path,p); c.restore()
        }
        p.color=gold; p.strokeWidth=5f
        for(i in 0 until 60) {
            val a=Math.toRadians(i*6.0-90)
            val r1=if(i%5==0) 282f else 294f
            c.drawLine(cx+cos(a).toFloat()*r1,cy+sin(a).toFloat()*r1,
                cx+cos(a).toFloat()*314f,cy+sin(a).toFloat()*314f,p)
        }
        val romans=arrayOf("XII","I","II","III","IV","V","VI","VII","VIII","IX","X","XI")
        p.typeface=Typeface.create("serif",Typeface.BOLD); p.textAlign=Paint.Align.CENTER
        p.textSize=54f; p.setShadowLayer(3f,2f,3f,Color.BLACK)
        for(i in 0..11) {
            val a=Math.toRadians(i*30.0-90); val r=250f
            p.color=paleGold
            c.drawText(romans[i],cx+cos(a).toFloat()*r,cy+sin(a).toFloat()*r+18f,p)
        }
        p.clearShadowLayer()
        val now=Calendar.getInstance()
        val sec=now.get(Calendar.SECOND)
        val min=now.get(Calendar.MINUTE)+sec/60f
        val hour=(now.get(Calendar.HOUR)%12)+min/60f
        fun hand(angle: Float,length: Float,width: Float) {
            c.save(); c.rotate(angle,cx,cy)
            p.color=Color.rgb(87,53,12); p.strokeWidth=width+8; p.strokeCap=Paint.Cap.ROUND
            c.drawLine(cx,cy+22,cx,cy-length,p)
            p.color=paleGold; p.strokeWidth=width
            c.drawLine(cx,cy+18,cx,cy-length,p)
            val tip=Path().apply { moveTo(cx,cy-length-20); lineTo(cx-13,cy-length+15); lineTo(cx,cy-length+35); lineTo(cx+13,cy-length+15); close() }
            p.style=Paint.Style.FILL; c.drawPath(tip,p); c.restore()
        }
        hand(hour*30f,165f,15f); hand(min*6f,235f,10f)
        val a=Math.toRadians(sec*6.0-90)
        p.color=Color.rgb(255,220,120); p.strokeWidth=3f
        c.drawLine(cx,cy,cx+cos(a).toFloat()*270f,cy+sin(a).toFloat()*270f,p)
        p.color=Color.rgb(91,54,12); c.drawCircle(cx,cy,27f,p)
        p.shader=RadialGradient(cx-7,cy-8,30f,intArrayOf(Color.WHITE,paleGold,gold),null,Shader.TileMode.CLAMP)
        c.drawCircle(cx,cy,18f,p); p.shader=null
        return b
    }
}
