package org.oppia.android.util.parser.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.Transformation
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.Resource
import com.bumptech.glide.load.resource.SimpleResource
import com.bumptech.glide.request.RequestOptions
import org.oppia.android.util.caching.AssetRepository
import org.oppia.android.util.parser.math.MathModel
import org.oppia.android.util.parser.svg.BlockPictureDrawable
import org.oppia.android.util.parser.svg.ScalableVectorGraphic
import org.oppia.android.util.parser.svg.SvgBlurTransformation
import org.oppia.android.util.parser.svg.SvgDecoder
import org.oppia.android.util.platformparameter.LoadImagesFromAssets
import org.oppia.android.util.platformparameter.PlatformParameterValue
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/** An [ImageLoader] that uses Glide. */
@Singleton
class GlideImageLoader @Inject constructor(
  context: Context,
  @LoadImagesFromAssets private val loadImagesFromAssets: PlatformParameterValue<Boolean>,
  private val assetRepository: AssetRepository
) : ImageLoader {
  private val glide by lazy { Glide.with(context) }
  private val bitmapBlurTransformation by lazy { BitmapBlurTransformation(context) }
  private val pictureBitmapBlurTransformation by lazy { SvgBlurTransformation() }

  override fun loadBitmap(
    imageUrl: String,
    target: ImageTarget<OppiaImage>,
    transformations: List<ImageTransformation>
  ) {
    glide
      .`as`(OppiaImage.BitmapImage::class.java)
      .load(loadImage(imageUrl))
      .transform(*transformations.toBitmapGlideTransformations().toTypedArray())
      .asOppiaImageRequest()
      .intoOppiaImageTarget(target)
  }

  override fun loadSvg(
    imageUrl: String,
    target: ImageTarget<OppiaImage>,
    transformations: List<ImageTransformation>
  ) {
    // TODO(#45): Ensure the image caching flow is properly hooked up.
    glide
      .`as`(OppiaImage.SvgImage::class.java)
      .fitCenter()
      .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
      .apply(SvgDecoder.createLoadSvgFromPipelineOption())
      .load(loadImage(imageUrl))
      .transformWithAll(transformations.toPictureGlideTransformations(imageUrl))
      .asOppiaImageRequest()
      .intoOppiaImageTarget(target)
  }

  override fun loadDrawable(
    imageDrawableResId: Int,
    target: ImageTarget<Drawable>,
    transformations: List<ImageTransformation>
  ) {
    glide
      .asDrawable()
      .load(imageDrawableResId)
      .transform(*transformations.toBitmapGlideTransformations().toTypedArray())
      .intoTarget(target)
  }

  override fun loadMathDrawable(
    rawLatex: String,
    lineHeight: Float,
    useInlineRendering: Boolean,
    equationColor: Int,
    target: ImageTarget<Bitmap>
  ) {
    glide
      .asBitmap()
      .load(MathModel(rawLatex, lineHeight, useInlineRendering, equationColor))
      .intoTarget(target)
  }

  private fun loadImage(imageUrl: String): Any = when {
    loadImagesFromAssets.value -> object : ImageAssetFetcher {
      override fun fetchImage(): ByteArray =
        assetRepository.loadImageAssetFromLocalAssets(imageUrl)()

      override fun getImageIdentifier(): String = imageUrl
    }
    else -> imageUrl
  }

  private fun <T> RequestBuilder<T>.intoTarget(target: ImageTarget<T>) = when (target) {
    is CustomImageTarget -> into(target.customTarget)
    is ImageViewTarget -> into(target.imageView)
  }

  // Requesting the specific subtype (rather than OppiaImage) ensures Glide only considers the
  // matching decode path. Widening afterwards is safe since every subtype is an OppiaImage.
  @Suppress("UNCHECKED_CAST")
  private fun RequestBuilder<out OppiaImage>.asOppiaImageRequest(): RequestBuilder<OppiaImage> =
    this as RequestBuilder<OppiaImage>

  private fun RequestBuilder<OppiaImage>.intoOppiaImageTarget(target: ImageTarget<OppiaImage>) {
    when (target) {
      is CustomImageTarget -> into(target.customTarget)
      is ImageViewTarget -> {
        applyScaleTypeOf(target.imageView).into(OppiaImageViewTarget(target.imageView))
      }
    }
  }

  // Glide only applies an ImageView's scale type automatically when loading a Bitmap or Drawable
  // directly into the view (see RequestBuilder.into(ImageView)), so it's mirrored here.
  private fun RequestBuilder<OppiaImage>.applyScaleTypeOf(
    imageView: ImageView
  ): RequestBuilder<OppiaImage> {
    if (isTransformationSet || !isTransformationAllowed) return this
    return when (imageView.scaleType) {
      ImageView.ScaleType.CENTER_CROP -> optionalCenterCrop()
      ImageView.ScaleType.CENTER_INSIDE -> optionalCenterInside()
      ImageView.ScaleType.FIT_CENTER,
      ImageView.ScaleType.FIT_START,
      ImageView.ScaleType.FIT_END -> optionalFitCenter()
      ImageView.ScaleType.FIT_XY -> optionalCenterInside()
      else -> this
    }
  }

  /** A Glide [ImageView] target that renders [OppiaImage]s as drawables. */
  private class OppiaImageViewTarget(
    imageView: ImageView
  ) : com.bumptech.glide.request.target.ImageViewTarget<OppiaImage>(imageView) {
    override fun setResource(resource: OppiaImage?) {
      view.setImageDrawable(
        when (resource) {
          is OppiaImage.BitmapImage -> BitmapDrawable(view.resources, resource.bitmap)
          is OppiaImage.SvgImage -> BlockPictureDrawable(view.context, resource.svg)
          null -> null
        }
      )
    }
  }

  private fun <T> RequestBuilder<T>.transformWithAll(
    transformations: List<Transformation<ScalableVectorGraphic>>
  ): RequestBuilder<T> {
    return transformations.fold(this) { builder, transformation ->
      builder.transform(ScalableVectorGraphic::class.java, transformation)
    }
  }

  private fun List<ImageTransformation>.toBitmapGlideTransformations():
    List<Transformation<Bitmap>> {
      return map {
        when (it) {
          ImageTransformation.BLUR -> bitmapBlurTransformation
        }
      }
    }

  private fun List<ImageTransformation>.toPictureGlideTransformations(imageUrl: String):
    List<Transformation<ScalableVectorGraphic>> {
      return map {
        when (it) {
          ImageTransformation.BLUR -> pictureBitmapBlurTransformation
        }
      } + UpdatePictureDrawableSize(imageUrl)
    }

  private class UpdatePictureDrawableSize(
    private val url: String
  ) : Transformation<ScalableVectorGraphic> {
    private val filename by lazy { Uri.parse(url).lastPathSegment }

    private val extractedWidth by lazy {
      filename?.let(WIDTH_REGEX::find)?.destructured?.component1()?.toIntOrNull()
    }
    private val extractedHeight by lazy {
      filename?.let(HEIGHT_REGEX::find)?.destructured?.component1()?.toIntOrNull()
    }

    override fun updateDiskCacheKey(messageDigest: MessageDigest) {
      messageDigest.update(ID.toByteArray())
      messageDigest.update(url.toByteArray())
    }

    override fun transform(
      context: Context,
      toTransform: Resource<ScalableVectorGraphic>,
      outWidth: Int,
      outHeight: Int
    ): Resource<ScalableVectorGraphic> {
      return SimpleResource(
        toTransform.get().also {
          it.initializeWithExtractedDimensions(extractedWidth, extractedHeight)
        }
      )
    }

    private companion object {
      // See: https://bumptech.github.io/glide/doc/transformations.html#required-methods.
      private val ID = UpdatePictureDrawableSize::class.java.name

      private val WIDTH_REGEX by lazy { "width_(\\d+)".toRegex() }
      private val HEIGHT_REGEX by lazy { "height_(\\d+)".toRegex() }
    }
  }
}
