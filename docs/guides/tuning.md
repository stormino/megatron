# Tuning

Most settings live in two places: `Megatron.Builder` for the instance, and `DownloadSettings` for
each file transfer.

```java
Megatron.builder()
        .downloadSettings(DownloadSettings.builder()
                .connectionsPerFile(16)
                .chunkSize(16L * 1024 * 1024)
                .minThroughputBps(100 * 1024)   // 0 disables the speed watchdog
                .resolveViaProxy(false)         // resolve links directly
                .build())
        .maxConcurrentFiles(2)
        .build();
```

## `DownloadSettings`

| Setting | Default | What it does |
|---|---|---|
| `connectionsPerFile` | 10 | Chunks fetched in parallel for one file, each through a different proxy. |
| `chunkSize` | 32 MiB | Size of each chunk. Smaller chunks lose less on failure but cost more requests. |
| `chunkAttempts` | 8 | Attempts per chunk, each through another proxy, before the chunk counts as failed. |
| `maxFailedChunks` | 3 | A file attempt is aborted once this many chunks have used up their attempts. |
| `connectTimeout` | 10 s | TCP connect timeout per request. |
| `readTimeout` | 30 s | Read timeout per request. |
| `chunkMaxDuration` | 180 s | Time budget for one chunk attempt. |
| `minThroughputBps` | 200 KiB/s | Speed watchdog: slower chunk attempts are aborted and retried elsewhere, keeping the bytes already received. Not applied when no other exit IP is available. `0` disables it. |
| `throughputGrace` | 15 s | Time before the watchdog starts judging an attempt. |
| `throughputWindow` | 20 s | Window over which the watchdog measures speed. |
| `backoffMax` | 8 s | Longest pause between chunk retries. |
| `retryAfterCap` | 60 s | Longest `Retry-After` honoured. |
| `tooManyIpsBackoff` / `…Max` | 6 s / 20 s | Pause, growing per attempt, when the CDN answers 429 (too many IPs on the same file). |
| `resolveAttempts` | 5 | Attempts to resolve a link to a download URL. |
| `resolveViaProxy` | `true` | Resolve links through a proxy. `false` resolves them directly; API calls are not quota-limited. |
| `minFreeDiskBytes` | 100 MiB | Free space that must remain after a download; checked before starting. |
| `skipExisting` | `true` | Skip files that already exist with the right size. |
| `progressInterval` | 1 s | How often `onProgress` is called. |
| `verifyMac` | `true` | Check the file against Mega's meta-MAC before the final rename. |

## `Megatron.Builder`

| Setting | Default | What it does |
|---|---|---|
| `sources` | 66 built-in lists | Proxy lists to scrape. |
| `proxies` | none | Use exactly these proxies; nothing is scraped. |
| `cacheFile` | none | Where good proxies are saved and reloaded. |
| `cacheTtl` | 6 h | Maximum age of cached proxies. |
| `validatorSettings` | defaults | Validation stages, timeouts, workers and speed test. |
| `validationProgress` | none | Listener for validation progress. |
| `poolSettings` | defaults | Scoring rules of the pool. |
| `selectionMode` | `SCORE` | `SCORE` or `THROUGHPUT`. |
| `refresher` | defaults | Background refill settings; `null` turns it off. |
| `maxCandidates` | 12,000 | Scraped candidates validated per refill. |
| `maxConcurrentFiles` | 1 | Files downloaded at the same time by `downloadAll`. |
| `fileAttempts` | 3 | Whole-file attempts; each resumes the previous one. |
| `maxFolderFiles` | 500 | Files taken from one folder link; `0` for no limit. |
| `userAgent` | built-in | User agent for all requests. |
| `httpsDownloads` | `true` | Fetch file data over HTTPS. `false` uses plain HTTP: contents stay encrypted and MAC-checked, but proxies can see which file you fetch. Every pooled proxy already passed an HTTPS check, so turn it off only for proxies that cannot reach Mega's storage hosts. |

## Tips

- **Slow pool, big files:** keep the default chunk size and raise `connectionsPerFile`; the more
  distinct exit IPs the pool has, the more connections are useful.
- **Many small files:** raise `maxConcurrentFiles` instead of `connectionsPerFile`.
- **Flaky proxies:** lower `minThroughputBps` if good-enough proxies keep getting aborted, or set it
  to `0` to disable the watchdog.
- **Fast startup for `resolve`:** `resolveViaProxy(false)` makes link inspection independent of the
  pool.
