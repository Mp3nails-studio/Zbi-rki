package pl.zbiorki.app.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import pl.zbiorki.app.data.Zbiorka
import java.text.SimpleDateFormat
import java.util.Date

// WebView musi żyć do końca przygotowania wydruku, więc trzymamy do niego referencję.
private var printView: WebView? = null

/** Otwiera systemowe okno drukowania (można też zapisać jako PDF). */
fun printZbiorka(context: Context, z: Zbiorka) {
    val app = context.applicationContext
    val webView = WebView(app)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            val pm = app.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val job = "Zbiorka - " + z.nazwa
            pm.print(
                job,
                view.createPrintDocumentAdapter(job),
                PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build()
            )
        }
    }
    printView = webView
    webView.loadDataWithBaseURL(null, buildHtml(z), "text/html", "UTF-8", null)
}

private fun String.esc() = this
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")

private fun buildHtml(z: Zbiorka): String {
    val data = SimpleDateFormat("d MMMM yyyy", PL).format(Date())
    val rows = z.wpisy.joinToString("") { w ->
        "<tr><td class=\"n\">${w.numer}</td><td>${w.osoba.esc()}</td><td class=\"r\">${formatKwota(w.kwota).esc()}</td></tr>"
    }
    return """
        <html><head><meta charset="utf-8">
        <style>
          body { font-family: sans-serif; color: #111; margin: 8px; }
          h1 { font-size: 24px; margin: 0 0 4px 0; }
          .meta { color: #555; font-size: 13px; margin-bottom: 16px; }
          table { width: 100%; border-collapse: collapse; font-size: 15px; }
          th, td { border-bottom: 1px solid #bbb; padding: 7px 8px; text-align: left; }
          th { background: #eee; }
          tr { page-break-inside: avoid; }
          .n { width: 48px; text-align: center; }
          .r { text-align: right; white-space: nowrap; }
          .sum td { font-weight: bold; border-top: 2px solid #111; border-bottom: none; }
          .status { margin-top: 14px; font-size: 16px; font-weight: bold; }
        </style></head><body>
        <h1>${z.nazwa.esc()}</h1>
        <div class="meta">Cel: ${formatKwota(z.cel).esc()} &middot; Wydrukowano: $data</div>
        <table>
          <tr><th class="n">Nr</th><th>Imię i nazwisko</th><th class="r">Wpłacono</th></tr>
          $rows
          <tr class="sum"><td></td><td>Suma</td><td class="r">${formatKwota(z.suma).esc()}</td></tr>
        </table>
        <div class="status">${statusText(z).esc()} (cel: ${formatKwota(z.cel).esc()})</div>
        </body></html>
    """.trimIndent()
}
