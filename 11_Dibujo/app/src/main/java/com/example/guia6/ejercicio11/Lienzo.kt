package com.example.guia6.ejercicio11

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
class Lienzo(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private data class Trazo(val camino: Path, val color: Int)
    private val trazos = mutableListOf<Trazo>()
    private val activos = mutableMapOf<Int, Trazo>()
    private val colores = intArrayOf(Color.BLUE, Color.RED, Color.rgb(0, 135, 60), Color.MAGENTA, Color.rgb(220, 120, 0))
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 9f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    fun limpiar() { trazos.clear(); activos.clear(); invalidate() }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        trazos.forEach { pincel.color = it.color; canvas.drawPath(it.camino, pincel) }
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val i = event.actionIndex
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (activos.isEmpty()) {
                    val id = event.getPointerId(i)
                    val color = colores.firstOrNull { c -> activos.values.none { it.color == c } } ?: Color.HSVToColor(floatArrayOf((id * 47f) % 360f, 0.8f, 0.8f))
                    val camino = Path().apply { moveTo(event.getX(i), event.getY(i)); lineTo(event.getX(i)+0.1f, event.getY(i)+0.1f) }
                    val trazo = Trazo(camino, color)
                    trazos.add(trazo); activos[id] = trazo
                }
            }
            MotionEvent.ACTION_MOVE -> for (p in 0 until event.pointerCount) {
                activos[event.getPointerId(p)]?.camino?.lineTo(event.getX(p), event.getY(p))
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                activos.remove(event.getPointerId(i))?.camino?.lineTo(event.getX(i), event.getY(i))
                if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
            }
            MotionEvent.ACTION_CANCEL -> activos.clear()
        }
        invalidate()
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
