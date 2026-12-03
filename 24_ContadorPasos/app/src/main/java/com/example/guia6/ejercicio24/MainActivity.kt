package com.example.guia6.ejercicio24

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sm: SensorManager
    private lateinit var estado: TextView
    private var pasos = 0
    private var ultimaLectura: Int? = null
    private lateinit var salida: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        sm = getSystemService(SENSOR_SERVICE) as SensorManager
        estado = findViewById(R.id.estado)
        salida = findViewById(R.id.salida)
        pasos = savedInstanceState?.getInt("pasos") ?: 0
        salida.text = "Pasos: $pasos"
        findViewById<Button>(R.id.permiso).setOnClickListener { solicitarPermiso() }
        findViewById<Button>(R.id.reiniciar).setOnClickListener { pasos = 0; salida.text = "Pasos: 0" }
    }
    override fun onResume() {
        super.onResume()
        registrar()
    }
    private fun registrar() {
        sm.unregisterListener(this)
        val detector = sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val contador = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        estado.text = when {
            detector == null && contador == null -> "No disponible: sensor de pasos"
            !tienePermiso() -> "Se necesita permiso de actividad física"
            detector != null && sm.registerListener(this, detector, SensorManager.SENSOR_DELAY_UI) ->
                "Detector de pasos activo"
            contador != null && sm.registerListener(this, contador, SensorManager.SENSOR_DELAY_UI) ->
                "Contador de pasos activo"
            else -> "No se pudo activar el sensor de pasos"
        }
    }

    private fun tienePermiso(): Boolean = Build.VERSION.SDK_INT < 29 ||
        checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

    override fun onPause() {
        sm.unregisterListener(this)
        ultimaLectura = null
        // No se escuchan sensores en segundo plano.
        super.onPause()
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    override fun onSensorChanged(event: SensorEvent) {
        val lectura = event.values[0].toInt()
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> pasos += lectura
            Sensor.TYPE_STEP_COUNTER -> {
                // El sensor da un total acumulado. La primera lectura fija la base de esta sesión.
                ultimaLectura?.let { pasos += (lectura - it).coerceAtLeast(0) }
                ultimaLectura = lectura
            }
        }
        salida.text = "Pasos: $pasos"
    }

    private fun solicitarPermiso() {
        if (!tienePermiso()) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 10)
        } else registrar()
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) registrar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("pasos", pasos)
        super.onSaveInstanceState(outState)
    }
}
