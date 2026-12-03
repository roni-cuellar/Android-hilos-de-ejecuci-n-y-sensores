package com.example.guia6.ejercicio16

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val imagen = findViewById<ImageView>(R.id.imagen)
        val zona = findViewById<View>(R.id.zona)
        val salida = findViewById<TextView>(R.id.salida)
        var previoAngulo = 0f
        var id1 = -1; var id2 = -1
        fun actualizarReferencia(e: MotionEvent, excluir: Int = -1) {
            val indices = (0 until e.pointerCount).filter { it != excluir }
            id1 = indices.getOrNull(0)?.let { e.getPointerId(it) } ?: -1
            id2 = indices.getOrNull(1)?.let { e.getPointerId(it) } ?: -1
            if (indices.size >= 2) previoAngulo = anguloEntre(e, indices[0], indices[1])
        }
        zona.setOnTouchListener { vista, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> actualizarReferencia(e)
                MotionEvent.ACTION_POINTER_UP -> actualizarReferencia(e, e.actionIndex)
                MotionEvent.ACTION_MOVE -> {
                    val a = e.findPointerIndex(id1); val b = e.findPointerIndex(id2)
                    if (a >= 0 && b >= 0) {
                        val angulo = anguloEntre(e, a, b)
                        // Normalizar el cambio para evitar saltos al cruzar ±180°.
                        val cambio = (angulo-previoAngulo+540f)%360f-180f
                        imagen.rotation = (imagen.rotation + cambio)%360f
                        previoAngulo = angulo
                        salida.text = "Ángulo: %.1f°".format(imagen.rotation)
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { id1 = -1; id2 = -1; if (e.actionMasked == MotionEvent.ACTION_UP) vista.performClick() }
            }
            true
        }
    }

    private fun anguloEntre(evento: MotionEvent, a: Int, b: Int): Float {
        val dx = evento.getX(b) - evento.getX(a)
        val dy = evento.getY(b) - evento.getY(a)
        return Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    }
}
