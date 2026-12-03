package com.example.guia6.ejercicio18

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
        var previoAngulo = 0f; var previaDistancia = 1f
        var previoX = 0f; var previoY = 0f
        var id1 = -1; var id2 = -1
        fun actualizarReferencia(e: MotionEvent, excluir: Int = -1) {
            val indices = (0 until e.pointerCount).filter { it != excluir }
            id1 = indices.getOrNull(0)?.let { e.getPointerId(it) } ?: -1
            id2 = indices.getOrNull(1)?.let { e.getPointerId(it) } ?: -1
            if (indices.isNotEmpty()) {
                val a = indices[0]
                if (indices.size >= 2) {
                    val b = indices[1]; val dx = e.getX(b)-e.getX(a); val dy = e.getY(b)-e.getY(a)
                    previoAngulo = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    previaDistancia = hypot(dx,dy).coerceAtLeast(1f)
                    previoX = (e.getX(a)+e.getX(b))/2; previoY = (e.getY(a)+e.getY(b))/2
                } else { previoX = e.getX(a); previoY = e.getY(a) }
            }
        }
        zona.setOnTouchListener { vista, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> actualizarReferencia(e)
                MotionEvent.ACTION_POINTER_UP -> actualizarReferencia(e, e.actionIndex)
                MotionEvent.ACTION_MOVE -> {
                    val a = e.findPointerIndex(id1); val b = e.findPointerIndex(id2)
                    if (a >= 0 && b >= 0) {
                        val dx = e.getX(b)-e.getX(a); val dy = e.getY(b)-e.getY(a)
                        val angulo = Math.toDegrees(atan2(dy.toDouble(),dx.toDouble())).toFloat()
                        // Normalizar el cambio para evitar saltos al cruzar ±180°.
                        val cambio = (angulo-previoAngulo+540f)%360f-180f
                        imagen.rotation = (imagen.rotation + cambio)%360f
                        val distancia = hypot(dx,dy).coerceAtLeast(1f)
                        val x = (e.getX(a)+e.getX(b))/2; val y = (e.getY(a)+e.getY(b))/2
                        val escala = (imagen.scaleX * distancia/previaDistancia).coerceIn(0.5f, 4f)
                        imagen.scaleX = escala; imagen.scaleY = escala
                        imagen.translationX += x-previoX; imagen.translationY += y-previoY
                        previoAngulo = angulo; previaDistancia = distancia; previoX = x; previoY = y
                    } else if (a >= 0) {
                        imagen.translationX += e.getX(a)-previoX; imagen.translationY += e.getY(a)-previoY
                        previoX = e.getX(a); previoY = e.getY(a)
                    }
                    salida.text = "Ángulo: %.1f° | Escala: %.2f".format(imagen.rotation, imagen.scaleX)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { id1 = -1; id2 = -1; if (e.actionMasked == MotionEvent.ACTION_UP) vista.performClick() }
            }
            true
        }
    }

}
