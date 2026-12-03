package com.dogusumit.calendar

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.util.Calendar

data class CalendarDay(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isWeekend: Boolean,
    val calendar: Calendar
)

class CalendarAdapter(
    private val context: Context,
    private val days: List<CalendarDay>,
    private val onDayClick: (CalendarDay) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = days.size

    override fun getItem(position: Int): CalendarDay = days[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_calendar_day, parent, false)

        val tvDayNumber = view.findViewById<TextView>(R.id.tvDayNumber)
        val day = getItem(position)

        tvDayNumber.text = day.dayOfMonth.toString()

        when {
            day.isToday -> {
                tvDayNumber.setBackgroundResource(R.drawable.bg_today)
                tvDayNumber.setTextColor(Color.WHITE)
            }
            day.isSelected -> {
                tvDayNumber.setBackgroundResource(R.drawable.bg_selected_day)
                if (day.isWeekend) {
                    tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.colorWeekend))
                } else {
                    tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.textPrimary))
                }
            }
            else -> {
                tvDayNumber.setBackgroundResource(0)
                if (!day.isCurrentMonth) {
                    tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.colorOtherMonthText))
                } else if (day.isWeekend) {
                    // WEEKEND HIGHLIGHT (Cumartesi ve Pazar)
                    tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.colorWeekend))
                } else {
                    tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.textPrimary))
                }
            }
        }

        view.setOnClickListener {
            if (day.isCurrentMonth) {
                onDayClick(day)
            }
        }

        return view
    }
}
