package com.captaintorch.vault.pay

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.RemoteViews
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.captaintorch.vault.R
import com.captaintorch.vault.data.GiftBrands
import com.captaintorch.vault.data.GiftCard
import com.captaintorch.vault.ui.Fmt
import com.captaintorch.vault.ui.SecureClipboard
import com.captaintorch.vault.ui.modernLook
import com.captaintorch.vault.ui.notificationTint

/**
 * "Redeem" gift cards: a private notification with Code / PIN copy buttons, so a gift card can be added
 * to a wallet (Amazon Pay balance, Flipkart, Google Play) from the notification shade without reopening
 * TorchKeep for each field. Several cards queue up in the same notification: "Next" moves to the next one.
 *
 * Same rules as [PaySession]: the codes stay in this process's memory only, never in the notification or
 * its intents (they carry the button name), never on disk; hidden on the lock screen; a locked phone never
 * copies. The session ends [IDLE_MS] after the last button press, when the notification is swiped away,
 * when the screen turns off, or on "Lock now", and the codes are overwritten in memory.
 */
object RedeemSession {
    const val IDLE_MS = 90_000L
    private const val CHANNEL = "redeem"
    private const val NOTIF_ID = 4202
    private const val ACTION = "com.captaintorch.vault.REDEEM_COPY"
    internal const val EXTRA_FIELD = "field"
    private const val END = "end"

    private class Entry(val brand: String, val last4: String, val value: String?, val code: CharArray, val pin: CharArray, val color: Int, val accent: Int?) {
        fun wipe() { code.fill('\u0000'); pin.fill('\u0000') }
    }

    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = end(context)
    }
    @Volatile private var listening = false

    private val handler = Handler(Looper.getMainLooper())
    @Volatile private var queue: List<Entry> = emptyList()
    @Volatile private var index = 0
    @Volatile private var endsAt = 0L
    @Volatile private var copied: String? = null

    fun hasPermission(c: Context): Boolean =
        ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Starts (or replaces) the session for [cards], in this order. Returns false if notifications are off. */
    fun start(c: Context, cards: List<GiftCard>, codeCopied: Boolean = false): Boolean {
        val app = c.applicationContext
        if (cards.isEmpty() || !hasPermission(app) || !NotificationManagerCompat.from(app).areNotificationsEnabled()) return false
        queue.forEach { it.wipe() }
        queue = cards.map {
            Entry(
                brand = it.brand.ifBlank { "Gift card" }, last4 = it.cardNumber.takeLast(4),
                value = it.balance?.let(Fmt::money),
                code = it.cardNumber.toCharArray(), pin = it.pin.toCharArray(),
                color = GiftBrands.color(it.brand).toInt(), accent = GiftBrands.accent(it.brand)?.toInt(),
            )
        }
        index = 0
        copied = if (codeCopied) "Code" else null
        if (!listening) {
            ContextCompat.registerReceiver(app, screenOff, android.content.IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED)
            listening = true
        }
        touch(app)
        return post(app)
    }

    /** Each button press gives another [IDLE_MS]. */
    private fun touch(app: Context) {
        endsAt = System.currentTimeMillis() + IDLE_MS
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ end(app) }, IDLE_MS)
    }

    fun end(c: Context) {
        queue.forEach { it.wipe() }
        queue = emptyList()
        index = 0
        if (listening) {
            runCatching { c.applicationContext.unregisterReceiver(screenOff) }
            listening = false
        }
        copied = null
        handler.removeCallbacksAndMessages(null)
        NotificationManagerCompat.from(c.applicationContext).cancel(NOTIF_ID)
    }

    internal fun onAction(c: Context, field: String?) {
        if (field == END) { end(c); return }
        val e = queue.getOrNull(index)
        if (e == null || System.currentTimeMillis() > endsAt) {
            end(c)
            Toast.makeText(c, "Redeem ended. Open TorchKeep and tap Redeem again.", Toast.LENGTH_SHORT).show()
            return
        }
        val keyguard = c.getSystemService(android.app.KeyguardManager::class.java)
        if (keyguard?.isDeviceLocked == true) {
            Toast.makeText(c, "Unlock your phone to copy.", Toast.LENGTH_SHORT).show()
            return
        }
        val app = c.applicationContext
        when (field) {
            "code" -> { SecureClipboard.copy(c, String(e.code), "Code"); copied = "Code" }
            "pin" -> if (e.pin.isNotEmpty()) { SecureClipboard.copy(c, String(e.pin), "PIN"); copied = "PIN" }
            "next" -> if (index < queue.size - 1) {
                index++
                copied = null
                // The next card's code goes straight on the clipboard: it's the first box of every redeem page
                queue.getOrNull(index)?.let { n -> SecureClipboard.copy(c, String(n.code), "Code"); copied = "Code" }
            }
        }
        touch(app)
        post(app)
    }

    private fun intent(c: Context, field: String, req: Int): PendingIntent = PendingIntent.getBroadcast(
        c, req,
        Intent(c, RedeemCopyReceiver::class.java).setAction(ACTION).putExtra(EXTRA_FIELD, field),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun action(c: Context, label: String, field: String, req: Int) =
        NotificationCompat.Action.Builder(0, label, intent(c, field, req))
            .setAuthenticationRequired(true)
            .build()

    /** A tiny gift card in the brand's colours: no code on it. */
    private fun miniCard(c: Context, e: Entry): Bitmap {
        val d = c.resources.displayMetrics.density
        val w = (46 * d).toInt(); val h = (29 * d).toInt()
        val k = if (modernLook(c)) 1.25f else 1f // 2.0 shows it larger
        val bmp = Bitmap.createBitmap((w * k).toInt(), (h * k).toInt(), Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        cv.scale(k, k)
        val r = 4.5f * d
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = e.color }
        cv.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), r, r, paint)
        // The brand's second colour as a quarter circle in the corner, like the app's brand tiles
        cv.save()
        if (k > 1f) cv.clipPath(android.graphics.Path().apply { addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), r, r, android.graphics.Path.Direction.CW) })
        else cv.clipRect(0f, 0f, w.toFloat(), h.toFloat())
        paint.color = e.accent ?: 0x24FFFFFF
        cv.drawCircle(w.toFloat(), h.toFloat(), h * 0.62f, paint)
        cv.restore()
        // ribbon
        paint.color = 0x55FFFFFF
        cv.drawRect(w * 0.28f, 0f, w * 0.28f + 3 * d, h.toFloat(), paint)
        return bmp
    }

    private fun post(c: Context): Boolean {
        val e = queue.getOrNull(index) ?: return false
        val nm = c.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "Redeem gift cards", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Code and PIN copy buttons while you add gift cards to a wallet. Hidden on the lock screen."
                lockscreenVisibility = Notification.VISIBILITY_SECRET
                setShowBadge(false)
            })
        }
        val leftMs = (endsAt - System.currentTimeMillis()).coerceIn(0L, IDLE_MS)
        val count = if (queue.size > 1) "  ${index + 1} of ${queue.size}" else ""
        val title = "${e.brand}$count"
        val sub = listOfNotNull("••••  ${e.last4}", e.value).joinToString("  ·  ")
        val modern = modernLook(c)
        val body = RemoteViews(c.packageName, if (modern) R.layout.notif_modern else R.layout.notif_pay).apply {
            setImageViewBitmap(R.id.pay_card, miniCard(c, e))
            setTextViewText(R.id.pay_title, title)
            setTextViewText(R.id.pay_sub, "$sub   ·   " + (copied?.let { if (modern) "✓ $it" else "✓ $it copied" } ?: if (modern) "Tap to copy" else "tap to copy"))
            setChronometer(R.id.pay_timer, SystemClock.elapsedRealtime() + leftMs, null, true)
            setChronometerCountDown(R.id.pay_timer, true)
        }
        // Folded, 2.0 gives the timer's room to the text; opened, it comes back beside the copy buttons
        val folded = if (modern) RemoteViews(body).apply {
            setViewVisibility(R.id.pay_timer, android.view.View.GONE)
            copied?.let { setTextViewText(R.id.pay_sub, "••••  ${e.last4}   ·   ✓ $it copied") }
        } else body
        val b = NotificationCompat.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(notificationTint(modern))
            .setContentTitle(title)
            .setContentText("$sub  ·  ${copied?.takeIf { modern }?.let { "$it copied" } ?: "tap to copy"}")
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(folded)
            .setCustomBigContentView(body)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setTimeoutAfter(leftMs.coerceAtLeast(1L))
            .setDeleteIntent(intent(c, END, 0))
            .addAction(action(c, "Code", "code", 1))
        if (e.pin.isNotEmpty()) b.addAction(action(c, "PIN", "pin", 2))
        if (index < queue.size - 1) b.addAction(action(c, "Next card", "next", 3))
        else b.addAction(NotificationCompat.Action.Builder(0, "Done", intent(c, END, 4)).build())
        if (ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        return runCatching { NotificationManagerCompat.from(c).notify(NOTIF_ID, b.build()); true }.getOrDefault(false)
    }
}

class RedeemCopyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) =
        RedeemSession.onAction(context, intent.getStringExtra(RedeemSession.EXTRA_FIELD))
}
