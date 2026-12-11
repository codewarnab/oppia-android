package org.oppia.android.util.parser.image

import android.graphics.Bitmap
import org.oppia.android.util.parser.svg.ScalableVectorGraphic

/**
 * An image loaded by [ImageLoader], which may be either a raster [Bitmap] or a parsed
 * [ScalableVectorGraphic].
 *
 * Receivers decide how to render the image (for example, an SVG may be rendered either as a block
 * image or in-line with text).
 */
sealed class OppiaImage {
  /** An [OppiaImage] backed by a decoded [bitmap]. */
  data class BitmapImage(val bitmap: Bitmap) : OppiaImage()

  /** An [OppiaImage] backed by a parsed (and possibly transformed) [svg]. */
  data class SvgImage(val svg: ScalableVectorGraphic) : OppiaImage()
}
