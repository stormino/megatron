# API reference

The Javadoc is generated from the source:

- **[Javadoc for `main`](https://stormino.github.io/megatron/api/)**: published with this site from the
  latest commit on `main` (the next `-SNAPSHOT`).
- **[Javadoc for releases on javadoc.io](https://javadoc.io/doc/io.github.stormino/megatron)**: one
  per version published to Maven Central.

## Where to start

| Type | What it is |
|---|---|
| `Megatron` | The entry point: build one with `Megatron.builder()`. |
| `DownloadSettings` | Per-transfer settings: connections, chunk size, timeouts. See [Tuning](../guides/tuning.md). |
| `DownloadListener` | Callbacks for progress and events. |
| `DownloadControl` | Pause, resume and cancel. |
| `DownloadResult`, `BatchResult` | What a download or a batch produced. |
| `LinkInfo` | What a link points to, from `Megatron.resolve`. |
| `ProxyInfo` | A proxy; `ProxyInfo.parse("socks5://host:port")`. |
