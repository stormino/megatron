# Megatron

[![CI](https://github.com/stormino/megatron/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/stormino/megatron/actions/workflows/ci.yml)
[![CodeQL](https://github.com/stormino/megatron/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/stormino/megatron/actions/workflows/codeql.yml)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/stormino/megatron/badge)](https://scorecard.dev/viewer/?uri=github.com/stormino/megatron)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/17595/badge)](https://www.bestpractices.dev/projects/17595)
[![Maven Central](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fio%2Fgithub%2Fstormino%2Fmegatron%2Fmaven-metadata.xml&label=maven%20central)](https://central.sonatype.com/artifact/io.github.stormino/megatron)
[![Javadoc](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fio%2Fgithub%2Fstormino%2Fmegatron%2Fmaven-metadata.xml&label=javadoc)](https://javadoc.io/doc/io.github.stormino/megatron)
[![Java 21](https://img.shields.io/badge/Java-21-blue)](https://openjdk.org/projects/jdk/21/)
[![Docs](https://img.shields.io/badge/docs-stormino.github.io-blue)](https://stormino.github.io/megatron/)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

Java 21 library that downloads public **Mega.nz** files and folders through a rotating pool of
free proxies. Each file is split into fixed-size chunks that are fetched in parallel, each one
through a **different proxy**, decrypted on the fly and written straight to disk.

**Documentation: [stormino.github.io/megatron](https://stormino.github.io/megatron/)**

It is a port of the ideas in
[mega-downloader-proxy-rotator](https://github.com/SuperPHaze/mega-downloader-proxy-rotator)
(Python/PyQt6), rebuilt as a headless, embeddable library with no GUI.

> Only download files you own or have the right to download. Using proxies to get around a
> service's limits may break its terms of use, and free public proxies are run by unknown third
> parties. Mega payloads are end-to-end encrypted, and downloads go over HTTPS, so a proxy sees
> only that you connect to Mega's storage hosts, not which file you fetch. A proxy does learn your
> public IP, like any server you connect to.

## Features

- **Mega built in.** Parses public file and folder links, including legacy `#!`/`#F!` forms and
  folder links with a selected file or subfolder. Decrypts keys and attributes and expands shared
  folders recursively. It does not depend on any Mega SDK.
- **Proxy harvesting.** Ships with 66 public proxy lists (HTTP, SOCKS5, SOCKS4) in several
  formats. Candidates are checked in two stages (*can it connect at all?* then *can it reach
  Mega?*), with an optional third stage that measures real speed. SOCKS4 uses a built-in client,
  because the JDK's own SOCKS client cannot handle it.
- **Exit-IP awareness.** Free lists are full of proxies that are different addresses on the
  outside but leave from the same IP. In one live test, thousands of SOCKS4 entries shared a single
  exit. Validation measures each proxy's real exit IP, and drops proxies that would expose your own
  IP. The pool treats proxies sharing an exit as one, because Mega's quota is per IP: rotation spreads
  chunks across distinct exits, and a rate limit benches the whole group.
- **Scored pool.** Each success raises a proxy's score and each failure lowers it. Proxies that
  fall too low are dropped. When the CDN rate-limits a proxy (403/509), the proxy is benched for a
  while instead of being killed. A background refresher refills the pool when fewer than 8
  proxies are left (at most every 10 minutes) and tops it up every 6 hours, with hysteresis so
  it does not refill in a loop. Good proxies are saved to an on-disk cache so the next start is fast.
- **Parallel chunked download.** Fixed chunks of 32 MiB by default, fetched over 10 Range
  connections by default. Decryption uses AES-CTR and memory use stays constant. The file is
  written to `<name>.part` and atomically renamed when complete.
- **Integrity check.** Before the final rename, the file is checked against the meta-MAC that Mega
  embeds in every file key. On a mismatch, the corrupt data is discarded and the file is downloaded
  again. Turn it off with `DownloadSettings.Builder.verifyMac(false)`.
- **Granular resume.** Within a run, a broken transfer resumes inside its chunk, so a failure costs
  at most 15 bytes. Across runs, a sidecar file records which chunks are finished: a crash costs at
  most the chunks in flight, and resume still works if you change the number of connections.
- **Resilience:**
  - The `Retry-After` header is honoured.
  - 503 responses kill that proxy and fetch a fresh CDN URL.
  - On 429 the same proxy is retried after a pause.
  - Each chunk attempt has a time budget and a minimum-speed watchdog. The watchdog spares the last
    usable exit IP: a slow proxy is better than none.
  - An attempt that delivered at least 1 MiB before failing does not use up an attempt.
  - Each file is retried as a whole a limited number of times.
- **Control:** pause, resume and cancel, plus listener callbacks for progress, chunks and results.

## Installation

From 1.0.0, releases are on **Maven Central**, so no repository or token is needed:

```xml
<dependency>
    <groupId>io.github.stormino</groupId>
    <artifactId>megatron</artifactId>
    <version>1.0.0</version>
</dependency>
```

Each [GitHub Release](https://github.com/stormino/megatron/releases) also carries the library jar,
a runnable CLI jar, sources and javadoc.

Development snapshots (`X.Y.Z-SNAPSHOT`, one per push to `main`) are published to GitHub Packages
only. To use one, add the repository below plus a `github` server in `~/.m2/settings.xml` with your
username and a token that has the `read:packages` scope (GitHub Packages requires one even for
public packages):

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/stormino/megatron</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>
```

## Usage

```java
try (Megatron megatron = Megatron.builder()
        .cacheFile(Path.of("proxy-cache.json"))     // hot start next time
        .build()) {

    // single file
    DownloadResult r = megatron.download("https://mega.nz/file/XXXX#YYYY", Path.of("downloads"));

    // many links, folders expanded into downloads/<folder name>/...
    BatchResult batch = megatron.downloadAll(
            List.of("https://mega.nz/folder/AAAA#BBBB", "https://mega.nz/file/CCCC#DDDD"),
            Path.of("downloads"),
            new DownloadListener() {
                @Override
                public void onProgress(String url, long done, long total, double bps) {
                    System.out.printf("%s %.1f%%%n", url, done * 100.0 / total);
                }
            },
            new DownloadControl());   // keep a reference to pause()/resume()/cancel()
}
```

The first call fills the pool by scraping and validating proxies, which can take a few minutes.
Call `megatron.warmUp()` to do that up front, and pass
`Megatron.Builder.validationProgress(...)` to watch it.

### Inspecting a link and naming the file

```java
LinkInfo info = megatron.resolve("https://mega.nz/folder/AAAA#BBBB");   // nothing is downloaded
for (LinkInfo.Entry e : info.files()) {
    System.out.printf("%s/%s %d bytes%n", String.join("/", e.folders()), e.fileName(), e.size());
}
LinkInfo.Entry first = info.files().get(0);
megatron.download(first.url(), Path.of("downloads"), "My Movie (2024).mkv", listener, control);
```

`resolve` only calls the Mega API. With `resolveViaProxy(false)` it needs no proxies at all, so it
answers right away even while the pool is still empty. `isReady()` and `isWarmingUp()` tell
whether downloads can start without waiting for `warmUp()`; `Megatron.isMegaLink(url)` checks a
URL without network access.

### Your own proxies

```java
Megatron.builder()
        .proxies(List.of(ProxyInfo.parse("http://user:pass@1.2.3.4:8080"),
                         ProxyInfo.parse("socks5://5.6.7.8:1080")))
        .build();
```

With a static list, nothing is scraped and no refresher runs.

### Tuning

```java
Megatron.builder()
        .downloadSettings(DownloadSettings.builder()
                .connectionsPerFile(16)
                .chunkSize(16L * 1024 * 1024)
                .minThroughputBps(100 * 1024)   // 0 disables the speed watchdog
                .resolveViaProxy(false)         // resolve links directly (API calls are not quota-limited)
                .build())
        .maxConcurrentFiles(2)
        .selectionMode(ProxyPool.SelectionMode.THROUGHPUT)
        .validatorSettings(ProxyValidator.Settings.defaults().withSpeedTest(true))
        .build();
```

The lower-level pieces can also be used on their own: `MegaApiClient`, `FolderExpander`,
`ProxyScraper`, `ProxyValidator`, `ProxyPool`, `PoolRefresher` and `ParallelDownloader`.

## CLI

```bash
mvn -Pcli package
java -jar target/megatron-*-cli.jar -o downloads "https://mega.nz/file/XXXX#YYYY"
java -jar target/megatron-*-cli.jar --help
```

## Build

```bash
mvn verify          # build + tests
mvn -Pcli verify    # also the runnable CLI jar
JAZZER_FUZZ=1 mvn test -Dtest='MegaLinksFuzzTest#parseArbitraryUrl'   # fuzz one target
```

Parsers of untrusted input have [Jazzer](https://github.com/CodeIntelligenceTesting/jazzer) fuzz
tests. A normal build replays their saved inputs; the **Fuzz** workflow fuzzes them weekly.

## Versioning and releases

The project follows [Semantic Versioning](https://semver.org). `main` always carries the next
version with `-SNAPSHOT`. Only the **Release** workflow produces release versions.

- **CI** (`.github/workflows/ci.yml`) builds and tests every pull request and every push to `main`.
  Each push to `main` also publishes the current `-SNAPSHOT` to GitHub Packages.
- **Release** (`.github/workflows/release.yml`) is started by hand from the Actions tab on `main`,
  or with `gh workflow run release.yml -f version=X.Y.Z`. It:
  1. sets the pom to `X.Y.Z` and runs the full build and tests;
  2. signs `X.Y.Z` with the release GPG key and publishes it to Maven Central, waiting until
     Central has validated and published it (releases on Central are permanent);
  3. commits `Release X.Y.Z`, tags `vX.Y.Z` and creates the GitHub Release, with notes generated
     from merged pull requests and the jars attached, each with a detached GPG signature
     (`.asc`) made with the release key;
  4. moves `main` to the next `-SNAPSHOT` version (the next patch by default; `next_version`
     overrides it).

  If `version` is left empty, it releases the current snapshot version. Release notes group pull
  requests by label (`breaking`, `enhancement`, `bug`, `dependencies`, ...), as configured in
  `.github/release.yml`.
- **Central check** (`.github/workflows/central-check.yml`) is a manual dry run of the Central
  path. It uploads a throwaway `0.0.0-check.N` version, waits for Central's validation and drops
  it without publishing. Run it after changing the pom, the signing key or the credentials.
- Secrets: `CENTRAL_USERNAME`/`CENTRAL_PASSWORD` (Central Portal user token), `GPG_PRIVATE_KEY`
  and `GPG_PASSPHRASE` (release signing key `5286EA87694CD48A17B69D7279F90E229AB978F1`), and
  `RELEASE_DEPLOY_KEY`: the private half of a write-enabled deploy key. `main` is protected by a
  ruleset (pull requests and passing checks required) that only this deploy key may bypass, so the
  Release workflow can push its commits and tag.
- **Dependabot** opens weekly pull requests for Maven dependencies and GitHub Actions. Actions
  are pinned by commit SHA with the version in a comment; Dependabot updates both.
- **CodeQL** (`.github/workflows/codeql.yml`) scans the Java code and the workflows on every pull
  request, every push to `main` and weekly. **Scorecard** (`.github/workflows/scorecard.yml`) rates
  supply-chain practices weekly and on pushes to `main`. Findings of both show under
  *Security → Code scanning*.

Which number to bump:
- **major**: breaking change to the public API;
- **minor**: new backwards-compatible feature;
- **patch**: bug fix.

While the version is `0.x`, minor releases may still break the API.

## Package map

| Package    | Contents |
|------------|----------|
| `mega`     | `MegaLinks` (URL forms), `MegaCrypto` (AES-CBC/ECB/CTR, key derivation), `MegaMac` (integrity), `MegaApiClient`, `FolderExpander` |
| `proxy`    | `ProxySources`, `ProxyScraper`, `ProxyValidator`, `ProxyPool`, `PoolRefresher`, `ProxyCache`, `ProxyHarvester` |
| `download` | `ParallelDownloader`, `DownloadSettings`, `DownloadListener`, `DownloadControl`, resume sidecar |
| `http`     | `HttpClientFactory`: OkHttp clients routed through a given proxy |
| root       | `Megatron` facade and `BatchResult` |

## Known limitations

- The meta-MAC can't point to the bad chunk, so a mismatch means downloading the whole file again.
- SOCKS4 can only reach IPv4 addresses, so targets are resolved locally to IPv4 for SOCKS4 proxies.
- Free proxies are poor. In a live test, about 35% of candidates answered at all, and under 1% of
  those could open an HTTPS tunnel to Mega (most refuse `CONNECT` or require a login). Expect a pool
  of tens of proxies from 12,000 candidates. That was still enough for 165 MB at up to 7 MB/s.

## Contributing and support

Contributions are welcome: see [CONTRIBUTING.md](CONTRIBUTING.md) and the
[Code of Conduct](CODE_OF_CONDUCT.md). For questions and bug reports, see [SUPPORT.md](SUPPORT.md).
Report vulnerabilities privately as described in [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE). Portions derive from
[mega-downloader-proxy-rotator](https://github.com/SuperPHaze/mega-downloader-proxy-rotator)
(MIT, © SuperPHaze); see [NOTICE](NOTICE).
