package com.prayer.widget

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

data class PrayerInfo(
    val name: String,
    val minutesOfDay: Int
) {
    fun formatted(): String {
        val m = ((minutesOfDay % 1440) + 1440) % 1440
        val h24 = m / 60
        val min = m % 60
        val period = if (h24 >= 12) "م" else "ص"
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        return String.format("%d:%02d %s", h12, min, period)
    }
}

data class PrayerStatus(
    val prayers: List<PrayerInfo>,
    val next: PrayerInfo,
    val prev: PrayerInfo,
    val remainingText: String,
    val elapsedText: String
)

object PrayerCalculator {
    private const val LAT = 32.3429
    private const val LNG = 36.2080
    private const val TZ_HOURS = 3.0

    fun getStatus(): PrayerStatus {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+3"))
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val today = calcDay(year, month, day)
        val nextIdx = today.indexOfFirst { it.minutesOfDay > nowMin }

        val prev: PrayerInfo
        val next: PrayerInfo
        val remMin: Int
        val elapMin: Int

        if (nextIdx == -1) {
            prev = today.last()
            next = today.first()
            remMin = (1440 - nowMin) + next.minutesOfDay
            elapMin = nowMin - prev.minutesOfDay
        } else if (nextIdx == 0) {
            prev = today.last()
            next = today[0]
            remMin = next.minutesOfDay - nowMin
            elapMin = (1440 - prev.minutesOfDay) + nowMin
        } else {
            prev = today[nextIdx - 1]
            next = today[nextIdx]
            remMin = next.minutesOfDay - nowMin
            elapMin = nowMin - prev.minutesOfDay
        }

        return PrayerStatus(
            prayers = today,
            next = next,
            prev = prev,
            remainingText = formatDuration(remMin),
            elapsedText = formatDuration(elapMin)
        )
    }

    private fun formatDuration(totalMin: Int): String {
        val m = totalMin.coerceAtLeast(0)
        val h = m / 60
        val min = m % 60
        return if (h > 0) "${h} س و ${min} د" else "${min} دقيقة"
    }

    private fun calcDay(year: Int, month: Int, day: Int): List<PrayerInfo> {
        val jd = julianDate(year, month, day) - LNG / (15.0 * 24.0)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))

        val dhuhr = 12.0 + TZ_HOURS - LNG / 15.0 - eqt
        val fajr = dhuhr - sunAngleTime(18.0, decl)
        val sunrise = dhuhr - sunAngleTime(0.833, decl)
        val asr = dhuhr + asrTime(1.0, decl)
        val maghrib = dhuhr + sunAngleTime(0.833, decl)
        val isha = dhuhr + sunAngleTime(18.0, decl)

        return listOf(
            PrayerInfo("الفجر", toMin(fajr)),
            PrayerInfo("الشروق", toMin(sunrise)),
            PrayerInfo("الظهر", toMin(dhuhr)),
            PrayerInfo("العصر", toMin(asr)),
            PrayerInfo("المغرب", toMin(maghrib)),
            PrayerInfo("العشاء", toMin(isha))
        )
    }

    private fun toMin(hours: Double): Int = (fixHour(hours) * 60.0).roundToInt()

    private fun sunAngleTime(angle: Double, decl: Double): Double {
        val term = (-dsin(angle) - dsin(decl) * dsin(LAT)) / (dcos(decl) * dcos(LAT))
        return dacos(term.coerceIn(-1.0, 1.0)) / 15.0
    }

    private fun asrTime(factor: Double, decl: Double): Double {
        val angle = -datan(1.0 / (factor + dtan(abs(LAT - decl))))
        return sunAngleTime(angle, decl)
    }

    private fun julianDate(y: Int, m: Int, d: Int): Double {
        var yr = y; var mo = m
        if (mo <= 2) { yr -= 1; mo += 12 }
        val a = floor(yr / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (yr + 4716)) + floor(30.6001 * (mo + 1)) + d + b - 1524.5
    }

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun dasin(x: Double) = Math.toDegrees(asin(x))
    private fun dacos(x: Double) = Math.toDegrees(acos(x))
    private fun datan(x: Double) = Math.toDegrees(atan(x))
    private fun datan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun fixAngle(a: Double) = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double) = a - 24.0 * floor(a / 24.0)
}
