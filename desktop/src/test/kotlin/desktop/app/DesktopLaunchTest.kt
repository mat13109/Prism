package desktop.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DesktopLaunchTest {
    @Test fun gamescopeStartsFullscreenWithoutProbingTheTray() {
        for (env in listOf(
            mapOf("GAMESCOPE_WAYLAND_DISPLAY" to "gamescope-0"),
            mapOf("STEAM_GAME_DISPLAY_0" to ":1"),
            mapOf("XDG_CURRENT_DESKTOP" to "Gamescope:KDE"),
        )) {
            val fullscreen = launchFullscreen(emptyArray(), env)
            assertTrue(fullscreen)
            var checked = false
            val tray = canUseTray(fullscreen) { checked = true; true }
            assertFalse(checked)
            assertFalse(tray)
            assertEquals(WindowCloseAction.QUIT, windowCloseAction(keepPlayingInTray = true, trayAvailable = tray))
        }
    }

    @Test fun fullscreenShortcutAlsoWorksWhenTheEnvironmentIsFiltered() {
        val fullscreen = launchFullscreen(arrayOf("--fullscreen"), emptyMap())
        assertTrue(fullscreen)
        assertFalse(canUseTray(fullscreen) { true })
    }

    @Test fun regularDesktopKeepsTraySupportEvenIfLaunchedFromSteam() {
        val fullscreen = launchFullscreen(emptyArray(), mapOf("SteamAppId" to "1234", "XDG_CURRENT_DESKTOP" to "KDE"))
        assertFalse(fullscreen)
        assertTrue(canUseTray(fullscreen) { true })
        assertFalse(canUseTray(fullscreen) { false })
        assertFalse(canUseTray(fullscreen) { error("tray unavailable") })
    }
}
