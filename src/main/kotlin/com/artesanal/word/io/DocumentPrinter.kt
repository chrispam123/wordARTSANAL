package com.artesanal.word.io

import com.artesanal.word.core.layout.PageLayoutEngine
import com.artesanal.word.core.model.Document
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.print.PageFormat
import java.awt.print.Paper
import java.awt.print.Printable
import java.awt.print.PrinterJob
import javax.print.PrintService
import javax.print.PrintServiceLookup
import kotlin.concurrent.thread

/**
 * Servicio nativo de impresión en Windows usando PrintServiceLookup + PrinterJob directo.
 * Permite imprimir desde nuestra propia "Orden de Imprenta" sin abrir diálogos heredados de Windows.
 */
object DocumentPrinter {

    fun listPrinters(): List<PrintService> {
        return try {
            PrintServiceLookup.lookupPrintServices(null, null)?.toList() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun defaultPrinter(): PrintService? {
        return try {
            PrintServiceLookup.lookupDefaultPrintService()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Envía directamente las páginas seleccionadas a la impresora elegida en un hilo dedicado.
     */
    fun printDirect(
        document: Document,
        printService: PrintService?,
        copies: Int = 1,
        fromPage: Int = 1,
        toPage: Int? = null,
        showPageNumbers: Boolean? = null,
        onFinished: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        val allPages = PageLayoutEngine.layout(document)
        val includeNumbers = showPageNumbers ?: (allPages.size > 1)
        val safeFrom = fromPage.coerceIn(1, allPages.size)
        val safeTo = (toPage ?: allPages.size).coerceIn(safeFrom, allPages.size)
        val targetPages = allPages.subList(safeFrom - 1, safeTo)
        val safeCopies = copies.coerceIn(1, 99)

        thread(name = "wordARTESANAL-PrintJob", isDaemon = true) {
            try {
                val job = PrinterJob.getPrinterJob()
                job.jobName = "wordARTESANAL — ${document.title}"
                if (printService != null) {
                    job.printService = printService
                }
                job.copies = safeCopies

                val pageFormat = job.defaultPage().apply {
                    val a4Paper = Paper().apply {
                        setSize(
                            EditorialPageRenderer.A4_WIDTH_PT.toDouble(),
                            EditorialPageRenderer.A4_HEIGHT_PT.toDouble()
                        )
                        setImageableArea(
                            0.0,
                            0.0,
                            EditorialPageRenderer.A4_WIDTH_PT.toDouble(),
                            EditorialPageRenderer.A4_HEIGHT_PT.toDouble()
                        )
                    }
                    paper = a4Paper
                    orientation = PageFormat.PORTRAIT
                }

                job.setPrintable(
                    Printable { graphics: Graphics, pf: PageFormat, pageIndex: Int ->
                        if (pageIndex < 0 || pageIndex >= targetPages.size) {
                            return@Printable Printable.NO_SUCH_PAGE
                        }
                        val g2d = graphics as Graphics2D
                        val scaleX = pf.width / EditorialPageRenderer.A4_WIDTH_PT
                        val scaleY = pf.height / EditorialPageRenderer.A4_HEIGHT_PT
                        val scale = minOf(scaleX, scaleY)
                        g2d.scale(scale, scale)
                        EditorialPageRenderer.renderPage(g2d, targetPages[pageIndex], showPageNumbers = includeNumbers)
                        Printable.PAGE_EXISTS
                    },
                    pageFormat
                )

                job.print()
                onFinished(true, null)
            } catch (e: Exception) {
                System.err.println("[DocumentPrinter] Error al imprimir: ${e.message}")
                onFinished(false, e.message)
            }
        }
    }
}
