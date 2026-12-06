package uk.co.zlurgg

import android.app.Application
import android.os.Build
import android.util.Log
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.GameSession
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.SessionRecorder
import uk.co.zlurgg.harness.CuratedAnchorPicker
import uk.co.zlurgg.harness.ItemImageFetcher
import uk.co.zlurgg.bonsai.BonsaiStaging
import uk.co.zlurgg.narrator.BonsaiNarrator
import uk.co.zlurgg.narrator.NanoNarrator
import uk.co.zlurgg.narrator.NanoProbe
import uk.co.zlurgg.narrator.SwitchableNarrator
import uk.co.zlurgg.harness.LiveOverpassFetcher
import uk.co.zlurgg.harness.MultiCountryAnchors
import uk.co.zlurgg.harness.OverpassClient
import uk.co.zlurgg.harness.RandomWikivoyageAnchorPicker
import uk.co.zlurgg.harness.ReverseGeocoder
import uk.co.zlurgg.harness.WikivoyageCache
import uk.co.zlurgg.harness.WikivoyageClient
import uk.co.zlurgg.harness.UpperRungFetcher
import uk.co.zlurgg.harness.WikidataClient
import uk.co.zlurgg.harness.WikivoyagePrimaryFetcher
import java.io.File

/**
 * S128 — **which arm this app plays, resolved by the SAME function iOS uses.**
 *
 * It was `ArmRails.BASELINE` until this session, and not by decision: [GameSession]'s `armRails`
 * parameter defaults to it, this call never passed one, and the resolver that knows better
 * ([armRailsNamed]) was only ever reached from Swift. So S121 moved what an unnamed launch plays
 * and **only one of the two front-ends followed** — CLAUDE.md's *the arm you measure may not be
 * the arm the app plays*, fired on the platform nobody was looking at.
 *
 * What Android was missing, all six at once: the mask over the answer's terms, the great-circle
 * path on the reveal, a pressable "Ask Pip", the rotating opener angle, `V11_NO_SHORT_NOTE`, and
 * sampling. Two of those had been merged into the default on played games at S125 and one at
 * S124; none of them reached this surface.
 *
 * **Resolved through [armRailsNamed] rather than by naming [uk.co.zlurgg.game.ArmRails.DEFAULT]
 * here**, so the next time the default moves there is one place it can move from. Naming the
 * constant would work today and would re-create exactly the drift this line is fixing.
 *
 * `null` is the unnamed launch. S136b gave Android its `-arm` equivalent — [WendActivity.EXTRA_ARM],
 * read once — and the unnamed launch still resolves here, so the default has one place to move from.
 */
internal val playedArm: ArmRails = playedArmFor(null)

/** An unknown name is FATAL, never the default: a mislabelled batch is the error that corrupts a read. */
internal fun playedArmFor(name: String?): ArmRails = requireNotNull(armRailsFor(ModelRoute.BONSAI, name)) {
    // S162 — Android's narrator is Bonsai, so an unnamed launch plays Bonsai's default, never Apple's.
    if (name == null) "armRailsFor(BONSAI, null) must resolve to the default arm — see GameEngine.kt"
    else "unknown arm '$name' — see armRailsNamed in GameEngine.kt"
}

// Session 13a — Application subclass that owns the heavyweight, process-scoped resources so a
// model load survives activity recreation rather than leaking or reloading on every nav.
// S80 — that is now exactly one model: the Bonsai narrator.

// Session 14b — the model is adb-pushed to /data/local/tmp/llm/ then copied into app-owned
// no-backup storage on first run (the production "download on first launch" shape). Nothing
// loads from the shell-owned sideload path at runtime. S80: staging is BonsaiStaging's now.
const val MODEL_NAME = "Bonsai 4B Q1_0"

sealed interface EngineLoadState {
    data object Loading : EngineLoadState
    data class Ready(val backend: String) : EngineLoadState
    data class Failed(val message: String) : EngineLoadState
}

class WendApplication : Application(), SingletonImageLoader.Factory {

    // DEV/HARNESS-ONLY — Overpass is NOT on the game path (moved to random-Wikivoyage in S14a; see the
    // game-wiring comment below). Kept only for the harness live-Overpass batch button. See OverpassClient.
    val overpass = OverpassClient()

    // S57/S62 — Coil's default OkHttp User-Agent gets throttled by upload.wikimedia.org (a 403 for a
    // generic UA — S57; a 429 rate-limit even with a bare app UA — S62). Two fixes: (1) a descriptive UA
    // *with a contact*, which Wikimedia's policy asks for and throttles far less; (2) a small retry on
    // 429 (respecting Retry-After) so a transient rate-limit doesn't leave a blank postcard — the image
    // reliably loaded on a later attempt, so one or two backed-off retries clears it.
    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val ua = uk.co.zlurgg.harness.WEND_USER_AGENT_OKHTTP
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder().header("User-Agent", ua).build()
                var resp = chain.proceed(req)
                var tries = 0
                while (resp.code == 429 && tries < 2) {
                    val waitS = (resp.header("Retry-After")?.toLongOrNull() ?: 1L).coerceIn(1L, 5L)
                    resp.close()
                    try {
                        Thread.sleep(waitS * 1000)
                    } catch (e: InterruptedException) {
                        Thread.currentThread().interrupt()
                        break
                    }
                    tries++
                    resp = chain.proceed(req)
                }
                resp
            }
            .build()
        return ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { client })) }
            .build()
    }

    // S80 — runtime model path in app-owned storage. Deterministic and safe to read before the
    // first-run copy completes; the copy itself is BonsaiStaging.ensureStaged, in narrator.load().
    val modelPath: String get() = BonsaiStaging.stagedPath(this)

    // Session 13a — wire in a backoff between Overpass attempts so the public
    // overpass-api.de instance has a chance to recover during 504 storms. The
    // harness uses 30s but that's punishing during interactive use; 5s / 10s
    // keeps total worst-case retry time around ~15s on top of the ~3 HTTP
    // attempts. See game's failure-mode 2 in session-13a-guess-game-ui.md.
    val liveFetcher: LiveOverpassFetcher by lazy {
        LiveOverpassFetcher(overpass, delayBetween = { attempt ->
            val ms = if (attempt == 2) 5_000L else 10_000L
            Log.i("WendApplication", "Overpass backoff before attempt $attempt: ${ms}ms")
            delay(ms)
        })
    }

    // Session 13b — per-session game recorder. Writes one JSON per finished game
    // to externalFilesDir/game-sessions/, pullable via `adb pull` for offline
    // analysis. App-scoped storage; no permission required.
    val sessionRecorder: SessionRecorder by lazy {
        val dir = File(getExternalFilesDir(null), "game-sessions")
        SessionRecorder(dir)
    }

    // Session 16 — Wikivoyage is now the PRIMARY data source for the game (was a decorator
    // over Overpass in S14a). A "day" is a place: resolve the anchor's article, weight-slice
    // its listing sections, distil to named clue lines. No Overpass on the game path. The
    // harness keeps `overpass`/`liveFetcher` above for its live-Overpass batch button.
    val wikivoyage = WikivoyageClient()
    private val wikivoyageCache: WikivoyageCache by lazy {
        // S28: the cache now holds raw WIKITEXT (was prose extracts in S16). A fresh subdir
        // namespaces the content-type change so a still-"fresh" S16 prose cache isn't served as
        // wikitext (parseListings would find no templates → a silent "no usable listings" failure).
        WikivoyageCache(File(filesDir, "wikivoyage-wikitext-cache"))
    }
    val wikivoyageFetcher: WikivoyagePrimaryFetcher by lazy {
        WikivoyagePrimaryFetcher(wikivoyage, wikivoyageCache)
    }

    // Session 46 — the random-location pool (Guide/Star place-type categories) changes over weeks,
    // so it gets its own cache at a 30-day TTL, separate from the 7-day article cache.
    private val wikivoyagePoolCache: WikivoyageCache by lazy {
        WikivoyageCache(File(filesDir, "wikivoyage-pool-cache"), ttlMs = 30L * 24 * 60 * 60 * 1000)
    }

    // Session 46 (roadmap C, step 1) — the game draws a truly random worldwide place. Falls back to
    // the curated multi-country corpus if a pool build fails or re-rolls exhaust. The bench is
    // unaffected (it never uses an AnchorPicker).
    val randomAnchorPicker: RandomWikivoyageAnchorPicker by lazy {
        RandomWikivoyageAnchorPicker(
            client = wikivoyage,
            poolCache = wikivoyagePoolCache,
            articleCache = wikivoyageCache,
            fallback = CuratedAnchorPicker(MultiCountryAnchors.corpus),
        )
    }

    // S100 — the COUNTRY and REGION rungs' material: the unit's own Wikivoyage article, sliced the
    // way S76's Test 1 sliced it. Shares the 7-day article cache with the town path on purpose —
    // upper-rung articles are the same across games, so the hit rate rises with use.
    private val upperRungFetcher: UpperRungFetcher by lazy {
        // S102 — the wikidata client is the rung's own typed leak terms (its capital, an unshared
        // currency and that currency's symbol). Without it the rail is chain-only and blind to
        // everything that resolves the unit without being one of its parents.
        UpperRungFetcher(wikivoyage, wikivoyageCache, WikidataClient())
    }

    // S109 — the TOWN channel: the P18 picture of the fed item a clue named. Its own client rather
    // than the upper-rung fetcher's, because nothing here resolves a title or slices an article —
    // the QID is already in hand, on NearPin since S89 and on Listing.wikidata since S81.
    private val itemImageFetcher: ItemImageFetcher by lazy { ItemImageFetcher(WikidataClient()) }

    // S62 — reverse-geocodes a guess pin to a place label for the "📍 France?" guess bubble.
    private val reverseGeocoder: ReverseGeocoder by lazy { ReverseGeocoder() }

    // S80 — the app's ONE model. Bonsai-4B-Q1_0 on llama.cpp, GPU-first / CPU-fallback. LiteRT/E2B
    // is gone from the build entirely: the narrator replaced it on the game path and the data layer's
    // two distiller calls were deleted, so nothing else wanted it.
    val bonsaiNarrator = BonsaiNarrator()

    /**
     * S110 — the platform-model arm. Constructed LAZILY: `Generation.getClient()` reaches into ML Kit
     * at construction, and a device with no AICore must still start the app and run the Bonsai arm.
     */
    val nanoNarrator: NanoNarrator by lazy { NanoNarrator() }

    /**
     * S110 — what the game holds. Bonsai is armed at startup because it is the BASELINE; the Nano arm
     * is opt-in from Dev tools, so a session cannot silently be measuring the wrong generator.
     */
    val narrator = SwitchableNarrator(bonsaiNarrator)

    /**
     * S136b — the launch-time arm name, from [uk.co.zlurgg.game.WendActivity.EXTRA_ARM]. Read ONCE:
     * it only counts before [gameSession] exists, so a later launch cannot re-arm a live process.
     */
    private var launchArmName: String? = null

    fun selectLaunchArm(name: String?) {
        if (name == launchArmName) return
        if (gameSessionCreated) {
            Log.w("WendApplication", "arm '$name' ignored — the session already plays '${launchArmName ?: "default"}'")
            return
        }
        launchArmName = name
    }

    private var gameSessionCreated = false

    val gameSession: GameSession by lazy {
        gameSessionCreated = true
        val arm = playedArmFor(launchArmName)
        Log.i("WendApplication", "playing arm '${launchArmName ?: "default"}': ${arm.label}")
        GameSession(
            narrator, wikivoyageFetcher, appScope,
            recorder = sessionRecorder,
            armRails = arm,
            // S110 — the arm selector. Bonsai is armed at startup; both are explicit acts here so a
            // record can never be produced by a generator nobody chose.
            armBonsai = {
                narrator.arm(bonsaiNarrator)
                // Bonsai MAY name itself: `backend` is set by a load that actually happened, and is
                // "none" until it does. The asymmetry with the Nano label is the point — one of these
                // has been verified by the time it is printed and the other has not.
                if (bonsaiNarrator.isLoaded) "ARMED: ${bonsaiNarrator.modelName} (${bonsaiNarrator.backend})"
                else "ARMED: ${bonsaiNarrator.modelName} — NOT LOADED YET"
            },
            armNano = {
                narrator.arm(nanoNarrator)
                // S110 — this label must NOT print a model name. Arming swaps a field and checks
                // NOTHING; the previous wording printed the constant `nanoNarrator.modelName` and
                // was read on-device as confirmation that the model existed, on a handset whose
                // probe had already returned FEATURE_NOT_FOUND. A label that reads as a measurement
                // is the S105 defect class — it pushed toward the expected answer. The only thing
                // this button knows is which object the game will call.
                val verified = nanoNarrator.modelVersion
                if (verified != null) "ARMED: platform arm — verified $verified"
                else "ARMED: platform arm — UNVERIFIED, nothing checked yet. Run the probe."
            },
            nanoProbe = {
                val r = NanoProbe.run(
                    nano = nanoNarrator,
                    outDir = java.io.File(filesDir, "nano-probe"),
                    nowIso = uk.co.zlurgg.game.isoNow(),
                    json = uk.co.zlurgg.harness.BatchJson,
                )
                NanoProbe.summarise(r)
            },
            // Session 46 (itinerary spike) — the opener's country/language steering + postcard image
            // + data-fired channels, from the same resolved article.
            itineraryContext = wikivoyageFetcher::fetchItineraryContext,
            // S100 — the upper rungs' fed prose, resolved and sliced per rung.
            upperRungMaterial = upperRungFetcher::fetch,
            // S108 — the unit image for a rung whose article did NOT clear the floor. Where it did,
            // the image rides in on the material off the same entity read, and this is never called.
            unitImageFor = upperRungFetcher::unitImage,
            // S109 — the town rung's item image, keyed on what the clue named.
            itemImageFor = itemImageFetcher::image,
            // Session 46 — random worldwide place selection (roadmap C, step 1).
            anchorPicker = randomAnchorPicker,
            // S62/S63 — the guess-bubble place label ("📍 France?") AND the guess's country code for the
            // country-match win check.
            // S95 — three args now: lat, lng, Nominatim zoom (which unit to resolve).
            reverseGeocode = reverseGeocoder::lookup,
        )
    }

    private val _engineLoadState = MutableStateFlow<EngineLoadState>(EngineLoadState.Loading)
    val engineLoadState: StateFlow<EngineLoadState> = _engineLoadState.asStateFlow()

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // S104 — DISARM JAVACPP'S PHYSICAL-MEMORY GUARD, which is measuring memory it does not own.
        //
        // maplibre-compose 0.15.0 reaches the renderer through JavaCPP, and JavaCPP caps the whole
        // PROCESS's physical memory at `maxBytes + 3 * Runtime.maxMemory()` — with this emulator's
        // 192 MB heap growth limit, 192 + 576 = 768 MB. That heuristic assumes a process's native
        // memory is essentially JavaCPP's own allocations. In this app it is not: the Bonsai GGUF is
        // 572 MB resident, allocated by llama.cpp, and JavaCPP never touched a byte of it. So the
        // model alone is ~75% of a cap it is not accounted in, and the first map frame tips the total
        // to 838 MB and JavaCPP throws OutOfMemoryError on its own render thread — killing the app on
        // a device with 3.9 GB available.
        //
        // `maxPhysicalBytes > 0` is what gates the check (Pointer.java:786/821), so 0 disables it.
        // We keep `maxBytes`, which bounds JavaCPP's OWN tracked allocations and is a real limit;
        // only the process-wide guess goes. Android's low-memory killer is the honest backstop.
        //
        // Set before anything can class-load `Pointer`, whose static initialiser reads the property
        // once — the first map composition is far later, but "far later" is not a guarantee to rely
        // on for a one-shot read.
        System.setProperty("org.bytedeco.javacpp.maxPhysicalBytes", "0")
        // S73 — the Bonsai viability spike runs in its own :bonsai process with its own model
        // handle. Skip the app's eager load there so it can't pollute the spike's RAM/tok-s numbers.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && getProcessName().endsWith(":bonsai")) {
            Log.i("WendApplication", "bonsai spike process — skipping the app's model load")
            return
        }
        // S80 — the one model load. Stages the GGUF into app-owned storage on first run, then loads
        // GPU-first with a CPU fallback.
        //
        // WATCH THE BACKEND LINE. The `-PwendOpencl` build excludes the (now removed) LiteRT ICD
        // loader so `libggml-opencl.so` resolves to the vendor Adreno driver — the S74 fix. If the
        // GPU device does not register, the fallback is SILENT and costs ~3x (an opener at ~85 s
        // instead of ~25 s), so read the reported backend rather than inferring it from feel.
        appScope.launch {
            _engineLoadState.value = try {
                bonsaiNarrator.load(this@WendApplication)
                Log.i("WendApplication", "narrator ready on ${bonsaiNarrator.backend}")
                EngineLoadState.Ready(bonsaiNarrator.backend)
            } catch (t: Throwable) {
                Log.e("WendApplication", "Bonsai narrator load failed", t)
                EngineLoadState.Failed(t.message ?: "unknown error")
            }
        }
        // Session 46 — build the random-location pool in the background (in parallel with the model
        // load) so the first game doesn't pay the ~10-request pool fetch. Best-effort; cached after.
        appScope.launch { randomAnchorPicker.warmPool() }
    }

    override fun onTerminate() {
        // Both arms, not the delegate: SwitchableNarrator holds no resources of its own, and closing
        // only the armed one would leak whichever was not selected at the moment of teardown.
        appScope.launch { bonsaiNarrator.close() }
        nanoNarrator.takeIf { it.isReady }?.close()
        overpass.close()
        wikivoyage.close()
        super.onTerminate()
    }
}
