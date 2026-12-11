package org.oppia.android.util.parser.image

import com.bumptech.glide.load.Options
import com.bumptech.glide.load.engine.Resource
import com.bumptech.glide.load.resource.SimpleResource
import com.bumptech.glide.load.resource.transcode.ResourceTranscoder
import org.oppia.android.util.parser.svg.ScalableVectorGraphic

/** Transcoder for [ScalableVectorGraphic]s to [OppiaImage.SvgImage]s. */
class SvgImageTranscoder : ResourceTranscoder<ScalableVectorGraphic, OppiaImage.SvgImage> {
  override fun transcode(
    toTranscode: Resource<ScalableVectorGraphic>,
    options: Options
  ): Resource<OppiaImage.SvgImage> = SimpleResource(OppiaImage.SvgImage(toTranscode.get()))
}
