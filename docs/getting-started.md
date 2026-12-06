# Getting started

## Requirements

- Java **21** or newer.
- An SLF4J binding if you want to see Megatron's logs (for example `slf4j-simple` or Logback).

## Add the dependency

Releases are on Maven Central. Check the
[latest version](https://central.sonatype.com/artifact/io.github.stormino/megatron).

=== "Maven"

    ```xml
    <dependency>
        <groupId>io.github.stormino</groupId>
        <artifactId>megatron</artifactId>
        <version>1.0.0</version>
    </dependency>
    ```

=== "Gradle (Kotlin)"

    ```kotlin
    implementation("io.github.stormino:megatron:1.0.0")
    ```

=== "Gradle (Groovy)"

    ```groovy
    implementation 'io.github.stormino:megatron:1.0.0'
    ```

Snapshots of `main` are published to GitHub Packages; see [Releases](project/releases.md).

## Download a file

```java
import io.github.stormino.megatron.Megatron;
import io.github.stormino.megatron.download.DownloadResult;

import java.nio.file.Path;

try (Megatron megatron = Megatron.builder()
        .cacheFile(Path.of("proxy-cache.json"))   // hot start next time
        .build()) {
    DownloadResult r = megatron.download("https://mega.nz/file/XXXX#YYYY", Path.of("downloads"));
    System.out.printf("%s (%d bytes) in %s%n", r.path(), r.size(), r.elapsed());
}
```

`Megatron` is `AutoCloseable`: closing it stops the background refresher and saves good proxies to
the cache file, if you configured one.

## The first run takes a while

Before the first download, Megatron fills its proxy pool by scraping public lists and validating
the candidates. That can take a few minutes. To do it up front, and to show progress:

```java
Megatron megatron = Megatron.builder()
        .cacheFile(Path.of("proxy-cache.json"))
        .validationProgress((stage, done, total, alive) ->
                System.err.printf("\rvalidating [%s] %d/%d, %d ok", stage, done, total, alive))
        .build();

megatron.warmUp();   // blocks until the pool is ready
```

With a cache file, later starts reuse the proxies that worked last time and are much faster.
`isReady()` and `isWarmingUp()` tell you whether a download can start right away.

!!! tip "Already have proxies?"
    Pass them with `Builder.proxies(...)` and nothing is scraped at all. See
    [Proxies](guides/proxies.md#your-own-proxies).

## Next steps

- [Downloading](guides/downloading.md): batches, folders, progress and pause/resume.
- [Tuning](guides/tuning.md): connections, chunk size and timeouts.
