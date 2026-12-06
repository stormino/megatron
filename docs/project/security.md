# Security

Report vulnerabilities **privately** through
[GitHub's private vulnerability reporting](https://github.com/stormino/megatron/security/advisories/new),
never in a public issue. The full policy, with supported versions, response times and scope, is in
[SECURITY.md](https://github.com/stormino/megatron/blob/main/SECURITY.md).

## What the project does

- **Code scanning:** CodeQL analyzes the Java code and the workflows on every pull request.
- **Fuzzing:** parsers of untrusted input (links, Mega responses, proxy lists, file names) have
  Jazzer fuzz tests, fuzzed weekly.
- **Supply chain:** dependencies and actions are updated by Dependabot, actions are pinned by commit
  SHA, and the project is rated by
  [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/stormino/megatron).
- **Signed releases:** artifacts on Maven Central and on GitHub Releases are GPG-signed.
- **OpenSSF Best Practices:** the project's self-assessment against the
  [OpenSSF Best Practices criteria](https://www.bestpractices.dev/projects/17595) is public.
