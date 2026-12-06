# Links and file names

## Supported links

| Form | Example |
|---|---|
| File | `https://mega.nz/file/<handle>#<key>` |
| Folder | `https://mega.nz/folder/<id>#<key>` |
| File inside a folder | `https://mega.nz/folder/<id>#<key>/file/<handle>` |
| Subfolder | `https://mega.nz/folder/<id>#<key>/folder/<handle>` |
| Legacy file | `https://mega.nz/#!<handle>!<key>` |
| Legacy folder | `https://mega.nz/#F!<id>!<key>` (optionally `!<handle>`) |

`Megatron.isMegaLink(url)` checks a URL without any network access.

!!! danger "The part after `#` is the key"
    Anyone who has the full link can decrypt the content. Redact it when you share logs or report
    issues: `https://mega.nz/file/AbCdEfGh#<redacted>`.

## Inspecting a link

`resolve` asks Mega's API what a link points to, without downloading anything:

```java
LinkInfo info = megatron.resolve("https://mega.nz/folder/AAAA#BBBB");
System.out.printf("%s: %d files, %d bytes%n", info.name(), info.totalFiles(), info.totalBytes());

for (LinkInfo.Entry e : info.files()) {
    System.out.printf("%s/%s %d bytes%n", String.join("/", e.folders()), e.fileName(), e.size());
}
```

- For a folder, each `Entry` has a `url()` that downloads exactly that file.
- `truncated()` tells you how many files were left out because of `maxFolderFiles`.
- With `DownloadSettings.resolveViaProxy(false)`, `resolve` needs no proxies at all and answers
  right away, even while the pool is still empty. API calls are not quota-limited, so this is
  usually safe.

## Choosing the file name

Pass a name to `download` to override the one from Mega:

```java
LinkInfo.Entry first = info.files().get(0);
megatron.download(first.url(), Path.of("downloads"), "My Movie (2024).mkv", listener, control);
```

## How names are sanitized

File and folder names come from whoever shared the link, so Megatron treats them as untrusted and
makes them safe on every filesystem:

- path separators, `<>:"|?*` and control characters become `_`;
- names made only of dots (`.`, `..`) are replaced, so nothing can leave the target directory;
- leading and trailing spaces and trailing dots are removed (Windows drops them silently);
- Windows device names (`CON`, `PRN`, `NUL`, `COM1`, ...) get a `_` prefix;
- file names are cut to 200 characters (folders to 120), keeping a short extension.

These rules are checked by fuzz tests.
