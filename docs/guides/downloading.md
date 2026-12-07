# Downloading

All downloads go through a `Megatron` instance. Build one, reuse it for as many downloads as you
like, and close it when you are done.

## A single file

```java
DownloadResult r = megatron.download("https://mega.nz/file/XXXX#YYYY", Path.of("downloads"));
```

The file is written to `downloads/<name on Mega>`. Its name is sanitized so it is safe on every
filesystem, Windows included. To choose the name yourself, see
[Links and file names](links.md#choosing-the-file-name).

`DownloadResult` tells you what happened:

| Field | Meaning |
|---|---|
| `path()` | Final location of the file. |
| `size()` | Size in bytes. |
| `resumedBytes()` | Bytes that were already on disk from an earlier attempt. |
| `elapsed()` | Duration of this run. |
| `skipped()` | `true` if the file already existed with the right size and nothing was fetched. |
| `averageBytesPerSecond()` | Speed of this run, resumed bytes excluded. |

## Many links and folders

`downloadAll` takes any mix of file and folder links. Folders are expanded into
`<outputDir>/<folder name>/...`, keeping their structure.

```java
BatchResult batch = megatron.downloadAll(
        List.of("https://mega.nz/folder/AAAA#BBBB", "https://mega.nz/file/CCCC#DDDD"),
        Path.of("downloads"),
        listener,
        control);

batch.completed().forEach(r -> System.out.println("OK   " + r.path()));
batch.failed().forEach((url, e) -> System.out.println("FAIL " + url + ": " + e.getMessage()));
```

One failed file does not stop the batch: check `batch.allSucceeded()`, or go through `failed()`.

- `Builder.maxConcurrentFiles(n)` sets how many files are downloaded at the same time (default 1).
  Each file already uses many connections, so raise it with care.
- `Builder.maxFolderFiles(n)` caps the files taken from one folder link (default 500, 0 for no limit).

## Progress and events

Implement only the `DownloadListener` callbacks you need; all of them have empty defaults.

```java
DownloadListener listener = new DownloadListener() {
    @Override
    public void onResolved(String url, String fileName, long size, Path target) {
        System.out.printf("%s (%d bytes) -> %s%n", fileName, size, target);
    }

    @Override
    public void onProgress(String url, long done, long total, double bps) {
        System.out.printf("\r%5.1f%%  %.0f KB/s", done * 100.0 / total, bps / 1024);
    }

    @Override
    public void onFailed(String url, Throwable error) {
        System.err.println("failed: " + error.getMessage());
    }
};
```

| Callback | When |
|---|---|
| `onResolved` | The link was resolved: name, size and target path are known. |
| `onProgress` | Periodically while downloading (every second by default). |
| `onChunkAttempt` | A chunk is being fetched through a given proxy. |
| `onChunkCompleted` | A chunk was fetched, decrypted and written. |
| `onChunkRetry` | A chunk attempt failed and will be retried; `reason` says why. |
| `onCompleted` | The file is complete and verified. |
| `onFailed` | The file failed for good. |

## Pause, resume and cancel

Pass a `DownloadControl` and keep a reference to it:

```java
DownloadControl control = new DownloadControl();
// on another thread:
control.pause();
control.resume();
control.cancel();   // the download ends with DownloadCancelledException
```

## Resume after a crash or restart

While downloading, Megatron writes `<name>.part` and a small sidecar file that records which chunks
are finished. If the process stops, the next download of the same link into the same directory
picks up where it left off; at most the chunks that were in flight are fetched again. Within a
run, a broken transfer resumes inside its chunk. Resume still works if you change the number
of connections between runs.

When the file is complete and its [integrity](../how-it-works.md#integrity) is verified, the
`.part` file is renamed to the final name. If the final file already exists with the right size, it
is skipped (`DownloadSettings.skipExisting`, on by default).

## Errors

All exceptions are unchecked and extend `MegatronException`:

| Exception | Meaning |
|---|---|
| `MegaApiException` | Mega's API returned an error, or the link or its key is not valid. |
| `DownloadException` | The file could not be downloaded after all attempts. |
| `IntegrityException` | The downloaded data does not match the file's MAC. |
| `DownloadCancelledException` | The download was cancelled through `DownloadControl`. |

A file is retried as a whole up to `Builder.fileAttempts(n)` times (default 3); each attempt
resumes from the chunks already on disk.
