package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.WonderCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Wonder Uganda", appName)
    }

    @Test
    fun `catalog releases and tracks are populated`() {
        assertTrue(WonderCatalog.releases.isNotEmpty())
        assertTrue(WonderCatalog.tracks.size >= 9)
        WonderCatalog.releases.forEach { release ->
            assertTrue(
                "Release ${release.title} should have tracks",
                WonderCatalog.tracksForRelease(release.id).isNotEmpty()
            )
        }
    }
}
