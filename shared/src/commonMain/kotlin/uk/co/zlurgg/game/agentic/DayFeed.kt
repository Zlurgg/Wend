package uk.co.zlurgg.game.agentic

import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.RecordSink
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.MenuFetch

/*
 * S190 — **the seam** (`docs/plans/agentic-seam.md`, decision 2): main's method reads without agentic code, and an agentic arm
 * plugs in at one point. `GameSession` holds one nullable [DayFeed]; null is main. Everything an arm varies — where the
 * day's stops come from, what is fetched for them, what is frozen between paired arms — lives behind it, and pass 2 (the
 * writer, every gate, the record) is main's, unchanged: the feed hands back an [AgenticRecord] and `GameSession` feeds its
 * [AgenticRecord.fedStops] in place of the menu and the pins.
 *
 * Two feeds: [ListDayFeed] (a [PlaceSource]'s list, pass 1 with no tools; MapKit today, decision 3's travel-style arm) and
 * [OpenDayFeed] (open data, the list read by position). [dayFeedFor] is the only place one is built (S111: the wiring is
 * part of the experiment).
 */

/** One arm's day: where its stops come from. A feed throws [PlannerFailure] for a lost game, and a HARNESS FAULT stops the batch. */
interface DayFeed {
    /**
     * The day for one game: [coord] is the game's jittered pin, [ctx] the game's fetched (or frozen) context. [progress] sets the
     * loading line the player sees.
     */
    suspend fun plan(anchor: Anchor, coord: JitteredCoord, ctx: ItineraryContext, progress: (String) -> Unit): AgenticRecord

    /** A coverage pin's menu ([Anchor.open]: no Wikivoyage article), or null when this feed cannot serve one. */
    suspend fun coverageMenu(anchor: Anchor, maxLines: Int, progress: (String) -> Unit): MenuFetch? = null

    /** True when the feed moves its own sights at a centred row (pin variety), so main's centred near-pins do not apply. */
    val ownsCentredPins: Boolean get() = false

    /**
     * A batch begins. [frozen] = a replay over a fixed list, whose shared data the feed freezes in [store]'s blobs so the next
     * arm on the same list is fed the same (matched on one axis is not matched, S112); false = live. Either way this run's own
     * cache is cleared, so a replay earlier in the process cannot leak into a fresh draw.
     */
    fun beginRun(frozen: Boolean, store: RecordSink?) {}
}

/**
 * S190 — **the one factory**: the feed [rails] name, or null for main. The MapKit arm needs a [PlaceSource] and a [DayPlanner];
 * the open arm needs [openData] and a [StopResearcher] for its food research. A missing one is a HARNESS FAULT at the first
 * game (the batch stops, named), never a silent fall back to main's feed.
 */
fun dayFeedFor(
    rails: ArmRails,
    planner: DayPlanner?,
    researcher: StopResearcher?,
    places: PlaceSource?,
    openData: OpenDataFetch?,
): DayFeed? = when {
    !rails.agenticDay -> null
    rails.agenticOpen -> OpenDayFeed(openData, researcher, rails.openPicker, rails.pinCentre, rails.deterministicSeed)
    rails.agenticList -> ListDayFeed(places, planner, rails.deterministicSeed)
    else -> error("ArmRails.agenticDay with neither agenticList nor agenticOpen names no feed (S190: the web planner was dropped)")
}
