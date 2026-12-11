package org.oppia.android.util.parser.image

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.engine.Resource
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

/** Tests for [BitmapImageTranscoder]. */
// FunctionName: test names are conventionally named with underscores.
@Suppress("FunctionName")
@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(manifest = Config.NONE)
class BitmapImageTranscoderTest {
  private val transcoder = BitmapImageTranscoder()

  @Test
  fun testTranscode_returnsBitmapImageWithSameBitmap() {
    val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)

    val result = transcoder.transcode(FakeBitmapResource(bitmap), Options())

    assertThat(result.get()).isEqualTo(OppiaImage.BitmapImage(bitmap))
    assertThat(result.get().bitmap).isSameInstanceAs(bitmap)
  }

  @Test
  fun testTranscode_resourceClass_isBitmapImage() {
    val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)

    val result = transcoder.transcode(FakeBitmapResource(bitmap), Options())

    assertThat(result.resourceClass).isEqualTo(OppiaImage.BitmapImage::class.java)
  }

  @Test
  fun testTranscode_size_matchesUnderlyingBitmapResource() {
    val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
    val bitmapResource = FakeBitmapResource(bitmap, size = 1234)

    val result = transcoder.transcode(bitmapResource, Options())

    assertThat(result.size).isEqualTo(1234)
  }

  @Test
  fun testTranscode_recycle_recyclesUnderlyingBitmapResource() {
    val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
    val bitmapResource = FakeBitmapResource(bitmap)

    transcoder.transcode(bitmapResource, Options()).recycle()

    assertThat(bitmapResource.wasRecycled).isTrue()
  }

  private class FakeBitmapResource(
    private val bitmap: Bitmap,
    private val size: Int = 1
  ) : Resource<Bitmap> {
    var wasRecycled = false
      private set

    override fun getResourceClass(): Class<Bitmap> = Bitmap::class.java

    override fun get(): Bitmap = bitmap

    override fun getSize(): Int = size

    override fun recycle() {
      wasRecycled = true
    }
  }
}
