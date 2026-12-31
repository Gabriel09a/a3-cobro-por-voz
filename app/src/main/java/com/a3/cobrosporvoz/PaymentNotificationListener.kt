package com.a3.cobrosporvoz

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class PaymentNotificationListener : NotificationListenerService() {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val pendingAnnouncements = mutableListOf<String>()
    private val store by lazy { PaymentStore(this) }

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this) { status ->
            if (status != TextToSpeech.SUCCESS) return@TextToSpeech

            val preferred = tts?.setLanguage(Locale("es", "AR"))
            if (preferred == TextToSpeech.LANG_MISSING_DATA ||
                preferred == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                val fallback = tts?.setLanguage(Locale("es", "ES"))
                ttsReady = fallback != TextToSpeech.LANG_MISSING_DATA &&
                    fallback != TextToSpeech.LANG_NOT_SUPPORTED
            } else {
                ttsReady = true
            }

            if (ttsReady) {
                pendingAnnouncements.toList().forEach { speak(it) }
                pendingAnnouncements.clear()
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.mercadopago.wallet") return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        val big = extras.getCharSequence("android.bigText")?.toString().orEmpty()
        val lines = extras.getCharSequenceArray("android.textLines")
            ?.joinToString(" ").orEmpty()

        if (!body.contains("recibiste", ignoreCase = true)) return

        val amountRegex = Regex(
            """(?:\$\s*)?\d{1,3}(?:[.\s]\d{3})+(?:,\d{2})?|(?:\$\s*)?\d+(?:,\d{2})?"""
        )
        val amount = amountRegex.find(body)?.value?.trim() ?: return
        val details = listOf(body, big, lines).filter { it.isNotBlank() }.joinToString(" ")
        val senderMatch = Regex(
            """(?i)\bde\s+(.+?)(?=\s+desde\b|[.,\n]|$)"""
        ).find(details)
        val sender = senderMatch?.groupValues?.get(1)?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: "una persona"

        val raw = listOf(title, body, big, lines)
            .filter { it.isNotBlank() }
            .joinToString(" | ")

        if (!store.add(sender, amount, raw)) return

        val spokenAmount = amount.replace("$", "").trim()
        val announcement = "Recibiste $spokenAmount pesos de $sender"
        if (ttsReady) speak(announcement) else pendingAnnouncements.add(announcement)
    }

    private fun speak(message: String) {
        tts?.speak(message, TextToSpeech.QUEUE_ADD, null, "a3-" + System.currentTimeMillis())
    }

    override fun onDestroy() {
        pendingAnnouncements.clear()
        ttsReady = false
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
