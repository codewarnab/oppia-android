package org.oppia.android.util.parser.image

import android.graphics.Bitmap
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.engine.Resource
import com.bumptech.glide.load.resource.transcode.ResourceTranscoder

/** Transcoder for [Bitmap]s to [OppiaImage.BitmapImage]s. */
class BitmapImageTranscoder : ResourceTranscoder<Bitmap, OppiaImage.BitmapImage> {
  override fun transcode(
    toTranscode: Resource<Bitmap>,
    options: Options
  ): Resource<OppiaImage.BitmapImage> = BitmapImageResource(toTranscode)

  /**
   * A [Resource] that wraps the underlying [Bitmap] resource so that Glide's memory cache sees the
   * bitmap's real size, and so the bitmap is returned to Glide's pool when this is recycled.
   */
  private class BitmapImageResource(
    private val bitmapResource: Resource<Bitmap>
  ) : Resource<OppiaImage.BitmapImage> {
    private val image by lazy { OppiaImage.BitmapImage(bitmapResource.get()) }

    override fun getResourceClass(): Class<OppiaImage.BitmapImage> =
      OppiaImage.BitmapImage::class.java

    override fun get(): OppiaImage.BitmapImage = image

    override fun getSize(): Int = bitmapResource.size

    override fun recycle() = bitmapResource.recycle()
  }
}
