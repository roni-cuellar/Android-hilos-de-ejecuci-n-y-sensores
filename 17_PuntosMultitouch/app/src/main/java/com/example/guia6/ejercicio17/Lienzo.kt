package com.example.guia6.ejercicio17

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
class Lienzo(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private data class Punto(var x: Float, var y: Float, val color: Int)
    private val puntos = mutableMapOf<Int, Punto>()
    private val colores = intArrayOf(Color.BLUE, Color.RED, Color.GREEN, Color.MAGENTA, Color.CYAN, Color.rgb(230,120,0))
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        puntos.values.forEach { pincel.color = it.color; canvas.drawCircle(it.x,it.y,35f,pincel) }
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val i = e.actionIndex
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val id = e.getPointerId(i)
                val color = colores.firstOrNull { c -> puntos.values.none { it.color == c } } ?: Color.rgb((id*59)%256,(id*97)%256,(id*37)%256)
                puntos[id] = Punto(e.getX(i),e.getY(i),color)
            }
            MotionEvent.ACTION_MOVE -> for (p in 0 until e.pointerCount) { puntos[e.getPointerId(p)]?.apply { x=e.getX(p); y=e.getY(p) } }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> { puntos.remove(e.getPointerId(i)); if(e.actionMasked==MotionEvent.ACTION_UP) performClick() }
            MotionEvent.ACTION_CANCEL -> puntos.clear()
        }
        invalidate(); return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
