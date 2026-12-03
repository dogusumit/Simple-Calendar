package com.dogusumit.calendar

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.dogusumit.calendar.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val currentCalendar: Calendar = Calendar.getInstance()
    private val selectedCalendar: Calendar = Calendar.getInstance()
    private val todayCalendar: Calendar = Calendar.getInstance()

    private val monthYearFormat by lazy { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBarInsets()
        setSupportActionBar(binding.toolbar)

        setupWeekdayHeaders()
        updateCalendarGrid()

        binding.btnPrevMonth.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateCalendarGrid()
        }

        binding.btnNextMonth.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateCalendarGrid()
        }

        binding.btnMonthYearPicker.setOnClickListener {
            showMonthYearPickerDialog()
        }

        binding.fabToday.setOnClickListener {
            selectToday()
        }
    }

    private fun setupSystemBarInsets() {
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val fabLp = binding.fabToday.layoutParams as ViewGroup.MarginLayoutParams
        val fabBaseLeftMargin = fabLp.leftMargin
        val fabBaseRightMargin = fabLp.rightMargin
        val fabBaseBottomMargin = fabLp.bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            binding.appBarLayout.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right
            )
            binding.nestedScrollView.updatePadding(
                left = bars.left,
                right = bars.right,
                bottom = bars.bottom
            )
            binding.fabToday.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                leftMargin = fabBaseLeftMargin + bars.left
                rightMargin = fabBaseRightMargin + bars.right
                bottomMargin = fabBaseBottomMargin + bars.bottom
            }
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupWeekdayHeaders() {
        val symbols = DateFormatSymbols(Locale.getDefault())
        val weekdays = symbols.shortWeekdays

        val firstDayOfWeek = Calendar.getInstance(Locale.getDefault()).firstDayOfWeek
        val headerViews = listOf(
            binding.tvDay1,
            binding.tvDay2,
            binding.tvDay3,
            binding.tvDay4,
            binding.tvDay5,
            binding.tvDay6,
            binding.tvDay7
        )

        for (i in 0 until 7) {
            val dayOfWeek = (firstDayOfWeek - 1 + i) % 7 + 1
            headerViews[i].text = weekdays[dayOfWeek]
            if (isWeekend(dayOfWeek)) {
                headerViews[i].setTextColor(ContextCompat.getColor(this, R.color.colorWeekend))
            } else {
                headerViews[i].setTextColor(ContextCompat.getColor(this, R.color.textSecondary))
            }
        }
    }

    private fun updateCalendarGrid() {
        binding.tvMonthYear.text = monthYearFormat.format(currentCalendar.time)

        val daysList = mutableListOf<CalendarDay>()

        val calendar = currentCalendar.clone() as Calendar
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val firstDayOfWeek = calendar.firstDayOfWeek
        var offset = calendar.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek
        if (offset < 0) offset += 7

        // Previous month days fill
        calendar.add(Calendar.DAY_OF_MONTH, -offset)

        // Generate 42 cells (6 rows * 7 columns)
        for (i in 0 until 42) {
            val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
            val month = calendar.get(Calendar.MONTH)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

            val isCurrentMonth = month == currentCalendar.get(Calendar.MONTH)
            val isToday = isSameDay(calendar, todayCalendar)
            val isSelected = isSameDay(calendar, selectedCalendar)
            val isWeekend = isWeekend(dayOfWeek)

            daysList.add(
                CalendarDay(
                    dayOfMonth = dayOfMonth,
                    isCurrentMonth = isCurrentMonth,
                    isToday = isToday,
                    isSelected = isSelected,
                    isWeekend = isWeekend,
                    calendar = calendar.clone() as Calendar
                )
            )

            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        val adapter = CalendarAdapter(this, daysList) { clickedDay ->
            selectedCalendar.timeInMillis = clickedDay.calendar.timeInMillis
            updateCalendarGrid()
        }
        binding.gridCalendar.adapter = adapter
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isWeekend(dayOfWeek: Int, locale: Locale = Locale.getDefault()): Boolean {
        return when (locale.country.uppercase(Locale.ROOT)) {
            "SA", "AE", "QA", "KW", "OM", "BH", "EG", "JO", "IQ", "DZ", "LY", "MA", "TN", "SD", "IL" -> {
                dayOfWeek == Calendar.FRIDAY || dayOfWeek == Calendar.SATURDAY
            }
            "IR", "AF" -> {
                dayOfWeek == Calendar.THURSDAY || dayOfWeek == Calendar.FRIDAY
            }
            else -> {
                dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
            }
        }
    }

    private fun selectToday() {
        val now = System.currentTimeMillis()
        currentCalendar.timeInMillis = now
        selectedCalendar.timeInMillis = now
        updateCalendarGrid()
    }

    private fun showMonthYearPickerDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_month_year_picker, null)
        val pickerMonth = dialogView.findViewById<NumberPicker>(R.id.pickerMonth)
        val pickerYear = dialogView.findViewById<NumberPicker>(R.id.pickerYear)

        val months = DateFormatSymbols(Locale.getDefault()).months
        pickerMonth.minValue = 0
        pickerMonth.maxValue = 11
        pickerMonth.displayedValues = months
        pickerMonth.value = currentCalendar.get(Calendar.MONTH)

        val currentYear = currentCalendar.get(Calendar.YEAR)
        pickerYear.minValue = 1900
        pickerYear.maxValue = 2100
        pickerYear.value = currentYear

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.app_name))
            .setView(dialogView)
            .setPositiveButton(android.R.string.ok) { dialog, _ ->
                currentCalendar.set(Calendar.MONTH, pickerMonth.value)
                currentCalendar.set(Calendar.YEAR, pickerYear.value)
                updateCalendarGrid()
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun toastla(message: String?) {
        if (!message.isNullOrEmpty()) {
            Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun uygulamayiOyla() {
        val packageName = applicationContext.packageName
        val uri = Uri.parse("market://details?id=$packageName")
        val goToMarket = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        }
        try {
            startActivity(goToMarket)
        } catch (e: ActivityNotFoundException) {
            try {
                val webUri = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (ex: Exception) {
                toastla(ex.message)
            }
        }
    }

    private fun marketiAc() {
        val developerId = getString(R.string.play_store_id)
        val uri = Uri.parse("market://developer?id=$developerId")
        val goToMarket = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        }
        try {
            startActivity(goToMarket)
        } catch (e: ActivityNotFoundException) {
            try {
                val webUri = Uri.parse("https://play.google.com/store/apps/developer?id=$developerId")
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (ex: Exception) {
                toastla(ex.message)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.bugun -> {
                selectToday()
                true
            }
            R.id.oyla -> {
                uygulamayiOyla()
                true
            }
            R.id.market -> {
                marketiAc()
                true
            }
            R.id.cikis -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
