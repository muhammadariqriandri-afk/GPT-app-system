package id.nova.messages

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.widget.Toast

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val sender = messages.firstOrNull()?.originatingAddress ?: "Unknown sender"
        val body = messages.joinToString(separator = "") { it.messageBody.orEmpty() }
        if (body.isNotBlank()) {
            Toast.makeText(context, "SMS received from $sender", Toast.LENGTH_LONG).show()
        }
    }
}