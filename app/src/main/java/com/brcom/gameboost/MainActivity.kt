package com.brcom.gameboost

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val blue = Color.rgb(48, 145, 255)
    private val dark = Color.rgb(5, 10, 20)
    private val panel = Color.rgb(15, 27, 45)
    private val selectedGames = linkedMapOf<String, String>()
    private lateinit var gamesBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = dark
        window.navigationBarColor = dark
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 14, 22, 14)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(dark, Color.rgb(8, 22, 43), dark)
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = text("BRcom", 25, Color.WHITE, true)
        val boost = text(" GAME BOOST", 25, blue, true)
        header.addView(brand)
        header.addView(boost)
        header.addView(space(1f))
        header.addView(text("مركز الألعاب", 16, Color.LTGRAY, true))
        root.addView(header)

        val subtitle = text("تحكم في ألعابك وراقب مواصفات جهازك", 13, Color.LTGRAY, false)
        subtitle.setPadding(0, 3, 0, 12)
        root.addView(subtitle)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }

        val left = cardColumn()
        left.addView(text("معلومات الجهاز", 18, blue, true))
        left.addView(text(deviceSummary(), 14, Color.WHITE, false).apply {
            setPadding(0, 12, 0, 12)
        })
        left.addView(actionButton("إضافة لعبة") { showGamePicker() })
        left.addView(actionButton("تسجيل الشاشة") {
            AlertDialog.Builder(this)
                .setTitle("تسجيل الشاشة")
                .setMessage("هذه نسخة أولية. سنضيف التسجيل الحقيقي بعد تجهيز صلاحيات تسجيل الشاشة وحفظ الفيديو.")
                .setPositiveButton("حسناً", null)
                .show()
        })
        left.addView(actionButton("أدوات الأداء") {
            AlertDialog.Builder(this)
                .setTitle("أدوات الأداء")
                .setMessage("المراقبة والتنبيهات قيد التطوير. التطبيق لا يستطيع زيادة قوة المعالج أو ضمان خفض البينغ.")
                .setPositiveButton("حسناً", null)
                .show()
        })

        val right = cardColumn()
        right.addView(text("ألعابي", 18, blue, true))
        right.addView(text("أضف ألعابك لتظهر هنا", 12, Color.LTGRAY, false).apply {
            setPadding(0, 5, 0, 8)
        })
        val scroll = ScrollView(this)
        gamesBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(gamesBox)
        right.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(left, LinearLayout.LayoutParams(0, -1, 1f).apply {
            marginEnd = 10
        })
        content.addView(right, LinearLayout.LayoutParams(0, -1, 1.25f))
        root.addView(content)

        root.addView(text("الإصدار التجريبي 0.1.0  •  أسود × أزرق", 10, Color.GRAY, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        })

        setContentView(root)
    }

    private fun deviceSummary(): String {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memory)
        val totalRam = memory.totalMem / (1024L * 1024L * 1024L)
        val freeRam = memory.availMem / (1024L * 1024L * 1024L)
        val display = resources.displayMetrics
        return "الهاتف: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
            "إصدار أندرويد: ${Build.VERSION.RELEASE}\n" +
            "الرام الكلية: ${totalRam} GB\n" +
            "الرام المتاحة تقريباً: ${freeRam} GB\n" +
            "المعالج: ${Build.HARDWARE}\n" +
            "دقة الشاشة: ${display.widthPixels} × ${display.heightPixels}"
    }

    @Suppress("DEPRECATION")
    private fun showGamePicker() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        if (apps.isEmpty()) {
            Toast.makeText(this, "لم يتم العثور على تطبيقات", Toast.LENGTH_SHORT).show()
            return
        }

        val labels = apps.map { it.loadLabel(packageManager).toString() }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("اختر لعبة لإضافتها")
            .setItems(labels) { _, which ->
                val info = apps[which]
                val pkg = info.activityInfo.packageName
                val name = info.loadLabel(packageManager).toString()
                selectedGames[pkg] = name
                addGameRow(name, pkg)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun addGameRow(name: String, pkg: String) {
        if (gamesBox.findViewWithTag<View>(pkg) != null) return
        val row = LinearLayout(this).apply {
            tag = pkg
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 9, 12, 9)
            background = rounded(panel, 14)
        }
        val label = text("🎮  $name", 15, Color.WHITE, true)
        row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
        val play = Button(this).apply {
            text = "تشغيل"
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) startActivity(launch)
                else Toast.makeText(this@MainActivity, "تعذر تشغيل اللعبة", Toast.LENGTH_SHORT).show()
            }
        }
        row.addView(play)
        row.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(arrayOf("تشغيل اللعبة", "حذف من القائمة")) { _, choice ->
                    if (choice == 0) play.performClick()
                    else {
                        selectedGames.remove(pkg)
                        gamesBox.removeView(row)
                    }
                }
                .show()
            true
        }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 8
        gamesBox.addView(row, params)
    }

    private fun cardColumn(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 14, 16, 14)
        background = rounded(panel, 18)
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(24, 93, 165))
            setOnClickListener { action() }
            val p = LinearLayout.LayoutParams(-1, -2)
            p.topMargin = 7
            layoutParams = p
        }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun space(weight: Float) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(0, 1, weight)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        setStroke(1, Color.rgb(30, 75, 120))
    }
}
