package com.example.guia6.ejercicio11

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
        val lienzo = findViewById<Lienzo>(R.id.zona)
        findViewById<Button>(R.id.limpiar).setOnClickListener { lienzo.limpiar() }
    }

}
