# Contributing to Megatron

Thanks for taking the time to contribute. This guide covers how to report problems, how to set up
the project, and what a pull request needs before it can be merged.

By taking part you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Before you start

- **Questions** go to [Discussions](https://github.com/stormino/megatron/discussions); see
  [SUPPORT.md](SUPPORT.md).
- **Bugs and feature requests** go to [Issues](https://github.com/stormino/megatron/issues/new/choose).
  Search first, then use the matching form.
- **Security vulnerabilities** must be reported privately; see [SECURITY.md](SECURITY.md).
- **Larger changes** (new public API, new proxy protocols, behaviour changes in the pool or the
  downloader): open an issue first, so we can agree on the approach before you write the code.
  Small fixes and docs improvements can go straight to a pull request.

Never paste a Mega link with its key (the part after `#`) or real proxy credentials into an issue,
a pull request, a test or a log. Use placeholders such as `https://mega.nz/file/AbCdEfGh#<redacted>`.

## Development setup

You need **JDK 21** and **Maven 3.9+**. There is no Maven wrapper; `.mvn/maven.config` only sets
retry options for Maven Central.

```bash
git clone https://github.com/stormino/megatron.git
cd megatron
mvn verify          # build + tests
mvn -Pcli verify    # also builds the runnable CLI jar, as CI does
```

To try the CLI against a real public link:

```bash
java -jar target/megatron-*-cli.jar -o downloads "https://mega.nz/file/XXXX#YYYY"
```

## Making changes

### Branches

Branch from `main` and name the branch after the kind of change:

| Prefix      | Use for |
|-------------|---------|
| `feature/`  | New functionality |
| `fix/`      | Bug fixes |
| `chore/`    | Maintenance, tooling, repository housekeeping |
| `build/`    | Build, CI and release pipeline |
| `deps/`     | Manual dependency upgrades (Dependabot uses its own branches) |
| `docs/`     | Documentation only |

### Code

- Target Java 21 and use its features where they help (records, sealed types, pattern matching).
- Follow the existing style: 4-space indentation, no tabs, `final` where it clarifies intent. An
  [`.editorconfig`](.editorconfig) sets the basics for your editor.
- Keep the public API small. Classes outside the root package and `download.DownloadSettings` /
  `DownloadListener` / `DownloadControl` are usable on their own, so changes to them count as API
  changes too.
- Add Javadoc to new public types and methods.
- Keep the build free of compiler warnings. `javac` runs with `-Xlint:all` and any warning fails
  the build. Fix the cause; if a warning is a false positive, suppress it on the narrowest element
  with `@SuppressWarnings("<lint>")` and a comment saying why.
- Do not add dependencies lightly: the library is meant to be embedded. Explain any new dependency
  in the pull request.

### Tests

- Every bug fix needs a test that fails without the fix; every feature needs tests.
- **Tests must not touch the network.** Use the local fakes in `src/test` (`FakeMega`,
  `FakeSocks4Server`) and `.test` host names. CI must stay deterministic and must not depend on
  Mega or on free proxies being up.
- Code that parses untrusted input (links, Mega responses, proxy lists, node names) has
  [Jazzer](https://github.com/CodeIntelligenceTesting/jazzer) fuzz tests (`*FuzzTest`) in
  `src/fuzz/java`. They are ordinary test sources (registered by `build-helper-maven-plugin`) kept
  out of `src/test`, which OpenSSF Scorecard ignores when it looks for fuzzers. A normal build
  replays their committed inputs under `src/fuzz/resources/**/*FuzzTestInputs/`. To fuzz one
  target locally:

  ```bash
  JAZZER_FUZZ=1 mvn test -Dtest='FileNamesFuzzTest#sanitizeFileName'
  ```

  When fuzzing finds a bug, Jazzer writes the input as `crash-<hash>` in the working directory.
  Move it next to that target's inputs
  (`src/fuzz/resources/<package>/<Class>Inputs/<method>/`) under a descriptive name
  (`regression-<what-it-breaks>`) and commit it with the fix. The **Fuzz** workflow fuzzes every
  target weekly.
- Run `mvn -Pcli verify` before pushing.

### Commits

- Write the subject in the imperative mood, sentence case, no trailing period, about 72 characters
  at most: `Add SOCKS4/SOCKS4a support with a built-in client`.
- Use the body to explain *why* when it isn't obvious from the diff.
- Keep commits focused; unrelated changes go in separate pull requests.

## Pull requests

1. Fill in the pull request template.
2. Make sure CI (*Build and test*) is green.
3. Update the [README](README.md) when behaviour, defaults or the public API change.
4. Add **one label** that tells the release notes where the change belongs. Notes are generated
   from merged pull requests (see [`.github/release.yml`](.github/release.yml)):

   | Label | Release notes section |
   |-------|-----------------------|
   | `breaking` | Breaking Changes (also requires a major version bump) |
   | `enhancement`, `feature` | New Features |
   | `bug`, `fix` | Bug Fixes |
   | `improvement`, `refactor`, `performance` | Improvements |
   | `dependencies` | Dependencies |
   | `documentation` | Documentation |
   | `ignore-for-release` | Left out of the notes |

   If you can't set labels, say which one applies in the description and the maintainer will add
   it. The label list itself is kept in [`.github/labels.yml`](.github/labels.yml).
5. Don't change the version in `pom.xml`: the Release workflow manages it.

The maintainer reviews pull requests as time allows, may ask for changes, and merges once the
pull request is approved and CI is green.

## Releases

Releases are cut by the maintainer with the **Release** workflow; see *Versioning and releases* in
the [README](README.md). Contributors don't need to do anything beyond labelling their pull request.

## License

By contributing, you agree that your contributions are licensed under the project's
[MIT License](LICENSE).
