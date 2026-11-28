package com.zenfocus.pro

import com.zenfocus.pro.data.model.SoundPreset
import com.zenfocus.pro.service.BonsaiGrowthStage
import com.zenfocus.pro.service.FocusRuntimeStateHolder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZenFocusUnitTest {

    @Test
    fun `Om Chanting is priority order 1 and default sound preset`() {
        assertEquals(SoundPreset.OM_CHANTING, SoundPreset.DEFAULT)
        assertEquals(1, SoundPreset.OM_CHANTING.order)
        assertEquals("Om Chanting (ॐ)", SoundPreset.OM_CHANTING.displayName)
    }

    @Test
    fun `BonsaiGrowthStage progresses smoothly from seedling to luminous zen`() {
        assertEquals(BonsaiGrowthStage.SEEDLING, BonsaiGrowthStage.fromProgress(0.0f))
        assertEquals(BonsaiGrowthStage.SPROUT, BonsaiGrowthStage.fromProgress(0.30f))
        assertEquals(BonsaiGrowthStage.CANOPY, BonsaiGrowthStage.fromProgress(0.60f))
        assertEquals(BonsaiGrowthStage.LUMINOUS_ZEN, BonsaiGrowthStage.fromProgress(0.92f))
    }

    @Test
    fun `FocusRuntimeStateHolder blocks package only when active and unpaused`() {
        FocusRuntimeStateHolder.updateState {
            it.copy(
                isRunning = true,
                isPaused = false,
                strictBlockerEnabled = true,
                blockedPackages = setOf("com.distracting.social")
            )
        }
        assertTrue(FocusRuntimeStateHolder.isPackageCurrentlyBlocked("com.distracting.social"))
        assertFalse(FocusRuntimeStateHolder.isPackageCurrentlyBlocked("com.zenfocus.pro"))

        FocusRuntimeStateHolder.updateState { it.copy(isPaused = true) }
        assertFalse(FocusRuntimeStateHolder.isPackageCurrentlyBlocked("com.distracting.social"))
    }
}
