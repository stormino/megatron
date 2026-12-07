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
      --validate-workers N  proxies checked at once while validating (default: 200);
                         lower it if other traffic stalls during validation
      --max-candidates N candidate proxies validated per refill (default: 12000)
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

## Your network slows down while validating

Validation checks up to 12,000 candidate proxies, 200 at a time. Most are dead, so most of those
connections never get an answer, and home routers keep an entry for each one for a while. If other
devices or browser tabs time out during validation, the router's connection table is full: check
fewer proxies at once.

```bash
java -jar megatron-cli.jar --validate-workers 50 -o downloads "https://mega.nz/file/XXXX#YYYY"
```

Validation takes longer: the first stage gives each candidate up to 4 seconds, so 12,000
candidates take about 4 minutes at 200 workers and about 16 at 50. To keep it short, also check
fewer candidates, e.g. `--validate-workers 50 --max-candidates 3000` (about 4 minutes), at the cost
of finding fewer usable proxies.

The proxy cache (`--cache`, on by default) means later starts begin with the proxies that worked
last time. It is saved when the program ends, including when you stop it with Ctrl+C.

## Verifying the jar

Each jar on a release has a detached GPG signature (`.asc`). See
[Releases](../project/releases.md#verifying-a-download).
