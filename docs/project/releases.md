# Releases

Megatron follows [Semantic Versioning](https://semver.org):

- **major**: breaking change to the public API;
- **minor**: new backwards-compatible feature;
- **patch**: bug fix.

Release notes are on the [Releases page](https://github.com/stormino/megatron/releases).

## Where to get it

| Channel | What |
|---|---|
| [Maven Central](https://central.sonatype.com/artifact/io.github.stormino/megatron) | Releases. |
| [GitHub Releases](https://github.com/stormino/megatron/releases) | The same jars plus the runnable CLI jar, each with a `.asc` signature. |
| GitHub Packages | `-SNAPSHOT` builds of `main`. |

## Verifying a download

Releases are signed with the release key
`5286EA87694CD48A17B69D7279F90E229AB978F1`.

The key is published on public keyservers, as Maven Central requires:

```bash
gpg --keyserver keyserver.ubuntu.com --recv-keys 5286EA87694CD48A17B69D7279F90E229AB978F1
gpg --verify megatron-1.0.0-cli.jar.asc megatron-1.0.0-cli.jar
```

`Good signature` with that fingerprint means the jar is the one the release workflow built.

!!! note
    GitHub Release assets carry signatures from the release after 1.0.0 on. Artifacts on Maven
    Central have always been signed.

## How releases are made

A maintainer starts the **Release** workflow on `main`. It sets the version, runs the full build
and tests, publishes to Maven Central, signs the jars, tags `vX.Y.Z`, creates the GitHub Release
with generated notes and moves `main` to the next `-SNAPSHOT`. The details are in the
[README](https://github.com/stormino/megatron#versioning-and-releases).
