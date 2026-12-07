package com.trackr.feature.bus.home

import com.trackr.core.model.FavoriteGroup
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * 收藏 chips 的按时段默认分组：06:00–09:00 → 上班通勤，16:00–19:00 → 回家线路，其余「全部」。
 * 边界：含 06:00 / 16:00，不含 09:00 / 19:00。
 */
class AutoFavoriteGroupTest {

    private val zone = TimeZone.of("Asia/Shanghai")

    private val groups = listOf(
        FavoriteGroup(id = "commute", name = "上班通勤", sortOrder = 0, isDefault = true),
        FavoriteGroup(id = "home", name = "回家线路", sortOrder = 1, isDefault = true),
        FavoriteGroup(id = "train", name = "火车出差", sortOrder = 2),
    )

    private fun at(hour: Int, minute: Int = 0): Long =
        LocalDateTime(2026, 12, 7, hour, minute, 0).toInstant(zone).toEpochMilliseconds()

    private fun pick(hour: Int, minute: Int = 0, groups: List<FavoriteGroup> = this.groups): String? =
        defaultFavoriteGroupId(at(hour, minute), groups, zone)

    @Test
    fun morningPeakDefaultsToCommute() {
        assertNull(pick(5, 59))
        assertEquals("commute", pick(6, 0))
        assertEquals("commute", pick(8, 59))
    }

    @Test
    fun morningPeakEndsAtNine() {
        assertNull(pick(9, 0))
        assertNull(pick(12, 0))
        assertNull(pick(15, 59))
    }

    @Test
    fun eveningPeakDefaultsToHome() {
        assertEquals("home", pick(16, 0))
        assertEquals("home", pick(18, 59))
        assertNull(pick(19, 0))
        assertNull(pick(23, 59))
        assertNull(pick(0, 0))
    }

    @Test
    fun fallsBackToAllWhenGroupMissing() {
        val onlyTrain = listOf(FavoriteGroup(id = "train", name = "火车出差"))
        assertNull(pick(7, 0, onlyTrain))
        assertNull(pick(17, 0, onlyTrain))
    }

    @Test
    fun matchesByNameWhenIdIsNotTheBuiltInOne() {
        val renamedIds = listOf(
            FavoriteGroup(id = "g_work", name = "上班通勤"),
            FavoriteGroup(id = "g_back", name = "回家线路"),
        )
        assertEquals("g_work", pick(7, 0, renamedIds))
        assertEquals("g_back", pick(17, 0, renamedIds))
    }

    @Test
    fun prefersIdOverName() {
        val both = listOf(
            FavoriteGroup(id = "commute", name = "随便改的名字"),
            FavoriteGroup(id = "other", name = "上班通勤"),
        )
        assertEquals("commute", pick(7, 0, both))
    }
}
