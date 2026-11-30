package com.example.solotieba.level

object ForumLevel {
    // 索引 0 对应 1 级，索引 17 对应 18 级
    private val thresholds = longArrayOf(
        1L, 5L, 15L, 30L, 50L, 100L, 200L, 500L, 1000L,
        2000L, 3000L, 6000L, 10000L, 18000L, 30000L, 60000L,
        100000L, 300000L
    )

    fun levelOf(exp: Long): Int {
        var level = 1
        for (i in thresholds.indices) {
            if (exp >= thresholds[i]) level = i + 1 else break
        }
        return level.coerceAtMost(18)
    }

    fun expToNext(exp: Long): Long? {
        val lv = levelOf(exp)
        return if (lv >= 18) null else thresholds[lv] - exp
    }

    fun titleOf(level: Int): String = when (level) {
        1 -> "初级粉丝"; 2 -> "中级粉丝"; 3 -> "高级粉丝"
        4, 5 -> "正式会员"; 6, 7 -> "核心会员"
        8, 9 -> "铁杆会员"; 10, 11 -> "知名人士"
        12, 13 -> "人气楷模"; 14, 15 -> "意见领袖"
        16 -> "进阶元老"; 17 -> "资深元老"; 18 -> "荣耀元老"
        else -> ""
    }
}