package com.example.guia6.ejercicio22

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
    private val tipos = intArrayOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_MAGNETIC_FIELD)
    private var gravedad: FloatArray? = null
    private var magnetismo: FloatArray? = null
    private lateinit var salida: TextView
    private lateinit var imagen: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        sm = getSystemService(SENSOR_SERVICE) as SensorManager
        estado = findViewById(R.id.estado)
        salida = findViewById(R.id.salida)
        imagen = findViewById(R.id.imagen)
    }
    override fun onResume() {
        super.onResume()
        registrar()
    }
    private fun registrar() {
        sm.unregisterListener(this)
        val faltantes = mutableListOf<String>()
        for (tipo in tipos) {
            val sensor = sm.getDefaultSensor(tipo)
            if (sensor == null) { faltantes.add(nombreSensor(tipo)); continue }
            if (tipo == Sensor.TYPE_STEP_DETECTOR || tipo == Sensor.TYPE_STEP_COUNTER) {
                if (Build.VERSION.SDK_INT >= 29 && checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                    faltantes.add("Permiso de actividad física"); continue
                }
            }
            if (!sm.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)) faltantes.add(nombreSensor(tipo))
        }
        estado.text = if (faltantes.isEmpty()) "Sensores activos" else "No disponibles: " + faltantes.joinToString(", ")
    }
    private fun nombreSensor(tipo: Int): String = when (tipo) {
        Sensor.TYPE_ACCELEROMETER -> "acelerómetro"
        Sensor.TYPE_MAGNETIC_FIELD -> "magnetómetro"
        Sensor.TYPE_GYROSCOPE -> "giroscopio"
        Sensor.TYPE_LIGHT -> "luz"
        Sensor.TYPE_PROXIMITY -> "proximidad"
        Sensor.TYPE_STEP_DETECTOR, Sensor.TYPE_STEP_COUNTER -> "contador de pasos"
        else -> "sensor $tipo"
    }
    override fun onPause() {
        sm.unregisterListener(this)
        // No se escuchan sensores en segundo plano.
        super.onPause()
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> gravedad = event.values.clone()
            Sensor.TYPE_MAGNETIC_FIELD -> magnetismo = event.values.clone()
        }
        val g = gravedad ?: return
        val m = magnetismo ?: return
        val matriz = FloatArray(9)
        if (!SensorManager.getRotationMatrix(matriz, null, g, m)) return
        val angulos = SensorManager.getOrientation(matriz, FloatArray(3))
        val azimut = (Math.toDegrees(angulos[0].toDouble()) + 360.0) % 360.0
        val pitch = Math.toDegrees(angulos[1].toDouble())
        val roll = Math.toDegrees(angulos[2].toDouble())
        salida.text = "Azimut: %.1f°\nPitch: %.1f°\nRoll: %.1f°".format(azimut,pitch,roll)
        imagen.rotation = -azimut.toFloat()
    }

}
