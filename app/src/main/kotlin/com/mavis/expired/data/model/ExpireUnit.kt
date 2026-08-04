package com.mavis.expired.data.model

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * 过期时长单位
 */
enum class ExpireUnit(val displayName: String, val chronoUnit: ChronoUnit) {
    MINUTE("分钟", ChronoUnit.MINUTES),
    HOUR("小时", ChronoUnit.HOURS),
    DAY("天", ChronoUnit.DAYS),
    MONTH("月", ChronoUnit.MONTHS),
    YEAR("年", ChronoUnit.YEARS);

    companion object {
        fun fromName(name: String?): ExpireUnit =
            values().firstOrNull { it.name == name } ?: DAY
    }
}
