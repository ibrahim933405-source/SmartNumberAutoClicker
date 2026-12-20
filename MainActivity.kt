package com.example.smartnumberautoclicker

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private val ranges = mutableListOf(
        NumberRange(50, 100, 1),
        NumberRange(101, 500, 2),
        NumberRange(501, 1000, 3)
    )
    private var detectionOn = false
    private var fastOn = false
    private var slowOn = false
    private var nextPoint = 4
    private lateinit var rangeList: LinearLayout
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(247, 248, 250))
        }
        page.addView(TextView(this).apply {
            text = "Smart Number Auto Clicker"
            textSize = 24f; setTextColor(Color.BLACK)
        })
        status = TextView(this).apply { text = "Setup preview — screen detection not connected yet"; textSize = 13f }
        page.addView(status)

        page.addView(toggleButton("Number Detection: OFF") { detectionOn = !detectionOn; it.text = "Number Detection: " + if (detectionOn) "ON" else "OFF"; refreshStatus() })
        page.addView(toggleButton("Fast Click: OFF") { fastOn = !fastOn; it.text = "Fast Click: " + if (fastOn) "ON" else "OFF"; refreshStatus() })
        page.addView(toggleButton("Slow Click: OFF") { slowOn = !slowOn; it.text = "Slow Click: " + if (slowOn) "ON" else "OFF"; refreshStatus() })

        page.addView(TextView(this).apply { text = "Number ranges → click points"; textSize = 18f; setTextColor(Color.BLACK) })
        rangeList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(rangeList)
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(Button(this).apply { text = "+ Add range"; setOnClickListener { addRange() } })
        controls.addView(Button(this).apply { text = "− Remove last"; setOnClickListener { if (ranges.isNotEmpty()) { ranges.removeAt(ranges.lastIndex); renderRanges() } } })
        page.addView(controls)
        page.addView(TextView(this).apply {
            text = "Next step: connect screen capture (MediaProjection), OCR, and user-approved click gestures. This starter does not click other apps yet."
            textSize = 13f; setTextColor(Color.DKGRAY)
        })
        val scroll = ScrollView(this).apply { addView(page) }
        setContentView(scroll)
        renderRanges()
    }

    private fun toggleButton(label: String, action: (Button) -> Unit) =
        Button(this).apply { text = label; setOnClickListener { action(this) } }

    private fun addRange() {
        val start = (ranges.maxOfOrNull { it.end } ?: 49) + 1
        if (start > 1000) { Toast.makeText(this, "Range limit reached", Toast.LENGTH_SHORT).show(); return }
        ranges.add(NumberRange(start, minOf(start + 99, 1000), nextPoint++))
        renderRanges()
    }

    private fun renderRanges() {
        rangeList.removeAllViews()
        ranges.forEachIndexed { index, range ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(this).apply {
                text = "${range.start} – ${range.end}  →  Point ${range.point}"
                textSize = 16f; setTextColor(Color.BLACK)
            }, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Button(this).apply {
                text = "Edit"
                setOnClickListener { editRange(index) }
            })
            rangeList.addView(row)
        }
    }

    private fun editRange(index: Int) {
        val r = ranges[index]
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 8, 24, 8) }
        val minBox = EditText(this).apply { hint = "Minimum"; setText(r.start.toString()); inputType = 2 }
        val maxBox = EditText(this).apply { hint = "Maximum"; setText(r.end.toString()); inputType = 2 }
        val pointBox = EditText(this).apply { hint = "Click point number"; setText(r.point.toString()); inputType = 2 }
        layout.addView(minBox); layout.addView(maxBox); layout.addView(pointBox)
        AlertDialogBuilder.show(this, "Edit number range", layout) {
            val a = minBox.text.toString().toIntOrNull()
            val b = maxBox.text.toString().toIntOrNull()
            val p = pointBox.text.toString().toIntOrNull()
            if (a != null && b != null && p != null && a in 1..1000 && b in a..1000 && p > 0) {
                ranges[index] = NumberRange(a, b, p); renderRanges()
            } else Toast.makeText(this, "Enter a valid range (1–1000)", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshStatus() {
        status.text = "Detection ${if (detectionOn) "ON" else "OFF"} · Fast ${if (fastOn) "ON" else "OFF"} · Slow ${if (slowOn) "ON" else "OFF"}"
    }
}

data class NumberRange(val start: Int, val end: Int, val point: Int)

object AlertDialogBuilder {
    fun show(activity: Activity, title: String, view: android.view.View, onOk: () -> Unit) {
        android.app.AlertDialog.Builder(activity).setTitle(title).setView(view)
            .setPositiveButton("Save") { _, _ -> onOk() }
            .setNegativeButton("Cancel", null).show()
    }
}
