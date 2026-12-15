package com.unifi.qr

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.io.IOException

class MainActivity : android.app.Activity() {
    private val accentIndigo = Color.rgb(79, 70, 229)
    private val accentTeal = Color.rgb(15, 118, 110)
    private val mainText = Color.rgb(23, 23, 23)
    private val secondaryText = Color.rgb(112, 117, 128)
    private val borderColor = Color.rgb(230, 233, 239)

    private lateinit var scrollView: ScrollView
    private lateinit var upiInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var errorBox: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var resultSection: LinearLayout
    private lateinit var qrImage: ImageView
    private lateinit var resultAmount: TextView
    private lateinit var resultUpiId: TextView

    private var currentQrBitmap: android.graphics.Bitmap? = null
    private var currentPaymentUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        buildScreen()
    }

    private fun buildScreen() {
        scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(Color.WHITE)
        }
        ViewCompat.setOnApplyWindowInsetsListener(scrollView) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(
                dp(18) + bars.left,
                dp(22) + bars.top,
                dp(18) + bars.right,
                dp(26) + maxOf(bars.bottom, ime.bottom)
            )
            insets
        }

        val pageFrame = FrameLayout(this)
        val screenWidthDp = resources.configuration.screenWidthDp.takeIf { it > 0 }
            ?: (resources.displayMetrics.widthPixels / resources.displayMetrics.density).toInt()
        val contentWidth = minOf(480, (screenWidthDp - 36).coerceAtLeast(280))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(8))
        }
        pageFrame.addView(
            content,
            FrameLayout.LayoutParams(dp(contentWidth), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        )
        scrollView.addView(pageFrame, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(scrollView)
        ViewCompat.requestApplyInsets(scrollView)

        content.addView(createBrandRow(), verticalParams())
        addSpace(content, 22)
        content.addView(createMainCard(), verticalParams())
        addSpace(content, 16)
        content.addView(createFooter(), verticalParams())
    }

    private fun createBrandRow(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = TextView(this).apply {
            text = "₹"
            textSize = 25f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = gradientBackground(15f)
            contentDescription = "UniFi QR logo"
        }
        row.addView(logo, LinearLayout.LayoutParams(dp(50), dp(50)))

        val textStack = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = makeText("UniFi QR", 19f, mainText, true)
        val subtitle = makeText("Create a payment QR in seconds", 12.5f, secondaryText, false)
        textStack.addView(title, verticalParams())
        textStack.addView(subtitle, verticalParams().apply { topMargin = dp(3) })
        row.addView(textStack, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = dp(13)
        })
        return row
    }

    private fun createMainCard(): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(21), dp(21), dp(21), dp(21))
            background = roundedBackground(Color.WHITE, borderColor, 1, 22f)
            elevation = dp(2).toFloat()
        }

        card.addView(makeText("Generate your QR", 20f, mainText, true), verticalParams())
        card.addView(
            makeText(
                "Enter your UPI ID and the amount. Your payment QR will be generated instantly.",
                13f,
                secondaryText,
                false
            ),
            verticalParams().apply { topMargin = dp(7) }
        )

        addSpace(card, 23)
        val upiLabel = makeFieldLabel("Your UPI ID")
        card.addView(upiLabel, verticalParams())
        addSpace(card, 8)
        val upiShell = createInputShell()
        upiInput = EditText(this).apply {
            id = View.generateViewId()
            hint = "yourname@upi"
            textSize = 15.5f
            setTextColor(mainText)
            setHintTextColor(Color.rgb(164, 168, 176))
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            imeOptions = EditorInfo.IME_ACTION_NEXT
            isSingleLine = true
            setPadding(0, 0, 0, 0)
            background = null
        }
        upiShell.addView(upiInput, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        card.addView(upiShell, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)))
        upiLabel.setLabelFor(upiInput.id)
        upiInput.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
            upiShell.background = roundedBackground(
                Color.WHITE,
                if (hasFocus) accentIndigo else Color.rgb(222, 226, 233),
                if (hasFocus) 2 else 1,
                11f
            )
        }

        addSpace(card, 19)
        val amountLabel = makeFieldLabel("Payment amount")
        card.addView(amountLabel, verticalParams())
        addSpace(card, 8)
        val amountShell = createInputShell()
        val rupeePrefix = makeText("₹", 17f, mainText, true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(1), 0, dp(10), 0)
            contentDescription = "Amount in Indian Rupees"
        }
        amountShell.addView(rupeePrefix, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
        val prefixDivider = View(this).apply { setBackgroundColor(Color.rgb(237, 239, 243)) }
        amountShell.addView(prefixDivider, LinearLayout.LayoutParams(dp(1), dp(25)).apply { marginEnd = dp(10) })
        amountInput = EditText(this).apply {
            id = View.generateViewId()
            hint = "0.00"
            textSize = 15.5f
            setTextColor(mainText)
            setHintTextColor(Color.rgb(164, 168, 176))
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            imeOptions = EditorInfo.IME_ACTION_DONE
            isSingleLine = true
            setPadding(0, 0, 0, 0)
            background = null
        }
        amountShell.addView(amountInput, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        card.addView(amountShell, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)))
        amountLabel.setLabelFor(amountInput.id)
        amountInput.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
            amountShell.background = roundedBackground(
                Color.WHITE,
                if (hasFocus) accentIndigo else Color.rgb(222, 226, 233),
                if (hasFocus) 2 else 1,
                11f
            )
        }
        card.addView(
            makeText("Enter an amount in Indian Rupees (INR).", 11.5f, secondaryText, false),
            verticalParams().apply { topMargin = dp(7) }
        )

        errorBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(11), dp(10), dp(11), dp(10))
            background = roundedBackground(Color.rgb(255, 243, 246), Color.rgb(250, 210, 221), 1, 10f)
            visibility = View.GONE
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        val errorMark = makeText("!", 14f, Color.rgb(190, 49, 86), true).apply {
            gravity = Gravity.CENTER
            background = roundedBackground(Color.rgb(255, 224, 232), Color.TRANSPARENT, 0, 20f)
        }
        errorBox.addView(errorMark, LinearLayout.LayoutParams(dp(22), dp(22)))
        errorText = makeText("", 12f, Color.rgb(154, 41, 72), false).apply {
            setPadding(dp(9), 0, 0, 0)
        }
        errorBox.addView(errorText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        card.addView(errorBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(13)
        })

        val generateButton = makeButton("Generate QR Code →", true, 53).apply {
            setOnClickListener { generateQr() }
            contentDescription = "Generate QR Code"
        }
        card.addView(generateButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(53)).apply {
            topMargin = dp(20)
        })

        resultSection = createResultSection()
        resultSection.visibility = View.GONE
        card.addView(resultSection, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(20)
        })

        amountInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                generateQr()
                true
            } else {
                false
            }
        }
        upiInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                amountInput.requestFocus()
                true
            } else {
                false
            }
        }

        return card
    }

    private fun createResultSection(): LinearLayout {
        val section = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(15), dp(17), dp(15), dp(16))
            background = roundedBackground(Color.WHITE, Color.rgb(232, 235, 241), 1, 16f)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        section.addView(makeText("Scan to pay", 14f, secondaryText, true), verticalParams())
        resultAmount = makeText("₹0.00", 27f, mainText, true).apply { gravity = Gravity.CENTER }
        section.addView(resultAmount, verticalParams().apply { topMargin = dp(7) })
        resultUpiId = makeText("", 12.5f, secondaryText, false).apply {
            gravity = Gravity.CENTER
            setPadding(dp(4), 0, dp(4), 0)
        }
        section.addView(resultUpiId, verticalParams().apply { topMargin = dp(4) })

        val qrFrame = FrameLayout(this).apply {
            background = roundedBackground(Color.WHITE, Color.rgb(238, 240, 244), 1, 13f)
            setPadding(dp(9), dp(9), dp(9), dp(9))
        }
        qrImage = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Generated UPI payment QR code"
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        qrFrame.addView(qrImage, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        section.addView(qrFrame, LinearLayout.LayoutParams(dp(236), dp(236)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(17)
        })

        section.addView(
            makeText(
                "Open any UPI app and scan this code to make the payment.",
                11.5f,
                secondaryText,
                false
            ).apply { gravity = Gravity.CENTER },
            verticalParams().apply {
                topMargin = dp(13)
                marginStart = dp(2)
                marginEnd = dp(2)
            }
        )

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val downloadButton = makeButton("↓ Download QR", true, 48).apply {
            setOnClickListener { downloadQr() }
        }
        val shareButton = makeButton("↗ Share QR", false, 48).apply {
            setOnClickListener { shareQr() }
        }
        actionRow.addView(downloadButton, LinearLayout.LayoutParams(0, dp(48), 1f))
        actionRow.addView(shareButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(9) })
        section.addView(actionRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(17)
        })
        return section
    }

    private fun createFooter(): View {
        return makeText(
            "Important: This tool only creates a UPI payment QR. It does not collect payments or verify whether a payment was successful. Always confirm payment in your UPI app or bank account.",
            10.5f,
            secondaryText,
            false
        ).apply {
            gravity = Gravity.CENTER
            setLineSpacing(dp(2).toFloat(), 1f)
            setPadding(dp(5), 0, dp(5), dp(5))
        }
    }

    private fun generateQr() {
        clearPreviousResult()
        hideError()

        val upiId = upiInput.text?.toString()?.trim().orEmpty()
        val amountText = amountInput.text?.toString()?.trim().orEmpty()

        val upiError = UpiPayment.upiIdError(upiId)
        if (upiError != null) {
            showError(upiError)
            focusInvalidField(upiInput)
            return
        }

        val amountResult = UpiPayment.validateAmount(amountText)
        val amount = amountResult.amount
        if (amount == null) {
            showError(amountResult.error ?: "Please enter a valid payment amount.")
            focusInvalidField(amountInput)
            return
        }

        try {
            val paymentUri = UpiPayment.buildPaymentUri(upiId, amount)
            val bitmap = QrCodeGenerator.create(paymentUri)
            currentQrBitmap = bitmap
            currentPaymentUri = paymentUri
            qrImage.setImageBitmap(bitmap)
            resultAmount.text = UpiPayment.formatAmount(amount)
            resultUpiId.text = upiId
            resultSection.animate().cancel()
            resultSection.alpha = 0f
            resultSection.translationY = dp(9).toFloat()
            resultSection.visibility = View.VISIBLE
            resultSection.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(240)
                .start()
            hideKeyboard()
            resultSection.announceForAccessibility(
                "QR code generated. ${UpiPayment.formatAmount(amount)} for UPI ID $upiId."
            )
            scrollView.post {
                val visibleBounds = android.graphics.Rect()
                resultSection.getDrawingRect(visibleBounds)
                scrollView.offsetDescendantRectToMyCoords(resultSection, visibleBounds)
                scrollView.smoothScrollTo(0, visibleBounds.top.coerceAtLeast(0))
            }
        } catch (_: Exception) {
            clearPreviousResult()
            showError("The QR code could not be generated. Please check your details and try again.")
        }
    }

    private fun clearPreviousResult() {
        resultSection.animate().cancel()
        resultSection.alpha = 1f
        resultSection.translationY = 0f
        qrImage.setImageDrawable(null)
        currentQrBitmap = null
        currentPaymentUri = null
        resultSection.visibility = View.GONE
    }

    private fun showError(message: String) {
        errorText.text = message
        errorBox.visibility = View.VISIBLE
        errorBox.announceForAccessibility(message)
    }

    private fun hideError() {
        errorText.text = ""
        errorBox.visibility = View.GONE
    }

    private fun focusInvalidField(field: EditText) {
        field.requestFocus()
        field.post {
            val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            keyboard.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun hideKeyboard() {
        val focused = currentFocus ?: return
        val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        keyboard.hideSoftInputFromWindow(focused.windowToken, 0)
        focused.clearFocus()
    }

    private fun downloadQr() {
        val bitmap = currentQrBitmap
        if (bitmap == null) {
            Toast.makeText(this, "Generate a QR code before downloading.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            QrImageSaver.saveToDownloads(this, bitmap)
            Toast.makeText(this, "QR code saved to Downloads.", Toast.LENGTH_LONG).show()
        } catch (exception: IOException) {
            Toast.makeText(this, exception.message ?: "The QR code could not be saved.", Toast.LENGTH_LONG).show()
        }
    }

    private fun shareQr() {
        val bitmap = currentQrBitmap
        val paymentUri = currentPaymentUri
        if (bitmap == null || paymentUri == null) {
            Toast.makeText(this, "Generate a QR code before sharing.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val file = QrImageSaver.createShareFile(this, bitmap)
            val imageUri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_TEXT, "Scan this QR code in any UPI app to initiate your payment.")
                putExtra(Intent.EXTRA_TITLE, "UPI Payment QR")
                clipData = ClipData.newUri(contentResolver, "UPI Payment QR", imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share QR"))
        } catch (_: ActivityNotFoundException) {
            sharePaymentTextOrCopy(paymentUri)
        } catch (_: Exception) {
            sharePaymentTextOrCopy(paymentUri)
        }
    }

    private fun sharePaymentTextOrCopy(paymentUri: String) {
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, paymentUri)
            putExtra(Intent.EXTRA_TITLE, "UPI Payment QR")
        }
        try {
            startActivity(Intent.createChooser(textIntent, "Share UPI payment link"))
        } catch (_: Exception) {
            try {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("UPI payment URI", paymentUri))
                Toast.makeText(this, "Payment link copied. Use Download QR to share the image.", Toast.LENGTH_LONG).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Sharing is unavailable. Please use Download QR.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun createInputShell(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(13), 0, dp(13), 0)
        background = roundedBackground(Color.WHITE, Color.rgb(222, 226, 233), 1, 11f)
    }

    private fun makeFieldLabel(value: String): TextView = makeText(value, 13f, mainText, true)

    private fun makeText(value: String, sizeSp: Float, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value
        textSize = sizeSp
        setTextColor(color)
        typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
        includeFontPadding = false
    }

    private fun makeButton(label: String, primary: Boolean, heightDp: Int): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = if (heightDp > 50) 15f else 13f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setTextColor(if (primary) Color.WHITE else Color.rgb(56, 62, 73))
        background = if (primary) gradientBackground(12f) else roundedBackground(Color.rgb(243, 245, 248), Color.rgb(234, 237, 242), 1, 12f)
        minHeight = dp(heightDp)
        minimumHeight = dp(heightDp)
        minWidth = 0
        setPadding(dp(10), 0, dp(10), 0)
        stateListAnimator = null
        isFocusable = true
    }

    private fun gradientBackground(radiusDp: Float): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(accentIndigo, accentTeal)
    ).apply {
        cornerRadius = dpFloat(radiusDp)
    }

    private fun roundedBackground(
        fillColor: Int,
        strokeColor: Int,
        strokeWidthDp: Int,
        radiusDp: Float
    ): GradientDrawable = GradientDrawable().apply {
        setColor(fillColor)
        cornerRadius = dpFloat(radiusDp)
        if (strokeWidthDp > 0) setStroke(dp(strokeWidthDp), strokeColor)
    }

    private fun verticalParams(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    private fun addSpace(parent: LinearLayout, heightDp: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(heightDp)))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun dpFloat(value: Float): Float = value * resources.displayMetrics.density
}
