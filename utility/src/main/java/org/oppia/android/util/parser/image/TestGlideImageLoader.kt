package org.oppia.android.util.parser.image

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import org.oppia.android.util.parser.math.MathModel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [TestGlideImageLoader] is designed to be used in tests. It uses real [GlideImageLoader]
 * except for [loadDrawable]. [loadDrawable] function is overridden to work with drawable matchers
 * in unit tests.
 */
@Singleton
class TestGlideImageLoader @Inject constructor(
  private val glideImageLoader: GlideImageLoader
) : ImageLoader {
  private val availableBitmaps = mutableMapOf<String, Int>()
  private val loadedImages = mutableListOf<String>()
  private val loadedMathDrawables = mutableListOf<MathModel>()

  override fun loadImage(
    imageUrl: String,
    target: ImageTarget<OppiaImage>,
    transformations: List<ImageTransformation>
  ) {
    loadedImages += imageUrl
    val filename = imageUrl.substringAfterLast('/')
    if (filename in availableBitmaps) {
      check(target is ImageViewTarget) {
        "Only ImageViewTarget-type loads are supported to be overwritten in TestGlideImageLoader."
      }
      target.imageView.setImageResource(availableBitmaps.getValue(filename))
    } else glideImageLoader.loadImage(imageUrl, target, transformations)
  }

  /**
   * [loadDrawable] can be used in tests to match drawable ids:
   * `matches(withDrawable([imageDrawableResId]))`.
   *
   * Real [loadDrawable] in [GlideImageLoader] cannot be tested using such drawable matchers.
   */
  override fun loadDrawable(
    imageDrawableResId: Int,
    target: ImageTarget<Drawable>,
    transformations: List<ImageTransformation>
  ) {
    if (target is ImageViewTarget) {
      target.imageView.setImageResource(imageDrawableResId)
    }
  }

  override fun loadMathDrawable(
    rawLatex: String,
    lineHeight: Float,
    useInlineRendering: Boolean,
    equationColor: Int,
    target: ImageTarget<Bitmap>
  ) {
    loadedMathDrawables += MathModel(rawLatex, lineHeight, useInlineRendering, equationColor)
    glideImageLoader.loadMathDrawable(
      rawLatex, lineHeight,
      useInlineRendering, equationColor, target
    )
  }

  /**
   * Sets a test bitmap to load when [loadImage] is called, based on a specified filename.
   *
   * The image loaded will correspond to [imageDrawableResId] instead of being loaded from the
   * requested image URL.
   *
   * Subsequent calls to this method will override any previous arrangements. Multiple filenames may
   * point to the same drawable IDs. Referenced drawables do not actually need to be bitmaps (they
   * can be any types of drawable).
   */
  fun arrangeBitmap(filename: String, @DrawableRes imageDrawableResId: Int) {
    availableBitmaps[filename] = imageDrawableResId
  }

  /**
   * Returns the list of image URLs that have been loaded via [loadImage] since the start of the
   * application. Note that the image type (bitmap or SVG) is only known after Glide decodes it.
   */
  fun getLoadedImages(): List<String> = loadedImages

  /** Returns the list of renderable math LaTeX [MathModel]s that have been loaded as drawables. */
  fun getLoadedMathDrawables(): List<MathModel> = loadedMathDrawables
}
