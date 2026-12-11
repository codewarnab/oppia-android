package org.oppia.android.util.parser.image

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import com.bumptech.glide.Glide
import com.bumptech.glide.Registry
import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.module.AppGlideModule
import org.oppia.android.util.parser.math.MathBitmapModelLoader
import org.oppia.android.util.parser.math.MathModel
import org.oppia.android.util.parser.svg.ScalableVectorGraphic
import org.oppia.android.util.parser.svg.SvgDecoder
import java.io.InputStream
import java.nio.ByteBuffer

/**
 * Custom [AppGlideModule] to enable loading images from
 * [org.oppia.android.util.caching.AssetRepository] via Glide.
 */
@GlideModule
class RepositoryGlideModule : AppGlideModule() {
  override fun registerComponents(context: Context, glide: Glide, registry: Registry) {
    registry.register(
      Bitmap::class.java,
      OppiaImage.BitmapImage::class.java,
      BitmapImageTranscoder()
    )
    registry.register(
      ScalableVectorGraphic::class.java,
      OppiaImage.SvgImage::class.java,
      SvgImageTranscoder()
    )

    // The SVG decoder is prepended so that it's tried before Glide's bitmap decoders. It only handles
    // streams whose contents look like SVGs, so other image types fall through to the bitmap path.
    registry.prepend(InputStream::class.java, ScalableVectorGraphic::class.java, SvgDecoder())
    registry.append(
      ImageAssetFetcher::class.java,
      InputStream::class.java,
      RepositoryModelLoader.Factory()
    )

    registry.append(
      MathModel::class.java,
      ByteBuffer::class.java,
      MathBitmapModelLoader.Factory(
        context as? Application ?: context.applicationContext as Application
      )
    )
  }
}
