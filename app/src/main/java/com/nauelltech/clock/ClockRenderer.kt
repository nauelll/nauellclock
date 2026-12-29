package com.nauelltech.clock

import android.graphics.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ClockRenderer {
    private const val W = 720
    private const val H = 960
    private val white = Color.rgb(244, 244, 238)
    private val muted = Color.rgb(160, 164, 170)

    fun render(): Bitmap {
        val bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        p.shader = LinearGradient(80f, 70f, 650f, 900f,
            intArrayOf(Color.rgb(10,10,12), Color.rgb(48,48,52), Color.rgb(5,5,7)), null, Shader.TileMode.CLAMP)
        c.drawRoundRect(62f,55f,658f,905f,112f,112f,p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 9f
        p.color = Color.rgb(88,88,92)
        c.drawRoundRect(76f,68f,644f,892f,100f,100f,p)
        p.style = Paint.Style.FILL

        p.shader = LinearGradient(0f,0f,40f,0f,intArrayOf(Color.DKGRAY,Color.LTGRAY,Color.rgb(25,25,27)),null,Shader.TileMode.CLAMP)
        c.drawRoundRect(39f,335f,76f,425f,15f,15f,p)
        c.drawRoundRect(39f,540f,76f,630f,15f,15f,p)
        c.drawRoundRect(644f,335f,681f,425f,15f,15f,p)
        c.drawRoundRect(644f,540f,681f,630f,15f,15f,p)
        p.shader = null

        p.setShadowLayer(20f,0f,8f,Color.BLACK)
        p.color = Color.BLACK
        c.drawRoundRect(104f,112f,616f,848f,58f,58f,p)
        p.clearShadowLayer()

        val now = Date()
        val time = SimpleDateFormat("HH:mm",Locale.getDefault()).format(now)
        val date = SimpleDateFormat("dd·MM·ss",Locale.getDefault()).format(now)
        val day = SimpleDateFormat("EEE",Locale("id","ID")).format(now).uppercase(Locale.ROOT)

        drawCapsule(c,p,164f,178f,252f,222f,"24H")
        drawCapsule(c,p,270f,178f,360f,222f,"SIG")
        drawCapsule(c,p,164f,238f,252f,282f,"◉")
        drawCapsule(c,p,270f,238f,360f,282f,day)
        p.color = muted
        p.textAlign = Paint.Align.RIGHT
        p.typeface = Typeface.create("sans-serif-medium",Typeface.NORMAL)
        p.textSize = 22f
        c.drawText("NAUELL",560f,210f,p)
        p.textSize = 17f
        c.drawText("CLOCK",560f,240f,p)

        val chars = time.toCharArray()
        val dw = 88f
        val dh = 188f
        val gap = 18f
        val colonW = 24f
        val total = dw*4f + gap*3f + colonW + 16f
        var x = (W-total)/2f
        val y = 360f
        for (ch in chars) {
            if (ch == ':') {
                p.color = white
                c.drawRoundRect(x+5f,y+52f,x+17f,y+66f,4f,4f,p)
                c.drawRoundRect(x+5f,y+124f,x+17f,y+138f,4f,4f,p)
                x += colonW+16f
            } else {
                drawDigit(c,p,ch-'0',x,y,dw,dh,white,17f)
                x += dw+gap
            }
        }

        p.color = white
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create("sans-serif",Typeface.BOLD)
        p.textSize = 18f
        c.drawText("DATE  /  SECOND",360f,690f,p)
        drawSmallDigitalText(c,p,date,360f,790f)

        p.color = Color.rgb(75,75,78)
        p.strokeWidth = 2f
        c.drawLine(160f,720f,560f,720f,p)
        p.color = Color.rgb(105,105,110)
        p.textSize = 13f
        p.typeface = Typeface.create("sans-serif",Typeface.NORMAL)
        c.drawText("N A U E L L   T E C H",360f,825f,p)
        return bitmap
    }

    private fun drawCapsule(c:Canvas,p:Paint,l:Float,t:Float,r:Float,b:Float,label:String) {
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = Color.rgb(220,220,215)
        c.drawRoundRect(l,t,r,b,22f,22f,p)
        p.style = Paint.Style.FILL
        p.color = white
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create("sans-serif-condensed",Typeface.BOLD)
        p.textSize = 20f
        c.drawText(label,(l+r)/2f,t+29f,p)
    }

    private fun drawDigit(c:Canvas,p:Paint,value:Int,x:Float,y:Float,w:Float,h:Float,color:Int,thick:Float) {
        val masks = intArrayOf(0b0111111,0b0000110,0b1011011,0b1001111,0b1100110,
            0b1101101,0b1111101,0b0000111,0b1111111,0b1101111)
        val mask = masks[value.coerceIn(0,9)]
        val t = thick
        val mid = h/2f
        val segs = arrayOf(
            floatArrayOf(x+t,y,x+w-t,y+t,x+w-2*t,y+2*t,x+2*t,y+2*t),
            floatArrayOf(x+w-t,y+t,x+w,y+2*t,x+w,mid-t,x+w-t,mid),
            floatArrayOf(x+w-t,mid+2f,x+w,mid+t,x+w,y+h-2*t,x+w-t,y+h-t,x+w-2*t,y+h-2*t),
            floatArrayOf(x+2*t,y+h-2*t,x+w-2*t,y+h-2*t,x+w-t,y+h-t,x+w-t,y+h,x+t,y+h),
            floatArrayOf(x,mid+t,x+t,mid+2f,x+2*t,y+h-2*t,x+t,y+h-t,x,y+h-2*t),
            floatArrayOf(x,y+2*t,x+t,y+t,x+2*t,mid,x+t,mid-t,x,mid-2*t),
            floatArrayOf(x+2*t,mid-t,x+w-2*t,mid-t,x+w-t,mid,x+w-2*t,mid+t,x+2*t,mid+t,x+t,mid)
        )
        p.color = color
        p.style = Paint.Style.FILL
        for (i in 0..6) if ((mask and (1 shl i)) != 0) {
            val a = segs[i]
            val path = Path().apply {
                moveTo(a[0],a[1])
                var j=2
                while (j<a.size) { lineTo(a[j],a[j+1]); j+=2 }
                close()
            }
            c.drawPath(path,p)
        }
    }

    private fun drawSmallDigitalText(c:Canvas,p:Paint,value:String,centerX:Float,baseline:Float) {
        val cw=43f
        val gap=10f
        val total=value.length*cw+(value.length-1)*gap
        var x=centerX-total/2f
        for (ch in value) {
            when(ch) {
                in '0'..'9' -> drawDigit(c,p,ch-'0',x,baseline-65f,cw,65f,white,8f)
                '·' -> { p.color=white; c.drawCircle(x+cw/2f,baseline-31f,4f,p) }
            }
            x += cw+gap
        }
    }
}
