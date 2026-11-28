package com.zenfocus.pro.service

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.zenfocus.pro.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Full-screen Calm Blocking Overlay (SYSTEM_ALERT_WINDOW) launched immediately when
 * ZenFocusAccessibilityService detects a blocked foreground package during an active focus session.
 *
 * Displays:
 * - Remaining focus time (live updating)
 * - Calming message
 * - Current Bonsai status
 * - "Return to Focus" button
 */
object CalmBlockingOverlayManager {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val overlayScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var overlayView: View? = null
    private var stateObserverJob: Job? = null

    fun showOverlay(context: Context, blockedAppLabel: String) {
        val appContext = context.applicationContext
        if (!Settings.canDrawOverlays(appContext)) return

        mainHandler.post {
            if (overlayView != null) {
                return@post
            }

            val windowManager =
                appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return@post

            val overlayLayoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayLayoutType,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }

            val rootLayout = LinearLayout(appContext).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(appContext, 28), dp(appContext, 36), dp(appContext, 28), dp(appContext, 36))
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        Color.parseColor("#F5070E0B"),
                        Color.parseColor("#FA0E1A15"),
                        Color.parseColor("#FC070E0B")
                    )
                )
            }

            // Inner Sanctuary Card
            val cardLayout = LinearLayout(appContext).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(appContext, 24), dp(appContext, 28), dp(appContext, 24), dp(appContext, 28))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(appContext, 28).toFloat()
                    setColor(Color.parseColor("#14241D"))
                    setStroke(dp(appContext, 1), Color.parseColor("#34D399"))
                }
            }

            val emblemView = TextView(appContext).apply {
                text = "ॐ • ZEN SANCTUARY SHIELD"
                setTextColor(Color.parseColor("#E5C158"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                gravity = Gravity.CENTER
                letterSpacing = 0.14f
            }

            val blockedTitleView = TextView(appContext).apply {
                text = "$blockedAppLabel Paused for Focus"
                setTextColor(Color.parseColor("#D1FAE5"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, dp(appContext, 12), 0, dp(appContext, 6))
            }

            val timerTextView = TextView(appContext).apply {
                val current = FocusRuntimeStateHolder.sessionState.value
                text = current.formattedTimeRemaining
                setTextColor(Color.parseColor("#34D399"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 44f)
                typeface = Typeface.MONOSPACE
                gravity = Gravity.CENTER
                setPadding(0, dp(appContext, 8), 0, dp(appContext, 4))
            }

            val bonsaiStatusBadge = TextView(appContext).apply {
                val current = FocusRuntimeStateHolder.sessionState.value
                val pct = (current.progressFraction * 100).toInt()
                text = "🌳 Bonsai Status: ${current.bonsaiStage.title} ($pct%)"
                setTextColor(Color.parseColor("#FDE68A"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(dp(appContext, 16), dp(appContext, 8), dp(appContext, 16), dp(appContext, 8))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(appContext, 50).toFloat()
                    setColor(Color.parseColor("#1B3027"))
                }
            }

            val calmMessageView = TextView(appContext).apply {
                text = "“Breathe deeply. Your Bonsai tree is growing in stillness. Step back from $blockedAppLabel and return to your sanctuary.”"
                setTextColor(Color.parseColor("#86A697"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.25f)
                setPadding(dp(appContext, 8), dp(appContext, 18), dp(appContext, 8), dp(appContext, 24))
            }

            val returnButton = Button(appContext).apply {
                text = "Return to Focus"
                isAllCaps = false
                setTextColor(Color.parseColor("#070E0B"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setPadding(dp(appContext, 28), dp(appContext, 14), dp(appContext, 28), dp(appContext, 14))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(appContext, 18).toFloat()
                    setColor(Color.parseColor("#34D399"))
                }
                setOnClickListener {
                    dismissOverlay(appContext)
                    val launchIntent = Intent(appContext, MainActivity::class.java).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                        )
                    }
                    runCatching { appContext.startActivity(launchIntent) }
                }
            }

            cardLayout.addView(emblemView)
            cardLayout.addView(blockedTitleView)
            cardLayout.addView(timerTextView)
            cardLayout.addView(bonsaiStatusBadge)
            cardLayout.addView(calmMessageView)
            cardLayout.addView(
                returnButton,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            rootLayout.addView(
                cardLayout,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            runCatching {
                windowManager.addView(rootLayout, params)
                overlayView = rootLayout

                stateObserverJob?.cancel()
                stateObserverJob = overlayScope.launch {
                    FocusRuntimeStateHolder.sessionState.collectLatest { state ->
                        if (!state.isRunning) {
                            dismissOverlay(appContext)
                        } else {
                            timerTextView.text = state.formattedTimeRemaining
                            val pct = (state.progressFraction * 100).toInt()
                            bonsaiStatusBadge.text =
                                "🌳 Bonsai Status: ${state.bonsaiStage.title} ($pct%)"
                        }
                    }
                }
            }
        }
    }

    fun dismissOverlay(context: Context) {
        val appContext = context.applicationContext
        mainHandler.post {
            stateObserverJob?.cancel()
            stateObserverJob = null

            val view = overlayView ?: return@post
            overlayView = null
            val windowManager =
                appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return@post
            runCatching {
                windowManager.removeView(view)
            }
        }
    }

    private fun dp(context: Context, value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
    }
}
