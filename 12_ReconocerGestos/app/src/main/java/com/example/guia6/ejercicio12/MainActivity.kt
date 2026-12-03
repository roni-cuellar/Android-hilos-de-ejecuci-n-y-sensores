package com.example.guia6.ejercicio12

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
        val salida = findViewById<TextView>(R.id.salida)
        val zona = findViewById<View>(R.id.zona)
        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onSingleTapUp(e: MotionEvent): Boolean { salida.text = "Toque simple (tap)"; return true }
            override fun onLongPress(e: MotionEvent) { salida.text = "Toque prolongado (long press)" }
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                salida.text = "Deslizamiento rápido (fling)"; return true
            }
        })
        zona.setOnTouchListener { vista, evento ->
            detector.onTouchEvent(evento)
            if (evento.actionMasked == MotionEvent.ACTION_UP) vista.performClick()
            true
        }
    }

}
