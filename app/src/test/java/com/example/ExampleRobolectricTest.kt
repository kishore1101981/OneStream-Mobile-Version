package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `company name concatenates to standard onestreamcloud url`() {
    org.junit.Assert.assertEquals(
      "https://generalmills.onestreamcloud.com",
      OneStreamCompanyDirectory.buildServerUrl("General Mills"),
    )
    org.junit.Assert.assertEquals(
      "https://flex.onestreamcloud.com",
      OneStreamCompanyDirectory.buildServerUrl("Flex"),
    )
    org.junit.Assert.assertEquals(
      "https://boydcorp.onestreamcloud.com",
      OneStreamCompanyDirectory.buildServerUrl("Boyd Corporation"),
    )
    org.junit.Assert.assertEquals(
      "Logitech",
      OneStreamCompanyDirectory.inferCompanyNameFromServerUrl("https://logitech.onestreamcloud.com"),
    )
    org.junit.Assert.assertEquals(
      "Toyota",
      OneStreamCompanyDirectory.inferCompanyNameFromServerUrl("https://toyota.onestreamcloud.com"),
    )
  }
}
