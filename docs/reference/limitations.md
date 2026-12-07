# Known limitations

- **The meta-MAC can't point to the bad chunk.** A mismatch means downloading the whole file again.
- **SOCKS4 is IPv4 only.** Targets are resolved locally to IPv4 for SOCKS4 proxies.
- **Free proxies are poor.** In a live test, about 35% of candidates answered at all, and under 1%
  of those could open an HTTPS tunnel to Mega (most refuse `CONNECT` or require a login). Expect a
  pool of tens of proxies from 12,000 candidates. That was still enough for 165 MB at up to 7 MB/s.
  A small or slow pool on a given day is normal.
- **Public links only.** Mega accounts, logins and private files are not supported.
- **Proxies see that you use Mega.** Downloads go over HTTPS and payloads are end-to-end encrypted,
  so a proxy sees only the Mega storage host and how much you download, not which file. With
  `httpsDownloads(false)` it can also see the download URL, which identifies the file.

!!! warning "Terms of use"
    Only download files you own or have the right to download. Using proxies to get around a
    service's limits may break its terms of use.
