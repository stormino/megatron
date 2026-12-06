# Contributing

Contributions are welcome. The full guide is
[CONTRIBUTING.md](https://github.com/stormino/megatron/blob/main/CONTRIBUTING.md); the short
version:

- **Questions** go to [Discussions](https://github.com/stormino/megatron/discussions).
- **Bugs and feature requests** go to [Issues](https://github.com/stormino/megatron/issues/new/choose).
- **Larger changes:** open an issue first to agree on the approach.
- **Build:** JDK 21 and Maven, then `mvn -Pcli verify`. Tests must not touch the network.
- **Never** paste a Mega link with its key, or real proxy credentials, into an issue, a pull
  request or a test.

Everyone taking part follows the
[Code of Conduct](https://github.com/stormino/megatron/blob/main/CODE_OF_CONDUCT.md). For help, see
[SUPPORT.md](https://github.com/stormino/megatron/blob/main/SUPPORT.md).

## Working on the docs

This site is built with [MkDocs Material](https://squidfunk.github.io/mkdocs-material/) from the
`docs/` folder.

```bash
python3 -m venv .venv
.venv/bin/pip install --require-hashes -r docs/requirements.txt
.venv/bin/mkdocs serve
```

Every page has an edit button that opens it on GitHub.
