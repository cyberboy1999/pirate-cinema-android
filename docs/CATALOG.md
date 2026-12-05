# Public movie and series catalog / Каталог фильмов и сериалов

## Decision — 2026-12-05

Reuse **Cinemeta**, already used for title metadata and the former Popular shelf.
Do not add a second metadata database, account, API key, or streaming provider.
Cinemeta is a catalog of public metadata; it does not supply torrent availability
or playback permissions. Selecting a title runs the existing local torrent search
with title + release year. It does not silently add or play a torrent.

Official evidence:

- [Official Stremio addon registry](https://github.com/Stremio/stremio-official-addons/blob/master/index.json)
  identifies Cinemeta as the official movie/series catalog.
- [Live manifest](https://v3-cinemeta.strem.io/manifest.json) declares `movie`,
  `series`, `top`, `imdbRating` and `genre` support. Filters use that documented
  contract; no scraping or undocumented private API is introduced.
- [Official addon protocol](https://stremio.github.io/stremio-addon-sdk/api/requests/defineCatalogHandler.html)
  explains catalog extras.
- [TMDB documentation](https://developer.themoviedb.org/docs/getting-started)
  requires API-key registration. TMDB is therefore not a new bundled dependency.
  TVmaze remains the separately consented fallback for individual series metadata;
  it is not duplicated as another whole catalog.

## Implementation

`Catalog.tsx` provides Movies / Series, Popular / Top rated and a genre selector.
It renders 20 cards initially, with an explicit Show more action (20 more per
click, up to 100 received records). Poster images are native lazy images from the
existing provider, with asynchronous decoding and no referrer. No background
poster prefetch or per-card detail request occurs. The server currently returns
50 records for an unfiltered collection; the UI presents those honestly rather
than inventing a total or an infinite catalog.

`catalog.mjs` reuses `normalizeCinemeta`, deduplicates IMDb IDs and validates
filters before making requests. Cache: 24-hour TTL, six collections maximum,
100 entries per collection maximum, bounded strings, one versioned localStorage
key. Simultaneous identical requests share work. The UI disables filter controls
while loading, so one mounted catalog has at most one network request. A request
has a 12-second timeout; no timer-based polling or automatic retry loop is used.
An expired saved collection remains usable when the network fails. Full or
corrupt storage does not prevent display. Neither library nor history keys are
read or transmitted by this module.

Integration replaces the old Popular shelf and `loadPopular` startup requests;
it must not render both fetch paths. Component API:

```tsx
<Catalog english={language === "en"} onSelect={query => void search(query)} />
```

Both `english` and `onSelect` are props. Existing search controls, TV focus and
native Android keyboard remain owned by the application.

## Verification

- `pnpm run mobile:typecheck`: PASS after JSDoc typing of the module options.
- `node --test tests/catalog.test.mjs`: 5/5 PASS. Coverage includes normalization,
  identical-request sharing, rating retention across restart, TTL, bounded cache,
  offline fallback, quota errors, rejected/failed responses and privacy boundaries.
- Real public endpoint checks: movie/top 50 records; series/top 50;
  movie/top/genre=Sci-Fi 49; series/imdbRating 50. All supplied normalized titles
  and HTTPS posters. Repeating movie/top made no fifth network request.
- Full suite at first integration point: 39/42 PASS with the earlier four catalog
  tests; three static SystemPlayer assertions were stale during simultaneous
  ArtPlayer migration. Those unrelated tests are being updated by the main task.
- Physical-device rendering/navigation of this new component is not yet verified.
  No APK was installed by this subtask and the running playback soak was untouched.

## Limits / Ограничения

Catalog availability depends on the public Cinemeta service and connectivity.
Titles/descriptions are often English; the UI controls are Russian/English. This
change does not promise localized metadata or availability of a torrent for every
title. Only public catalog request parameters are sent. Current popular/rated
collections are bounded provider lists, not an offline copy of all films ever
released. Cached public metadata is optional and may be evicted without affecting
private viewing history.
