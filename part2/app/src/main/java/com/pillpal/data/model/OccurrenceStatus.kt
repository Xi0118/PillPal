package com.pillpal.data.model

/**
 * 单次提醒（occurrence）的状态。
 * 状态机（Part 3 实现）：PENDING -> TAKEN / SNOOZED（超时未处理归为 MISSED）。
 */
enum class OccurrenceStatus {
    PENDING,
    TAKEN,
    SNOOZED,
    MISSED
}
