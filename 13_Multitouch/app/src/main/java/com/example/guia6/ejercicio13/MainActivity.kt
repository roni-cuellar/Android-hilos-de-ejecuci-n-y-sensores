package com.example.guia6.ejercicio13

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
            // ACTION_POINTER_UP aún contiene el puntero que acaba de soltarse.
            val activos = (0 until evento.pointerCount).filter { i ->
                evento.actionMasked != MotionEvent.ACTION_CANCEL && evento.actionMasked != MotionEvent.ACTION_UP &&
                    !(evento.actionMasked == MotionEvent.ACTION_POINTER_UP && i == evento.actionIndex)
            }
            salida.text = "Dedos: ${activos.size}\n" + activos.joinToString("\n") { i ->
                "ID ${evento.getPointerId(i)}: X %.1f / Y %.1f".format(evento.getX(i), evento.getY(i))
            }
            if (evento.actionMasked == MotionEvent.ACTION_UP) vista.performClick()
            true
        }
    }

}
