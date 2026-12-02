package com.pillpal.domain.model

/**
 * 提醒的重复类型。
 * Part 6（提醒通知）会根据它计算下一次提醒时间。
 */
enum class RecurrenceType {
    ONCE,
    DAILY,
    WEEKLY,
    MONTHLY
}
