# How it works

This page follows a link from the moment you call `download` to a verified file on disk.

```mermaid
flowchart LR
    L[Mega link] --> P[Parse link]
    P --> R[Resolve via Mega API]
    R --> S[Split into chunks]
    S --> C1[Chunk 1 via proxy A]
    S --> C2[Chunk 2 via proxy B]
    S --> C3[Chunk N via proxy C]
    C1 & C2 & C3 --> D[Decrypt AES-CTR]
    D --> W[Write to .part]
    W --> M{Meta-MAC ok?}
    M -- yes --> F[Rename to final name]
    M -- no --> X[Discard, download again]
```

## Links and keys

A Mega link carries a node handle and, after `#`, the node's key. Megatron parses every public
form (new and legacy, files, folders, a file or subfolder selected inside a folder) without any
Mega SDK.

- A **file key** is 8 words: the AES key, a nonce for AES-CTR and the file's meta-MAC.
- A **folder link** carries the folder's master key. Megatron lists the folder through the API,
  decrypts each node's key with the master key, decrypts the attributes (names) and expands
  subfolders recursively. Each file becomes a self-contained job that can be resolved on any proxy,
  at any retry, without listing the folder again.

## The proxy pool

```mermaid
flowchart LR
    Lists[66 public lists] --> Scrape[Scrape and parse]
    Scrape --> Alive{Connects?}
    Alive -- yes --> Mega{Reaches Mega?}
    Mega -- yes --> Exit[Measure exit IP]
    Exit --> Speed{Speed test?<br/>optional}
    Speed --> Pool[(Pool, grouped<br/>by exit IP)]
    Pool <--> Refresher[Refresher]
    Pool <--> Cache[(Cache file)]
```

- **Validation** runs in stages with many parallel workers, so thousands of candidates are checked
  in minutes. SOCKS4 uses a built-in client, because the JDK's SOCKS client cannot handle it.
- **Exit IPs.** Free lists are full of proxies that are different addresses on the outside but
  leave from the same IP; in one live test, thousands of SOCKS4 entries shared a single exit.
  Megatron measures each proxy's real exit IP and treats proxies sharing an exit as one, because
  Mega's transfer quota is per IP. Proxies whose exit is your own IP are dropped.
- **Scoring.** Each success raises a proxy's score and each failure lowers it. Proxies below the
  threshold are dropped.
- **Benching.** When the CDN rate-limits a proxy (HTTP 403 or 509), the proxy and every proxy that
  shares its exit IP are benched for a while instead of being dropped.
- **Refresh.** The refresher refills the pool when it runs low and tops it up periodically, with
  hysteresis so it does not refill in a loop.

## Parallel chunked download

The file is split into fixed-size chunks (32 MiB by default). Up to `connectionsPerFile` chunks are
fetched at the same time with HTTP Range requests, each through a different proxy and, where the
pool allows, a different exit IP.

Chunks are fetched over HTTPS by default (Megatron asks Mega for `https://` download URLs), so a
proxy only sees which Mega storage host is contacted, and a proxy that tampers with the data breaks
the TLS connection and the chunk is retried elsewhere. The meta-MAC check below still applies.

Each chunk is decrypted as it streams in. AES-CTR lets decryption start at any offset, so chunks are
independent and memory use stays constant whatever the file size. Decrypted bytes are written
straight to their place in `<name>.part`.

```mermaid
sequenceDiagram
    participant D as Downloader
    participant P as Pool
    participant X as Proxy
    participant CDN as Mega CDN
    D->>P: next proxy
    P-->>D: proxy (distinct exit IP)
    D->>X: GET range (via proxy)
    X->>CDN: GET range
    CDN-->>X: ciphertext
    X-->>D: ciphertext
    D->>D: AES-CTR decrypt at offset, write to .part
    D->>P: record success / failure
```

### Resilience

- `Retry-After` is honoured (capped by `retryAfterCap`).
- **503** penalizes the proxy and fetches a fresh CDN URL.
- **429** (too many IPs on one file) retries the same proxy after a growing pause.
- **403/509** bench the proxy's exit IP.
- Each chunk attempt has a time budget and a minimum-speed watchdog; slow attempts move to
  another proxy. When no other exit IP is available, the watchdog leaves the slow proxy alone.
- A broken attempt keeps what it delivered: the retry resumes inside the chunk. An attempt that
  delivered at least 1 MiB does not use up one of the chunk's attempts.
- Each file is retried as a whole a limited number of times, resuming every time.

## Resume

Within a run, a failed chunk attempt keeps the bytes it already decrypted and wrote: the retry
asks only for the rest, from the last 16-byte AES block boundary, so at most 15 bytes are fetched
twice. A small sidecar file next to the `.part` records which chunks are complete, so after a
crash or restart only the missing chunks are fetched again. Chunk boundaries do not depend on the number of connections, so you can change it between
runs.

## Integrity

Mega embeds a **meta-MAC** in every file key: a CBC-MAC computed over the plaintext in Mega's chunk
layout, condensed to 64 bits. Before the final rename, Megatron recomputes it over the downloaded
file. On a mismatch, the data is discarded and the file is downloaded again. The MAC cannot point
to the bad chunk, so the whole file is fetched again. Turn the check off with
`DownloadSettings.Builder.verifyMac(false)`.

## Package map

| Package | Contents |
|---|---|
| `mega` | `MegaLinks` (URL forms), `MegaCrypto` (AES-CBC/ECB/CTR, key derivation), `MegaMac` (integrity), `MegaApiClient`, `FolderExpander` |
| `proxy` | `ProxySources`, `ProxyScraper`, `ProxyValidator`, `ProxyPool`, `PoolRefresher`, `ProxyCache`, `ProxyHarvester` |
| `download` | `ParallelDownloader`, `DownloadSettings`, `DownloadListener`, `DownloadControl`, resume sidecar |
| `http` | `HttpClientFactory`: OkHttp clients routed through a given proxy |
| root | `Megatron` facade, `LinkInfo` and `BatchResult` |

The lower-level pieces can be used on their own: `MegaApiClient`, `FolderExpander`,
`ProxyScraper`, `ProxyValidator`, `ProxyPool`, `PoolRefresher` and `ParallelDownloader`.
