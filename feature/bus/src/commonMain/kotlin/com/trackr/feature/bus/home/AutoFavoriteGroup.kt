package com.trackr.feature.bus.home

import com.trackr.core.data.repository.FavoriteItemOrder
import com.trackr.core.model.FavoriteGroup
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** 上班时段：06:00–09:00（含 06:00，不含 09:00） */
private val COMMUTE_HOURS = 6 until 9

/** 回家时段：16:00–19:00（含 16:00，不含 19:00） */
private val HOME_HOURS = 16 until 19

/**
 * 收藏 chips 的按时段默认值：早高峰默认「上班通勤」，晚高峰默认「回家线路」，其余时段「全部」（null）。
 *
 * 只在用户这次没有手动点过 chips 时使用（见 `BusHomeViewModel.refreshDefaultFavoriteGroup`）；
 * 分组的 id 优先（用户改了分组名字也照样命中），名字兜底一次。
 * 该时段的默认分组不存在时回落到「全部」，不硬造一个。
 */
fun defaultFavoriteGroupId(
    nowMillis: Long,
    groups: List<FavoriteGroup>,
    zone: TimeZone = TimeZone.currentSystemDefault()
): String? {
    val hour = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(zone).hour
    val wantedId = when (hour) {
        in COMMUTE_HOURS -> FavoriteItemOrder.COMMUTE_GROUP_ID
        in HOME_HOURS -> FavoriteItemOrder.HOME_GROUP_ID
        else -> return null
    }
    groups.firstOrNull { it.id == wantedId }?.let { return it.id }
    val wantedName = if (wantedId == FavoriteItemOrder.COMMUTE_GROUP_ID) "上班通勤" else "回家线路"
    return groups.firstOrNull { it.name == wantedName }?.id
}
