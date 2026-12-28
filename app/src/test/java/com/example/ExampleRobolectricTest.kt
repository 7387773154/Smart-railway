package com.example

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.example.notifications.TatkalNotificationConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Smart Railway`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Smart Railway", context.getString(R.string.app_name))
    }

    @Test
    fun `tatkal notification channel is registered`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        TatkalNotificationConstants.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = manager.getNotificationChannel(TatkalNotificationConstants.CHANNEL_ID)
            assertNotNull("Expected tatkal reminder notification channel", channel)
        }
    }
}
