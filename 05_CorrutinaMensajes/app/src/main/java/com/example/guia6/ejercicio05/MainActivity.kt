package com.example.guia6.ejercicio05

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val boton = findViewById<Button>(R.id.iniciar)
        val salida = findViewById<TextView>(R.id.salida)
        boton.setOnClickListener {
            boton.isEnabled = false
            // lifecycleScope cancela la corrutina al destruir la Activity.
            lifecycleScope.launch {
                repeat(5) { i ->
                    delay(1000)
                    val mensaje = "Mensaje ${i + 1} de 5"
                    android.util.Log.d("Corrutina", mensaje)
                    salida.text = mensaje
                }
                salida.append("\nFinalizado")
                boton.isEnabled = true
            }
        }
    }

}
