# Proxies

By default Megatron builds its own pool from public proxy lists. You can also bring your own.

## The scraped pool

On the first download (or on `warmUp()`), Megatron:

1. downloads 66 public lists of HTTP, SOCKS5 and SOCKS4 proxies, in several formats;
2. checks up to `maxCandidates` of them (default 12,000) in stages: *can it connect at all?*, then
   *can it reach Mega?*, optionally *how fast is it?*;
3. measures each proxy's **exit IP** and drops proxies that would expose your own IP;
4. adds the survivors to the pool, grouping proxies that share an exit IP.

Expect a pool of tens of proxies out of thousands of candidates: most free proxies are dead or
refuse HTTPS tunnels. See [Known limitations](../reference/limitations.md).

### Watching validation

```java
Megatron.builder()
        .validationProgress((stage, done, total, alive) ->
                System.err.printf("\r[%s] %d/%d, %d ok", stage, done, total, alive))
        .build();
```

### Parallel checks

Each stage checks many proxies at the same time (200 in the first stage). On home routers with a
small connection table this can stall other traffic while validation runs. Lower it with
`ProxyValidator.Settings.defaults().withWorkers(50)` in `Builder.validatorSettings(...)`, or
`--validate-workers 50` on the command line.

### Speed test

The optional third stage downloads a small file through each proxy to measure its speed. Pair it
with the throughput selection mode to prefer the fastest proxies:

```java
Megatron.builder()
        .validatorSettings(ProxyValidator.Settings.defaults().withSpeedTest(true))
        .selectionMode(ProxyPool.SelectionMode.THROUGHPUT)
        .build();
```

| Selection mode | Picks |
|---|---|
| `SCORE` (default) | Proxies with the best success record. |
| `THROUGHPUT` | The fastest proxies observed. |

### Cache

```java
Megatron.builder().cacheFile(Path.of("proxy-cache.json")).build();
```

Good proxies are saved on `close()` and reloaded on the next start, so later starts skip most of
the validation. Entries older than `cacheTtl` (default 6 hours) are ignored.

### Refresher

A background refresher keeps the pool healthy. It refills the pool when fewer than 8 proxies are
left (at most every 10 minutes) and tops it up every 6 hours, with hysteresis so it does not refill
in a loop. Change it with `Builder.refresher(PoolRefresher.Settings)`, or pass `null` to turn it off.

### Your own list sources

`Builder.sources(List<ProxySource>)` replaces the built-in lists. `ProxySources.defaults()` returns
them, if you want to add to the defaults rather than replace them.

## Your own proxies

With a static list, nothing is scraped and no refresher runs:

```java
Megatron.builder()
        .proxies(List.of(
                ProxyInfo.parse("http://user:pass@1.2.3.4:8080"),
                ProxyInfo.parse("socks5://5.6.7.8:1080"),
                ProxyInfo.parse("9.9.9.9:3128")))       // no scheme: HTTP
        .build();
```

Supported schemes: `http`, `socks5` and `socks4`. SOCKS4 uses a built-in client, because the JDK's
SOCKS client cannot handle it.

## How the pool behaves

- Each success raises a proxy's score and each failure lowers it; proxies that fall too low are
  dropped.
- When Mega's CDN rate-limits a proxy (HTTP 403 or 509), the proxy is **benched** for a while rather
  than dropped, together with every other proxy that shares its exit IP.
- Rotation spreads chunks across distinct exit IPs, because Mega's quota is per IP.

More in [How it works](../how-it-works.md#the-proxy-pool).
