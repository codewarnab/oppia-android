package org.oppia.android.util.parser.svg

import com.bumptech.glide.load.Options
import com.bumptech.glide.load.ResourceDecoder
import com.bumptech.glide.load.engine.Resource
import com.bumptech.glide.load.resource.SimpleResource
import java.io.InputStream

/**
 * Decodes an SVG internal representation from an {@link InputStream}.
 *
 * This decoder only handles streams whose contents look like an SVG document, so it can be
 * registered ahead of Glide's bitmap decoders and let them handle every other image type.
 */
class SvgDecoder : ResourceDecoder<InputStream?, ScalableVectorGraphic?> {

  override fun handles(source: InputStream, options: Options): Boolean = looksLikeSvg(source)

  override fun decode(
    source: InputStream,
    width: Int,
    height: Int,
    options: Options
  ): Resource<ScalableVectorGraphic?> {
    val svgSource = source.bufferedReader().readLines().joinToString(separator = "\n")
    return SimpleResource(ScalableVectorGraphic(svgSource))
  }

  companion object {
    /** The number of leading bytes inspected when checking whether a stream is an SVG. */
    private const val SNIFF_BYTE_COUNT = 4096

    /**
     * Returns whether the start of [source] looks like an SVG document. Glide rewinds the stream
     * before decoding, so reading from it here is safe.
     */
    fun looksLikeSvg(source: InputStream): Boolean {
      val buffer = ByteArray(SNIFF_BYTE_COUNT)
      var total = 0
      while (total < buffer.size) {
        val read = source.read(buffer, total, buffer.size - total)
        if (read <= 0) break
        total += read
      }
      val prefix = String(buffer, 0, total, Charsets.UTF_8).removePrefix("\uFEFF").trimStart()
      if (!prefix.startsWith("<")) return false
      return prefix.contains("<svg", ignoreCase = true)
    }
  }
}
