package webkul.opencart.mobikul.marketplace.addProduct.helper

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.DatePicker
import android.widget.TimePicker
import webkul.opencart.mobikul.marketplace.addProduct.callback.GetDateTime
import webkul.opencart.mobikul.R
import java.text.SimpleDateFormat
import java.util.*

/**
@Webkul Software.
@Mobikul
@OpenCartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */

class GetCalender {
    companion object {
        fun getDate(mContext: Context, calender: Calendar, calenderDate: GetDateTime) {
            val date = object : DatePickerDialog.OnDateSetListener {
                override fun onDateSet(p0: DatePicker?, p1: Int, p2: Int, p3: Int) {
                    calender.set(Calendar.YEAR, p1)
                    calender.set(Calendar.MONTH, p2)
                    calender.set(Calendar.DAY_OF_MONTH, p3)
                    calenderDate.getCalenderData(getFormatedDate(calender))
                }
            }
            showCalendarDateDialog(mContext, date, calender)
        }

        fun getFormatedDate(calender: Calendar?): String {
            val format = "yyyy-MM-dd"
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            return sdf.format(calender!!.time)
        }

        private fun showCalendarDateDialog(mContext: Context, date: DatePickerDialog.OnDateSetListener, calender: Calendar?) {
            DatePickerDialog(mContext,date,
                    calender!!.get(Calendar.YEAR),
                    calender.get(Calendar.MONTH),
                    calender.get(Calendar.DAY_OF_MONTH))
                    .show()
        }

        fun getTime(mContext: Context, calender: Calendar, calenderTime: GetDateTime) {
            println(" 0000000000000000000  "+getFormatedDateTime(calender))
            val time = object : TimePickerDialog.OnTimeSetListener {
                override fun onTimeSet(p0: TimePicker?, p1: Int, p2: Int) {
                    calenderTime.getCalenderData(String.format("%02d:%02d", p1, p2))
                }
            }
            showCalendarTimeDialog(mContext, time, calender)
        }

        private fun showCalendarTimeDialog(mContext: Context, time: TimePickerDialog.OnTimeSetListener, calender: Calendar) {
            TimePickerDialog(mContext, R.style.AlertDialogTheme, time,
                    calender.get(Calendar.HOUR_OF_DAY)
                    , calender.get(Calendar.MINUTE),
                    true)
                    .show()
        }
        fun getFormatedDateTime(calender: Calendar?): String {
            val format = "yyyy-MM-dd hh::mm"
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            return sdf.format(calender!!.time)
        }


    }
}