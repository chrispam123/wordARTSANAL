package com.artesanal.word.io

import com.artesanal.word.core.layout.PageLayoutEngine
import com.artesanal.word.core.model.Document
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam

/**
 * Exportador nativo a PDF 1.4 multipágina A4 (595 x 842 pt) sin dependencias externas.
 * Renderiza cada hoja limpia en alta resolución (200 DPI) usando EditorialPageRenderer
 * y ensambla un documento PDF estándar compatible con cualquier visor (Edge, Acrobat, Chrome, etc.).
 */
object DocumentPdfExporter {

    private const val EXPORT_DPI = 200f

    fun exportToPdf(
        document: Document,
        outputFile: File,
        showPageNumbers: Boolean? = null
    ): File {
        val pages = PageLayoutEngine.layout(document)
        val includeNumbers = showPageNumbers ?: (pages.size > 1)
        val scale = EXPORT_DPI / 72f
        val imgWidth = (EditorialPageRenderer.A4_WIDTH_PT * scale).toInt()
        val imgHeight = (EditorialPageRenderer.A4_HEIGHT_PT * scale).toInt()

        // 1. Renderizar cada página A4 a JPEG de alta calidad (95 %)
        val pageJpegs = pages.map { page ->
            val image = BufferedImage(imgWidth, imgHeight, BufferedImage.TYPE_INT_RGB)
            val g2d = image.createGraphics()
            try {
                g2d.scale(scale.toDouble(), scale.toDouble())
                EditorialPageRenderer.renderPage(g2d, page, showPageNumbers = includeNumbers)
            } finally {
                g2d.dispose()
            }
            encodeHighQualityJpeg(image)
        }

        // 2. Ensamblar archivo PDF 1.4 estándar
        writePdfFile(outputFile, pageJpegs, imgWidth, imgHeight)
        return outputFile
    }

    private fun encodeHighQualityJpeg(image: BufferedImage): ByteArray {
        val baos = ByteArrayOutputStream()
        val writer = ImageIO.getImageWritersByFormatName("jpeg").next()
        try {
            val param = writer.defaultWriteParam.apply {
                if (canWriteCompressed()) {
                    compressionMode = ImageWriteParam.MODE_EXPLICIT
                    compressionQuality = 0.95f
                }
            }
            ImageIO.createImageOutputStream(baos).use { ios ->
                writer.output = ios
                writer.write(null, IIOImage(image, null, null), param)
            }
        } finally {
            writer.dispose()
        }
        return baos.toByteArray()
    }

    private fun writePdfFile(
        outputFile: File,
        pageJpegs: List<ByteArray>,
        imgWidth: Int,
        imgHeight: Int
    ) {
        val pageCount = pageJpegs.size
        // Estructura de objetos PDF:
        // 1: Catalog
        // 2: Pages
        // Por cada página i (0..pageCount-1):
        //   pageObjId    = 3 + i * 3
        //   contentObjId = 4 + i * 3
        //   imageObjId   = 5 + i * 3
        val totalObjects = 2 + pageCount * 3
        val offsets = LongArray(totalObjects + 1)

        FileOutputStream(outputFile).use { out ->
            var pos = 0L

            fun writeAscii(text: String) {
                val bytes = text.toByteArray(StandardCharsets.US_ASCII)
                out.write(bytes)
                pos += bytes.size
            }

            fun writeBytes(bytes: ByteArray) {
                out.write(bytes)
                pos += bytes.size
            }

            // Cabecera PDF 1.4
            writeAscii("%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n")

            // Objeto 1: Catalog
            offsets[1] = pos
            writeAscii("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")

            // Objeto 2: Pages
            offsets[2] = pos
            val kidsRefs = (0 until pageCount).joinToString(" ") { "${3 + it * 3} 0 R" }
            writeAscii("2 0 obj\n<< /Type /Pages /Kids [ $kidsRefs ] /Count $pageCount >>\nendobj\n")

            val wPt = EditorialPageRenderer.A4_WIDTH_PT.toInt()
            val hPt = EditorialPageRenderer.A4_HEIGHT_PT.toInt()

            // Objetos por página
            for (i in 0 until pageCount) {
                val pageId = 3 + i * 3
                val contentId = 4 + i * 3
                val imageId = 5 + i * 3
                val jpegBytes = pageJpegs[i]

                // Page object
                offsets[pageId] = pos
                writeAscii(
                    "$pageId 0 obj\n" +
                        "<< /Type /Page /Parent 2 0 R " +
                        "/MediaBox [ 0 0 $wPt $hPt ] " +
                        "/Resources << /XObject << /Im0 $imageId 0 R >> >> " +
                        "/Contents $contentId 0 R >>\n" +
                        "endobj\n"
                )

                // Content stream (dibuja la imagen A4 ocupando exactamente 595 x 842 pt)
                val streamCmd = "q\n$wPt 0 0 $hPt 0 0 cm\n/Im0 Do\nQ\n"
                val streamBytes = streamCmd.toByteArray(StandardCharsets.US_ASCII)
                offsets[contentId] = pos
                writeAscii("$contentId 0 obj\n<< /Length ${streamBytes.size} >>\nstream\n")
                writeBytes(streamBytes)
                writeAscii("endstream\nendobj\n")

                // Image XObject (JPEG)
                offsets[imageId] = pos
                writeAscii(
                    "$imageId 0 obj\n" +
                        "<< /Type /XObject /Subtype /Image " +
                        "/Width $imgWidth /Height $imgHeight " +
                        "/ColorSpace /DeviceRGB /BitsPerComponent 8 " +
                        "/Filter /DCTDecode /Length ${jpegBytes.size} >>\n" +
                        "stream\n"
                )
                writeBytes(jpegBytes)
                writeAscii("\nendstream\nendobj\n")
            }

            // Tabla xref
            val xrefOffset = pos
            writeAscii("xref\n0 ${totalObjects + 1}\n")
            writeAscii("0000000000 65535 f \n")
            for (objId in 1..totalObjects) {
                writeAscii(String.format("%010d 00000 n \n", offsets[objId]))
            }

            // Trailer
            writeAscii(
                "trailer\n<< /Size ${totalObjects + 1} /Root 1 0 R >>\n" +
                    "startxref\n$xrefOffset\n%%EOF\n"
            )
        }
    }
}
