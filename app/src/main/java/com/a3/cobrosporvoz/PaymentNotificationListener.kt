package com.a3.cobrosporvoz

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class PaymentNotificationListener : NotificationListenerService() {
    private var tts: TextToSpeech? = null
    private val store by lazy { PaymentStore(this) }

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale("es", "AR")
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.mercadopago.wallet") return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        val big = extras.getCharSequence("android.bigText")?.toString().orEmpty()
        val lines = extras.getCharSequenceArray("android.textLines")?.joinToString(" ").orEmpty()
        val raw = listOf(title, body, big, lines).filter { it.isNotBlank() }.joinToString(" | ")
        if (raw.isBlank()) return

        val amountRegex = Regex("""(?:\$\s*)?\d{1,3}(?:[.\s]\d{3})+(?:,\d{2})?|(?:\$\s*)?\d+(?:,\d{2})?""")
        val amount = amountRegex.find(raw)?.value?.trim() ?: return
        val sender = title.takeIf { it.isNotBlank() && !it.contains(amount) }
            ?: body.replace(amount, "").trim().ifBlank { "una persona" }

        store.add(sender, amount, raw)
        tts?.speak("Recibiste $amount pesos de $sender", TextToSpeech.QUEUE_ADD, null, "a3-${sbn.key}-${sbn.postTime}")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
