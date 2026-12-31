package com.a3.cobrosporvoz

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 36, 32, 24)
        }
        setContentView(content)
        render()
    }
    override fun onResume() { super.onResume(); if (::content.isInitialized) render() }

    private fun render() {
        content.removeAllViews()
        content.addView(TextView(this).apply {
            text = "A3 COBROS POR VOZ\n\nAnuncia las transferencias de Mercado Pago y guarda un historial en este teléfono."
            textSize = 20f
            gravity = Gravity.CENTER
        })
        content.addView(Button(this).apply {
            text = "Activar acceso a notificaciones"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        })
        content.addView(TextView(this).apply {
            text = "\nActivá el permiso para A3 Cobros por Voz. No necesita tu contraseña ni acceso para transferir dinero."
            textSize = 14f
        })
        content.addView(TextView(this).apply { text = "\nHISTORIAL DE COBROS"; textSize = 18f })
        val payments = PaymentStore(this).all()
        payments.forEach { p ->
            val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "AR")).format(Date(p.date))
            content.addView(TextView(this).apply {
                text = "$date\n${p.sender} — ${p.amount}\n"
                textSize = 16f
                setPadding(0, 12, 0, 12)
            })
        }
        if (payments.isEmpty()) content.addView(TextView(this).apply {
            text = "Todavía no hay cobros registrados. Hacé una transferencia de prueba cuando terminemos la instalación."
            textSize = 15f
        })
    }
}
