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

This site is built with [Zensical](https://zensical.org) from the `docs/` folder; the
configuration is in `zensical.toml`.

```bash
python3 -m venv .venv
.venv/bin/pip install --require-hashes -r requirements/docs.txt
.venv/bin/zensical serve
```

`requirements/docs.txt` is locked with hashes. To change the tools, edit `requirements/docs.in`
and run `pip-compile --generate-hashes --strip-extras -o requirements/docs.txt requirements/docs.in`.

Every page has an edit button that opens it on GitHub.
