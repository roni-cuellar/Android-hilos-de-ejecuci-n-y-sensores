package com.example.guia6.ejercicio10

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
        val zona = findViewById<FrameLayout>(R.id.zona)
        val imagen = findViewById<ImageView>(R.id.imagen)
        var dx = 0f; var dy = 0f
        imagen.setOnTouchListener { vista, evento ->
            when (evento.actionMasked) {
                MotionEvent.ACTION_DOWN -> { dx = evento.rawX - vista.x; dy = evento.rawY - vista.y }
                MotionEvent.ACTION_MOVE -> {
                    vista.x = (evento.rawX - dx).coerceIn(0f, (zona.width - vista.width).coerceAtLeast(0).toFloat())
                    vista.y = (evento.rawY - dy).coerceIn(0f, (zona.height - vista.height).coerceAtLeast(0).toFloat())
                }
                MotionEvent.ACTION_UP -> vista.performClick()
            }
            true
        }
    }

}
