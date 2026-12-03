package com.example.guia6.ejercicio15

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
        val salida = findViewById<TextView>(R.id.salida)
        var escala = 1f
        val detector = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(d: ScaleGestureDetector): Boolean {
                escala = (escala * d.scaleFactor).coerceIn(0.5f, 4f)
                imagen.scaleX = escala; imagen.scaleY = escala
                salida.text = "Escala: %.2f".format(escala)
                return true
            }
        })
        findViewById<View>(R.id.zona).setOnTouchListener { vista, evento ->
            detector.onTouchEvent(evento)
            if (evento.actionMasked == MotionEvent.ACTION_UP) vista.performClick()
            true
        }
    }

}
