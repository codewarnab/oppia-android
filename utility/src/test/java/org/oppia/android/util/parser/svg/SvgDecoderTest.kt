package org.oppia.android.util.parser.svg

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bumptech.glide.load.Options
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import java.io.ByteArrayInputStream

/** Tests for [SvgDecoder]. */
// FunctionName: test names are conventionally named with underscores.
@Suppress("FunctionName")
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(manifest = Config.NONE)
class SvgDecoderTest {
  private val decoder = SvgDecoder()

  @Test
  fun testHandles_svgDocument_returnsTrue() {
    assertThat(decoder.handles(SIMPLE_SVG.toStream(), Options())).isTrue()
  }

  @Test
  fun testHandles_svgWithXmlHeader_returnsTrue() {
    val svg = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n$SIMPLE_SVG"

    assertThat(decoder.handles(svg.toStream(), Options())).isTrue()
  }

  @Test
  fun testHandles_svgWithByteOrderMarkAndWhitespace_returnsTrue() {
    assertThat(decoder.handles("﻿  \n$SIMPLE_SVG".toStream(), Options())).isTrue()
  }

  @Test
  fun testHandles_pngHeader_returnsFalse() {
    val pngHeader = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

    assertThat(decoder.handles(ByteArrayInputStream(pngHeader), Options())).isFalse()
  }

  @Test
  fun testHandles_nonSvgXml_returnsFalse() {
    assertThat(decoder.handles("<html><body></body></html>".toStream(), Options())).isFalse()
  }

  @Test
  fun testHandles_emptyStream_returnsFalse() {
    assertThat(decoder.handles(ByteArrayInputStream(byteArrayOf()), Options())).isFalse()
  }

  @Test
  fun testDecode_svgDocument_returnsScalableVectorGraphic() {
    val result = decoder.decode(SIMPLE_SVG.toStream(), 10, 10, Options())

    assertThat(result.get()).isNotNull()
  }

  private companion object {
    private const val SIMPLE_SVG =
      "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"10\" height=\"10\"></svg>"

    private fun String.toStream() = ByteArrayInputStream(toByteArray())
  }
}
