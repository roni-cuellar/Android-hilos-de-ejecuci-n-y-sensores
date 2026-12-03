package com.example.guia6.ejercicio06

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {
    private var tarea: Job? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val salida = findViewById<TextView>(R.id.salida)
        val iniciar = findViewById<Button>(R.id.iniciar)
        val detener = findViewById<Button>(R.id.detener)
        detener.isEnabled = false
        iniciar.setOnClickListener {
            iniciar.isEnabled = false; detener.isEnabled = true
            tarea = lifecycleScope.launch {
                while (isActive) {
                    val valor = kotlin.random.Random.nextDouble(0.0, 100.0)
                    salida.text = "Lectura simulada: %.2f".format(valor)
                    delay(500)
                }
            }
        }
        detener.setOnClickListener {
            tarea?.cancel(); tarea = null
            salida.text = "Sensor detenido"
            iniciar.isEnabled = true; detener.isEnabled = false
        }
    }

}
