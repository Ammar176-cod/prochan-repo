// Prochan.kt - Tachiyomi-style ParsedHttpSource extension (Kotlin)
// Minimal, editable extension skeleton for Prochan (prochan.net) - language: ar
// Put this file inside a Tachiyomi extension module (e.g. `src/main/java/eu/prochan/Prochan.kt`)
package eu.prochan

import okhttp3.Request
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.source.model.*
import eu.kanade.tachiyomi.source.online.ParsedHttpSource
import eu.kanade.tachiyomi.util.asJsoup

class Prochan : ParsedHttpSource() {
    override val name = "Prochan"
    override val baseUrl = "https://prochan.net"
    override val lang = "ar"
    override val supportsLatest = true

    // Popular / Latest
    override fun popularMangaRequest(page: Int): Request {
        val url = "$baseUrl/series?page=$page"
        return GET(url, headers)
    }
    override fun popularMangaSelector() = "div.series-list a"
    override fun popularMangaFromElement(element: Element): SManga {
        val manga = SManga.create()
        val a = element.selectFirst("a") ?: element
        manga.setUrlWithoutDomain(a.attr("href"))
        manga.title = a.selectFirst("h3, .title")?.text() ?: a.text()
        manga.thumbnail_url = element.selectFirst("img")?.attr("src")
        return manga
    }
    override fun popularMangaNextPageSelector() = "a.next"

    override fun latestUpdatesRequest(page: Int): Request = popularMangaRequest(page)
    override fun latestUpdatesSelector() = popularMangaSelector()
    override fun latestUpdatesFromElement(element: Element): SManga = popularMangaFromElement(element)
    override fun latestUpdatesNextPageSelector(): String? = popularMangaNextPageSelector()

    // Search
    override fun searchMangaRequest(page: Int, query: String, filters: FilterList): Request {
        val q = java.net.URLEncoder.encode(query, "utf-8")
        val url = "$baseUrl/search?query=$q&page=$page"
        return GET(url, headers)
    }
    override fun searchMangaSelector() = popularMangaSelector()
    override fun searchMangaFromElement(element: Element) = popularMangaFromElement(element)
    override fun searchMangaNextPageSelector() = popularMangaNextPageSelector()

    // Manga details
    override fun mangaDetailsRequest(manga: SManga): Request = GET(baseUrl + manga.url, headers)
    override fun mangaDetailsParse(document: Document): SManga {
        val manga = SManga.create()
        manga.title = document.selectFirst("h1")?.text() ?: document.title()
        manga.description = document.selectFirst(".synopsis, .description, #synopsis")?.text()
        manga.thumbnail_url = document.selectFirst(".cover img, img[itemprop=thumbnailUrl]")?.attr("src")
        manga.author = document.selectFirst(".author")?.text()
        manga.status = when (document.selectFirst(".status")?.text()?.lowercase()) {
            null -> SManga.ONGOING
            else -> if (document.selectFirst(".status")?.text()?.contains("ongoing", true) == true) SManga.ONGOING else SManga.COMPLETED
        }
        return manga
    }

    // Chapters
    override fun chapterListSelector() = "a:matches(^Chapter)"
    override fun chapterFromElement(element: Element): SChapter {
        val chapter = SChapter.create()
        val a = element
        val href = a.attr("href")
        chapter.url = href
        val text = a.text()
        chapter.name = text
        chapter.chapter_number = try {
            Regex("([0-9]+(\\.[0-9]+)?)").find(text)?.value?.toFloat() ?: 0f
        } catch (e: Exception) { 0f }
        chapter.date_upload = 0L
        return chapter
    }

    // Pages
    override fun pageListRequest(chapter: SChapter): Request = GET(baseUrl + chapter.url, headers)
    override fun pageListParse(document: Document): List<Page> {
        val imgs = document.select(".reader img, .chapter-content img, .page img, article img, img")
        if (imgs.isEmpty()) {
            // Try to extract JS-embedded image list
            val scriptText = document.select("script").joinToString("\n") { it.data() }
            val regex = Regex("\\[\\s*?\\{\\s*?\\\"url\\\":\\s*\\\"(https?://[^\\\"]+)\\\"", RegexOption.DOT_MATCHES_ALL)
            val match = regex.find(scriptText)
            if (match != null) {
                val url = match.groupValues[1]
                return listOf(Page(0, url))
            }
            return emptyList()
        }
        val pages = imgs.mapIndexed { i, img ->
            val url = img.attr("data-src").ifEmpty { img.attr("src") }
            Page(i, url)
        }
        return pages
    }

    override fun imageUrlRequest(page: Page): Request = GET(page.imageUrl!!, headers)
    override fun imageUrlParse(document: Document): String = throw UnsupportedOperationException("Not used")

    private val headers = headersBuilder().add("User-Agent", "Mozilla/5.0 (Android)").build()
}
