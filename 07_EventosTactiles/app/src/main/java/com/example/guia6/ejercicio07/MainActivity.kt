package com.example.guia6.ejercicio07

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
        zona.setOnTouchListener { vista, evento ->
            salida.text = when (evento.actionMasked) {
                MotionEvent.ACTION_DOWN -> "Pulsación iniciada"
                MotionEvent.ACTION_MOVE -> "Desplazando el dedo"
                MotionEvent.ACTION_UP -> "Pulsación finalizada"
                MotionEvent.ACTION_CANCEL -> "Pulsación cancelada"
                else -> salida.text
            }
            if (evento.actionMasked == MotionEvent.ACTION_UP) vista.performClick()
            true
        }
    }

}
