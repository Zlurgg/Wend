# Location-data API options beyond Overpass

> **Captured mid-S13a playtest, 2026-06-16. Revised same day with fresh web research.** The public Overpass instance (`overpass-api.de`) returned HTTP 504s during live playtest within the first dozen game starts on a real device. That's not a code bug — it's the public Overpass instance being itself under sustained community load. Any product configuration (and even sustained research use) needs to either self-host or pay for an alternative with an SLA. This note catalogues the alternatives so the v1 planning-docs decision has named options to choose between.
>
> **Scope.** Free / self-hostable / generous-free-tier; worldwide coverage; license permits AI-derivative content. Mapped against the full Wend product data needs: place menus, locale-distinctive richness, reverse-geocode, country/region structured facts, geographic + cultural similarity primitives.

## What this note answers

Three related questions get conflated under "should we replace Overpass":

1. **Reliability / SLA** — can we keep getting OSM-derived nearby-feature menus without 504s and 30s timeouts?
2. **Data richness** — are there APIs that provide *better material* than raw OSM tags for the menu the model writes from? This is the Path C lever per [`data-enrichment-direction`](data-enrichment-direction.md).
3. **Country-level + similarity data** — for the country-scope variant ([`session-14-country-scope`](../handovers/session-14-country-scope.md)) and the Marco-polo hot/cold mechanic we'd need country facts + climate/language/cultural similarity primitives. What's available?

They're separable. The recommended combination below treats them separately.

## Headline finding

**Wikimedia Enterprise Wikivoyage API** is the strongest single answer to the data-richness gap surfaced in S13a. 50,000 requests/month free tier (recently uplifted from 5,000), CC-BY-SA license, structured "Understand" and "Respect" sections that are exactly the cultural-distinctiveness material we've been missing, uniform worldwide coverage. Wasn't on the radar before this research; would have been the biggest miss in the planning doc. [Pricing page](https://enterprise.wikimedia.com/pricing/) · [Wikivoyage API spec](https://enterprise.wikimedia.com/project-data/wikivoyage-api/) · [Free-tier uplift announcement](https://enterprise.wikimedia.com/blog/enhanced-free-api/).

## Option matrix — Need 1: place feature menu (city-scope)

| Option | Data source | Free tier (2026) | Reliability | Data richness vs OSM | Licensing | Notes |
|---|---|---|---|---|---|---|
| **Public Overpass** (current) | OSM | Free, ~10k/day fair-use | **Poor — 504s under load** | Raw OSM tags | ODbL | What we have. The S13a problem. |
| **Self-hosted Overpass** | OSM | VPS infra (~$10-50/mo) | Excellent | Raw OSM tags | ODbL | UK extract ~64 GB; planet ~100GB+. Docker image. **Recommended for product reliability if staying OSM-based.** |
| **Geoapify Places** | OSM (hosted) | 3,000 credits/day (~90k/mo), 5 req/s | Good (commercial SLA) | Categorised + cleaner JSON | ODbL-derived attribution to OSM + Geoapify | **Recommended primary for need #1.** [Pricing](https://www.geoapify.com/pricing/). |
| **LocationIQ** | OSM/Nominatim (hosted) | 5,000 req/day, 2 req/s | Good | Mostly geocoding | Attribution required | Awkward request-rate caps for game-loop bursts; mainly geocoding. [Pricing](https://locationiq.com/pricing). |
| **MapTiler Places / Cloud** | OSM (hosted) | 100k req/mo | Good | Cleaner JSON | **Non-commercial only on free tier; logo required** — disqualifies from app-store-listed Wend | [Pricing](https://www.maptiler.com/cloud/pricing/). |
| **Stadia Maps** | OSM | Generous free credits | Good | OSM + clean | **Free tier explicitly non-commercial** | Prototype only; app-store launch ineligible. [Limits](https://docs.stadiamaps.com/limits/). |
| **Foursquare Places** | Proprietary FSQ | **500 calls/mo free (June 2026 step-down from 10k)** | Excellent | Much richer — categories, hours, popularity, photo URLs, ratings | Proprietary; commercial OK on standard terms | [Upcoming changes](https://docs.foursquare.com/developer/reference/upcoming-changes). **Massively reduced from prior note.** |
| **Google Places** | Proprietary Google | $17-35/1k by data class | Excellent | Highest — editorial descriptions, photos, hours | Proprietary; per-request licensing | Expensive at scale; editorial summaries premium-tier. |
| **HERE Places** | Proprietary | Free tier; paid for production | Good | High | Proprietary | Mid-cost commercial. |
| **TomTom Search** | Proprietary | Cheaper commercial tier | Good | Mid | Proprietary | Underrated; cheaper than Google/HERE. |
| **OpenTripMap** | OSM + Wikipedia/Wikidata bridge | Free tier exists; specific limits unclear; paid from $19/mo | Mid (community-run) | OSM + Wikipedia bridge | ODbL; explicit pre-fetch/cache/store/use rights — unusually permissive | [Dev portal](https://dev.opentripmap.org/product). License-friendliness is the standout feature. |

## Option matrix — Need 2: locale-distinctive richness (city + country)

| Option | What it provides | Free tier | Worldwide coverage | Licensing | Notes |
|---|---|---|---|---|---|
| **Wikimedia Enterprise Wikivoyage API** | Wikivoyage articles: "Understand," "Respect," POI listings linked to Wikidata + OSM | **50,000 req/month on-demand; 30 snapshots/month** | Uniform — every country present | CC-BY-SA | **Strongest single answer.** Purpose-built for travel-domain locale-distinctiveness. Cite source on display. [Pricing](https://enterprise.wikimedia.com/pricing/). |
| **GeoNames findNearbyWikipedia** | Sub-country site-level distinctiveness via Wikipedia bridge | Free webservice with credit quota; CC-BY 4.0 daily dump | Excellent | CC-BY 4.0 | Bundle the dump; query the dump locally — no rate limits. [Webservices](https://www.geonames.org/export/web-services.html). |
| **OpenTripMap** | OSM POIs with Wikipedia/Wikidata cross-references | Free tier | OSM-biased (urban Western Europe strongest) | ODbL | Already in need #1; double-duty for richness. |
| **Wikidata SPARQL** | Structured facts (any aspect: dishes, architectural styles, animals native to region) | Free; 60s query/min per User-Agent burst 120s | Excellent | CC0 (Wikidata is dedicated public domain) | **As of 2026-05 SPARQL endpoint is significantly slower than historical** — queries that took 0.6s now 9s. [Query limits](https://www.wikidata.org/wiki/Wikidata:SPARQL_query_service/query_limits). **Don't query at runtime; bake from weekly dump at build time.** |

## Option matrix — Need 3: reverse-geocode (coord → place name)

| Option | Free tier | Coverage | Licensing | Notes |
|---|---|---|---|---|
| **Public Nominatim** | **1 req/sec hard limit; 4 req/min bulk; no auto-complete; no resale** | OSM-derived | ODbL | [Policy](https://operations.osmfoundation.org/policies/nominatim/). Apps "whose primary function is geocoding" required to self-host. Borderline-prohibited for Wend at scale. |
| **Photon (Komoot)** | Public demo for "reasonable" use; self-hostable Apache 2.0 | OSM-derived | Apache 2.0 code, ODbL data | **Drop-in Nominatim replacement** — faster, fewer ToS constraints. Self-host needs ~95 GB disk, 64 GB RAM. [README](https://github.com/komoot/photon/blob/master/README.md). |
| **Geoapify Geocoding** | Included in the 3k/day Places quota | OSM-derived | ODbL + Geoapify attribution | Already on the budget for Geoapify; one-stop. |
| **LocationIQ Reverse-Geocode** | 5k/day | OSM-derived | ODbL + attribution | Same provider as Need #1. |

## Option matrix — Need 4: country/region structured facts

**Recommended approach: bake at build time, ship as asset.** Wikidata SPARQL is too slow for runtime, REST Countries went semi-paid in 2026, and the data isn't volatile enough to need runtime fetches.

| Source | What it provides | License | Bundled size estimate |
|---|---|---|---|
| **Wikidata weekly dump** | Country properties (currency, capital, official languages, ISO codes, area, population, head of state, etc.) | CC0 | ~300 KB JSON for ~250 countries after extraction |
| **GeoNames allCountries.zip** | 11M places + populated-place hierarchy + neighbours + centroids | CC-BY 4.0 | Full dump 1.5 GB; filtered country/region subset ~30 MB |
| **REST Countries** (community mirror) | Pre-baked country-fact JSON | MIT data file | Bundle directly; ~100 KB |
| **Köppen-Geiger V3 (2023)** | 1-km global GeoTIFF, climate zone per coord | CC-BY 4.0 (attribution to Beck et al. 2023) | ~10 MB compressed GeoTIFF, raster-sample at runtime device-side. [GloH2O](https://www.gloh2o.org/koppen/). |
| **Glottolog 5.3** | Every world language with family ancestry | CC-BY 4.0 | 576 KB CSV. [Downloads](https://glottolog.org/meta/downloads). |
| **Hofstede cultural dimensions** | 6 dimensions × 111 countries | **Research-use only; commercial needs review** | <50 KB. [Source](https://geerthofstede.com/research-and-vsm/dimension-data-matrix/). **License review required before shipping.** |

## Option matrix — Need 5: geographic + cultural similarity primitives

All computed device-side from the Need #4 bundled assets — no runtime API:

- **Geographic distance**: haversine between user-guess centroid and Pip's coord. Bundled GeoNames centroids handle this.
- **Same continent / region**: looked up from bundled GeoNames country → continent code.
- **Climate similarity**: Köppen zone match on both points (sample-at-runtime from bundled GeoTIFF).
- **Language family similarity**: Glottolog ancestry match between dominant languages of both countries.
- **Cultural distance**: Euclidean distance in Hofstede dimensions space (pending license clearance) OR substitute with a free composite from continent + language family + religion (Wikidata).

## Worldwide coverage assessment

| Source | India | Nigeria | Brazil | Vietnam | Egypt | Rural / small islands |
|---|---|---|---|---|---|---|
| OSM (Overpass / Photon / Geoapify / LocationIQ) | Strong urban, patchy rural | Lagos strong, rural weak | São Paulo / Rio strong, Amazon weak | Hanoi / HCMC strong | Cairo / Alex strong | Generally weak |
| Wikivoyage (via Wikimedia Enterprise) | Country always present; city coverage uneven | Country always present | Country always present | Country always present | Country always present | Country yes; city-level varies |
| GeoNames | Excellent (GADM admin hierarchy) | Excellent | Excellent | Excellent | Excellent | Decent — populated places only |
| Foursquare | Decent in major cities | Lagos OK, weak elsewhere | Strong | Decent | Decent | Weak |
| Wikidata | Strong | Strong | Strong | Strong | Strong | Strong country/state, thinner for villages |

**Pattern:** OSM-derived APIs cover the world *unevenly* (Western-Europe bias). **Wikidata + Wikivoyage are the most uniform globally** because their structure forces every country to exist. For Wend's worldwide game-correctness, the combination of OSM-for-features + Wikidata-for-facts + Wikivoyage-for-richness is what gives uniform coverage; no single source achieves it.

## Recommended combination (June 2026)

| Need | Primary | Fallback / production swap |
|---|---|---|
| **1. Place feature menu** | Geoapify Places (3k/day free, ODbL, commercial-OK) | Self-hosted Overpass + Photon on ~$10-50/mo VPS once quota tightens |
| **2. Locale-distinctive richness** | **Wikimedia Enterprise Wikivoyage API** (50k/mo free, CC-BY-SA) | GeoNames findNearbyWikipedia as secondary |
| **3. Reverse-geocode** | Photon public demo for spike | Self-hosted Photon for production |
| **4. Country/region structured facts** | **Bundle at build time** — Wikidata + GeoNames + Glottolog + Köppen V3 + Hofstede (license-pending), ~500 KB total asset | n/a — bundled, no runtime fetch |
| **5. Geographic + cultural similarity** | Computed entirely on-device from #4 bundle | n/a |

### Why this combination

- **Zero hard runtime dependencies on rate-limited free tiers** for the game-correctness path (anchor facts, similarity scoring).
- **Two moderate runtime calls per game** (Geoapify for feature menu + Wikivoyage for cultural richness) — well within 90k/day Geoapify and 50k/mo Wikivoyage budgets at any reasonable launch scale.
- **One self-hostable fallback** (Photon) for the reverse-geocode line removes the public-Nominatim ToS landmine.
- **All licenses permit AI-derivative content with attribution** except Hofstede (commercial review pending).
- **Coverage is genuinely worldwide** because the bundled facts come from sources structured around the existence of every country, not just popular ones. The S13a observation (signal too thin for guess accuracy) is most directly addressed by the Wikivoyage layer, which is built for the "what's culturally distinctive about being here" question.

### Tradeoffs to know

- **Wikimedia Enterprise** free tier requires a registered account + User-Agent header; not zero-friction sign-up.
- **Hofstede license** requires commercial-use review before shipping. If review fails, substitute with a composite-similarity computed from continent + language family + religion (Wikidata).
- **Photon self-host** for planet-wide reverse-geocode realistically costs $30-50/mo VPS (the 64 GB RAM is the floor). An India-only or UK-only extract drops well under $10/mo.
- **Köppen GeoTIFF** adds ~10 MB to the install. Acceptable for a phone app; would matter for tighter install budgets.
- **Build-time data refresh cadence**: Wikidata dumps weekly; GeoNames updates daily; Glottolog yearly-ish. A monthly rebuild job for the bundled `country-facts.json` asset is sufficient.

## How this interacts with the model-tier choice

The data-API choice is somewhat orthogonal to the model tier (A1 / A2 / B1 / B2 in [`data-enrichment-direction`](data-enrichment-direction.md)) but interacts via prompt-token-budget:

- **A1 (Gemma 4 E2B self-bundled):** Wikivoyage "Understand" sections may be longer than the model's working window — strip to key points or use Wikidata structured facts only. Smaller menu, structured input.
- **A2 (manufacturer foundation models):** larger context windows. Can digest fuller Wikivoyage prose. Richer data layer becomes directly useful.
- **B1 / B2 (cloud):** no practical prompt-size constraint. Highest-richness data combinations earn their cost most directly here.

As the model tier moves up, paying for richer data (including the ~10 MB Köppen GeoTIFF or the full Wikivoyage prose) becomes more justified because the model can actually use the additional information.

## Reliability-only path (cheapest sub-decision)

If we want to fix only the 504 problem with smallest possible change to current Wend:

1. **Self-host Overpass against the UK extract.** Docker image well-documented, ~64 GB extract, $10-30/mo VPS. Existing `OverpassClient` code changes only the endpoint URL.
2. **No more fair-use 504s.**

Doesn't address data richness at all but removes the most disruptive playtest UX failure. Worth doing for the investigation regardless — every probe currently carries some chance of hitting a 504 instead of measuring what we mean to measure.

## Open questions

1. **Foursquare** at the new 500/mo free tier — is it still useful anywhere in our architecture? Probably not unless we move to paid.
2. **Hofstede commercial license** — needs a real read of their terms before shipping. If blocked, the fallback similarity composite works fine.
3. **Wikivoyage attribution surface** — CC-BY-SA means we credit Wikivoyage somewhere the user sees. In-app About page would be fine.
4. **Photon self-host operational cost** at v1 launch traffic — does $30/mo scale to thousands of users without re-platforming?
5. **OpenTripMap status** — license is the most permissive of the lot but the free-tier numbers weren't surfaced in their current docs. Worth a direct ping if we want to lean on it.
6. **Köppen V3 GeoTIFF** — bundling 10 MB is fine; need a small native-side raster-sampler. Pixel-level lookup is straightforward but worth confirming on iOS/Android both.

## What this does NOT cover

- Weather / climate data at game-time (current weather rather than climate zone). Open-Meteo is the answer — already in the probe menu under Probe 5 ("real weather injection"), would compose with the above.
- Routing / "how does Pip get there" data. Different problem; OpenRouteService or commercial routing.
- Photo / image data. Wend is text-only by design.
