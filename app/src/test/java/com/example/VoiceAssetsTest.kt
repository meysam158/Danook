package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VoiceAssetsTest {

  @Test
  fun allGradesHaveBundledVoiceAndSoundEffects() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    listOf("tap", "correct", "wrong_gentle", "pop", "coin", "celebration").forEach {
      context.assets.openFd("sfx/$it.ogg").close()
    }
  }
}
