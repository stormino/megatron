# Command line

Megatron ships a small command-line tool in a runnable jar, `megatron-<version>-cli.jar`, attached
to every [GitHub Release](https://github.com/stormino/megatron/releases). To build it yourself:

```bash
mvn -Pcli package
```

## Usage

```bash
java -jar megatron-cli.jar -o downloads "https://mega.nz/file/XXXX#YYYY"
```

```text
usage: megatron [options] <mega link>...
  -o, --out DIR          output directory (default: downloads)
  -c, --connections N    parallel connections per file (default: 10)
      --chunk-mb N       chunk size in MiB (default: 32)
      --files N          files downloaded at once (default: 1)
      --proxies FILE     use this proxy list (host:port or scheme://host:port per line)
      --cache FILE       proxy cache file (default: megatron-proxy-cache.json)
      --no-cache         do not read or write a proxy cache
      --direct-resolve   resolve links without a proxy
      --no-https         download file data over plain HTTP (still encrypted)
  -V, --version          print the version
```

Quote links in the shell: the `#` in them starts a comment otherwise.

## Examples

Download a folder with 16 connections per file, two files at a time:

```bash
java -jar megatron-cli.jar -c 16 --files 2 -o downloads "https://mega.nz/folder/AAAA#BBBB"
```

Use your own proxies instead of scraping public lists:

```bash
java -jar megatron-cli.jar --proxies my-proxies.txt "https://mega.nz/file/XXXX#YYYY"
```

`my-proxies.txt` has one proxy per line, for example `1.2.3.4:8080` or
`socks5://user:pass@5.6.7.8:1080`.

## Verifying the jar

Each jar on a release has a detached GPG signature (`.asc`). See
[Releases](../project/releases.md#verifying-a-download).
