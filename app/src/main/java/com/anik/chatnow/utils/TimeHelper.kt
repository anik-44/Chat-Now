package com.anik.chatnow.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeHelper {

    fun getTimeAgo(time: Long): String {
        val diff = System.currentTimeMillis() - time
        val minutes = diff / 60000
        return when {
            minutes < 1 -> "just now"
            minutes < 60 -> "$minutes minutes ago"
            minutes < 1440 -> "${minutes / 60} hours ago"
            else -> "${minutes / 1440} days ago"
        }
    }


    fun getTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}