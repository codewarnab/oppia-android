package org.oppia.android.util.parser.image

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.resource.SimpleResource
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.oppia.android.util.parser.svg.ScalableVectorGraphic
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

/** Tests for [SvgImageTranscoder]. */
// FunctionName: test names are conventionally named with underscores.
@Suppress("FunctionName")
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(manifest = Config.NONE)
class SvgImageTranscoderTest {
  private val transcoder = SvgImageTranscoder()

  @Test
  fun testTranscode_returnsSvgImageWithSameSvg() {
    val svg = ScalableVectorGraphic(SIMPLE_SVG)

    val result = transcoder.transcode(SimpleResource(svg), Options())

    assertThat(result.get().svg).isSameInstanceAs(svg)
  }

  @Test
  fun testTranscode_resultIsSvgImage() {
    val svg = ScalableVectorGraphic(SIMPLE_SVG)

    val result = transcoder.transcode(SimpleResource(svg), Options())

    assertThat(result.get()).isInstanceOf(OppiaImage.SvgImage::class.java)
  }

  private companion object {
    private const val SIMPLE_SVG =
      "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"10\" height=\"10\"></svg>"
  }
}
