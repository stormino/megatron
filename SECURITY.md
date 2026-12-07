# Security policy

## Supported versions

Only the latest release line gets security fixes.

| Version | Supported |
|---------|-----------|
| 1.x (latest) | Yes |
| < 1.0   | No  |

## Reporting a vulnerability

**Do not open a public issue, pull request or discussion for a vulnerability.**

Report it privately through GitHub's
[private vulnerability reporting](https://github.com/stormino/megatron/security/advisories/new)
(*Security* tab → *Report a vulnerability*). Please include:

- the affected version (or commit) and Java version;
- what an attacker can do, and under which conditions;
- steps or a proof of concept to reproduce it;
- any fix or mitigation you have in mind.

Do not include working Mega link keys or real proxy credentials; use placeholders.

### What to expect

- An acknowledgement within **7 days**.
- An initial assessment (accepted, needs more information, or declined, with reasons) within
  **14 days**.
- For accepted reports, a fix in a patch release, published to Maven Central, and a GitHub
  security advisory crediting you, unless you prefer to stay anonymous.

The project is maintained by one person in spare time, so these are targets, not guarantees.
Please give a reasonable window for a fix before disclosing publicly; 90 days is the default.

## Scope

In scope, for example:

- **Cryptography and integrity:** flaws in key or attribute decryption, AES-CTR streaming, or the
  meta-MAC check (for example a tampered file that passes verification).
- **IP leaks:** cases where traffic that should go through a proxy goes out directly, or where the
  exit-IP check accepts a proxy that exposes your real IP.
- **File system:** path traversal or writes outside the target directory through file or folder
  names in a shared Mega folder, or through resume sidecar files.
- **Parsing:** crashes, hangs or excessive memory use triggered by crafted Mega API responses,
  proxy lists or proxy responses.
- **Secrets in logs:** Mega keys or proxy credentials written to logs or exceptions.

Out of scope:

- Free public proxies observing that you connect to Mega and how much you download. This is
  inherent to using them and is documented in the README. Downloads use HTTPS and payloads are
  end-to-end encrypted; with `httpsDownloads(false)`, proxies can also see which file you fetch.
- Mega rate limits, or Mega's terms of use.
- Vulnerabilities in dependencies with no demonstrated impact on Megatron; Dependabot keeps those
  up to date.
