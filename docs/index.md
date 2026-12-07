# Megatron

**Megatron** is a Java 21 library that downloads public [Mega.nz](https://mega.nz) files and folders
through a rotating pool of free proxies. Each file is split into fixed-size chunks that are fetched
in parallel, each one through a **different proxy**, decrypted on the fly and written straight to
disk.

```java
try (Megatron megatron = Megatron.builder().build()) {
    megatron.download("https://mega.nz/file/XXXX#YYYY", Path.of("downloads"));
}
```

It is a headless, embeddable port of the ideas in
[mega-downloader-proxy-rotator](https://github.com/SuperPHaze/mega-downloader-proxy-rotator)
(Python/PyQt6), with no GUI and no Mega SDK.

!!! warning "Use it responsibly"
    Only download files you own or have the right to download. Using proxies to get around a
    service's limits may break its terms of use, and free public proxies are run by unknown third
    parties. Mega payloads are end-to-end encrypted, and downloads go over HTTPS, so a proxy sees
    only that you connect to Mega's storage hosts, not which file you fetch.

## Features

<div class="grid cards" markdown>

-   :material-link-variant: **Mega built in**

    ---

    Public file and folder links, legacy `#!`/`#F!` forms, folder links with a selected file or
    subfolder. Keys and attributes are decrypted and shared folders expanded recursively.

-   :material-server-network: **Proxy harvesting**

    ---

    66 public HTTP, SOCKS5 and SOCKS4 lists, checked in stages: *can it connect?*, *can it reach
    Mega?*, and optionally *how fast is it?*

-   :material-ip-network: **Exit-IP awareness**

    ---

    Proxies that leave from the same IP count as one, because Mega's quota is per IP. Proxies that
    would expose your own IP are dropped.

-   :material-scoreboard: **Scored pool**

    ---

    Successes raise a proxy's score, failures lower it. Rate-limited proxies are benched, not
    killed. A background refresher keeps the pool topped up.

-   :material-download-multiple: **Parallel chunked download**

    ---

    32 MiB chunks over 10 connections by default, decrypted with AES-CTR at constant memory,
    written to `.part` and renamed when complete.

-   :material-shield-check: **Integrity and resume**

    ---

    Every file is checked against the meta-MAC in its key. A broken transfer resumes inside its
    chunk, and a sidecar records finished chunks across restarts.

</div>

## Where to go next

- [Getting started](getting-started.md): add the dependency and download your first file.
- [Guides](guides/downloading.md): batches, folders, progress, your own proxies, tuning and the CLI.
- [How it works](how-it-works.md): the pipeline from link to verified file.
- [API reference](reference/api.md): the Javadoc.
