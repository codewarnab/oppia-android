package org.oppia.android.util.parser.image

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.oppia.android.util.parser.svg.ScalableVectorGraphic
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

/** Tests for [OppiaImage]. */
// FunctionName: test names are conventionally named with underscores.
@Suppress("FunctionName")
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(manifest = Config.NONE)
class OppiaImageTest {
  @Test
  fun testBitmapImage_holdsBitmap() {
    val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)

    val image: OppiaImage = OppiaImage.BitmapImage(bitmap)

    assertThat(image).isInstanceOf(OppiaImage.BitmapImage::class.java)
    assertThat((image as OppiaImage.BitmapImage).bitmap).isSameInstanceAs(bitmap)
  }

  @Test
  fun testSvgImage_holdsSvg() {
    val svg = ScalableVectorGraphic("<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>")

    val image: OppiaImage = OppiaImage.SvgImage(svg)

    assertThat(image).isInstanceOf(OppiaImage.SvgImage::class.java)
    assertThat((image as OppiaImage.SvgImage).svg).isSameInstanceAs(svg)
  }

  @Test
  fun testBitmapImage_sameBitmap_areEqual() {
    val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)

    assertThat(OppiaImage.BitmapImage(bitmap)).isEqualTo(OppiaImage.BitmapImage(bitmap))
  }
}
