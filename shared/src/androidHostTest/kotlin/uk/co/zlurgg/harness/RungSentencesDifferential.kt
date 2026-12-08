package uk.co.zlurgg.harness

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * S111 — the scanner that replaced `RUNG_SENTENCE_RE`, checked against the pattern it replaced.
 *
 * The pattern was correct; it simply could not RUN on Kotlin/Native, where a quantified group
 * backtracks recursively and a 900-char rung slice overflows the thread stack. So the regex stays
 * alive here as the ORACLE — on the JVM, where it works — and the scanner must agree with it span
 * for span. That is the only way to be sure a crash fix did not quietly change what gets fed, which
 * would move every clue-side number without failing anything.
 *
 * `androidHostTest` because the oracle itself would crash the Native test binary.
 */
class RungSentencesDifferential {

    /**
     * The exact pattern from `UpperRung.kt` before S111 replaced it, plus S157's decimal point
     * (`\d\.(?=\d)`, ahead of `[^.!?]` so it is tried first at a digit, exactly as the abbreviations are),
     * and its degree sign: no single-letter abbreviation straight after `°` (`(?<!°)`), and S183's list number: one or two
     * digits standing alone (start, space or colon before), a dot, then whitespace and a letter or quote.
     */
    private val oracle = Regex(
        """(?:(?<!°)\b[A-Za-z]\.|\b(?:St|Mt|Ft|Dr|Ave|Rd|Blvd|Jr|Sr|No|approx|etc|vs)\.|\d\.(?=\d)|(?<![^\s:])\d{1,2}\.(?=\s+[\p{L}'"\u2018\u201C])|[^.!?])*[.!?]+|\S+$"""
    )

    private fun expect(text: String) = oracle.findAll(text).map { it.value to it.range }.toList()
    private fun actual(text: String) = rungSentences(text).map { it.value to it.range }

    private fun check(text: String) = assertEquals(expect(text), actual(text), "on: ${text.take(120)}")

    @Test
    fun `agrees on the S107 cases the pattern was written for`() {
        listOf(
            "In addition to independent restaurants, the U.S. has many chains. It also has diners.",
            "Meet at St. Paul's. Then walk to Mt. Rainier Rd. and stop.",
            "Dr. Smith and Jr. Jones went. They approx. arrived.",
            "One. Two! Three? Four.",
            "No terminator at all",
            "Trailing words with no stop",
            "",
            "   ",
            ".",
            "...",
            "A.",
            "a.b.c.",
            "Ends in an abbreviation, e.g. vs.",
            "Multiple!!! Terminators??? Here...",
            "Hyphen-word and a number 1. Then more.",
            // S157 — decimals.
            "It is about 1.5 km long. Then more.",
            "Built in 1890 at a cost of $21,435.50 in gold. It stands.",
            "It opened in 1989. The parish grew.",
            "Version 1.2.3 shipped",
            "Ends on a decimal 3.5",
            "Ends on 3.",
            "A.5 and U.S.5 odd shapes. Done.",
            "Summers reach 35 °C. Winters fall to 5°C. Pack layers.",
            "It is 10 °F. and colder",
            "Hot at 30 °St. Ives. Then.",
            "Up 30°Mt. Fuji and down. Done.",
            "about 3.50 and up",
            // S183 — list numbers.
            "Activities including: 1. Crown Fountain from May to October. 2. Taking selfies. 3. Lurie Garden.",
            "1. First item. 2. Second item.",
            "Room 12. The hall. Room 123. The annex.",
            "Floors 1.5 and 2. Then up.",
            "Steps: 1.Walk 2. 'Look' 3. 7",
            "In 1989. The parish. Ended 9.",
        ).forEach(::check)
    }

    @Test
    fun `agrees on generated prose at the lengths that actually crashed Native`() {
        val rng = Random(20260903)
        val words = listOf(
            "the", "harbour", "St.", "Mt.", "U.S.", "market", "cathedral", "walk", "etc.", "Dr.",
            "town", "river", "old", "square", "vs.", "approx.", "Rd.", "No.", "coast", "hill",
            "1.5", "$21,435.", "1989.", "3.", "2.177", "km", "°C.", "35°C.", "°F", "°St.", "°Mt.", "°A.",
        )
        repeat(400) {
            val n = rng.nextInt(20, 400)   // up to ~2,000 chars — past RUNG_CONTEXT_CAP
            val sb = StringBuilder()
            repeat(n) {
                sb.append(words[rng.nextInt(words.size)])
                sb.append(if (rng.nextInt(12) == 0) ". " else " ")
            }
            if (rng.nextBoolean()) sb.append("!")
            check(sb.toString())
        }
    }

    @Test
    fun `agrees on a slice the size the rung feed actually uses`() {
        // RUNG_CONTEXT_CAP is 900; the crash came from real article prose at about this length.
        val sentence = "The old harbour was rebuilt in the U.S. style after the war and now holds a market. "
        check(sentence.repeat(30))
    }
}
