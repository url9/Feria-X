# BotFleet
BotFleet — a Rust-powered multi-account Lichess BOT platform with per-account Docker isolation, process-isolated engines, a concurrent orchestrator, and Python-script extensions for engine- and account-level customization (e.g. duel).

A multi-account Lichess BOT management platform. It consolidates several
per-account bot repositories into a single client with a Rust core, per-account
Docker containers, and an Orchestrator.

> Status: **P3 implemented** (multi-account orchestration + live game loop +
> external extensions + full scripted capability set). The client provides
> only the mechanism; capability scripts (duel / book / tablebase / AtomicDB /
> collector / push / dodge / seek) live in a separate repository,
> [`bot-fleet-script`](https://github.com/url9/bot-fleet-script), and are mounted
> as isolated child processes — no script is bundled with the client (see
> [`docs/EXTENSIONS.md`](./docs/EXTENSIONS.md) and the full
> [`docs/API.md`](./docs/API.md) reference). The core remains purely
> mechanical: every game capability is an external script and no strategy code
> lives in the client. The GUI (P4) is still planned — the previous per-account
> clients keep serving until cutover. See [`ARCHITECTURE.md`](./ARCHITECTURE.md)
> for the full design, isolation model, config schema, and migration plan.

## Design at a glance

- **Account isolation (containers):** each account runs in its own Docker
  container with its own token, engine, extensions, and state volume. Accounts
  share no runtime state. Cross-account coordination (e.g. duels between two
  accounts) is handled only by the Orchestrator or by the accounts' own
  duel/accept policies.
- **In-container isolation (processes):** one core process drives one engine
  child process (UCI) and extension child processes (JSON-RPC over stdio).
  Thinking stays serial per account; engines/extensions can crash and restart
  without taking down the match framework.
- **Config-driven, unlimited accounts:** `config/accounts.yaml` defines accounts;
  adding one needs no code. Engines and extensions are declared separately and
  referenced by id. Switching an engine takes effect on the next game. All files
  under `config/` are **generic placeholders** — token values never appear, only
  path references. Operators copy them and fill in real accounts/engines; point
  the orchestrator at the filled copy via `--config <path>`.
- **License safety (Apache-2.0):** GPL-family engines are used only as isolated
  UCI child processes and are never linked into the Apache-2.0 core.

## Layout

```
crates/orchestrator/   # host orchestrator (Docker lifecycle, coordination)
crates/core/           # per-account core binary (inside each container)
crates/ext-adapter/    # extension-side SDK (Rust + Python)
crates/gui/            # reserved for the deferred Tauri GUI (P4)
config/                # generic placeholder configs (accounts/engines/examples)
extensions/            # user extensions (collector, push_kaggle, duel, ...)
docker/                # Dockerfile + compose for account containers
```

## Versioning & releases

Semantic Versioning (SemVer 2.0.0). Every feature/fix/refactor gets a
Conventional Commit, a `vX.Y.Z` tag, and a release whose title equals the tag.
Fetch before changes, push promptly after. See
[`.codebuddy/rules/versioning-and-release.md`](./.codebuddy/rules/versioning-and-release.md).

## Credentials

Tokens are never tracked. They are mounted read-only at runtime and referenced
by path in configuration. See
[`.codebuddy/rules/credential-security.md`](./.codebuddy/rules/credential-security.md).

## Terms of service

Use of this platform is subject to the terms of service of the services it
connects to. **Please refer to the official terms of service** of the relevant
service provider for the authoritative rules and requirements. This project
does not replace or override those terms.

## Contributing

See [CONTRIBUTING.md](./CONTRIBUTING.md) (中文:
[CONTRIBUTING.zh.md](./CONTRIBUTING.zh.md)) for the development workflow and
commit convention. By participating you agree to the
[Code of Conduct](./CODE_OF_CONDUCT.md); report vulnerabilities privately as
described in [SECURITY.md](./SECURITY.md).

## License

Apache-2.0. See [LICENSE](./LICENSE) and [NOTICE](./NOTICE).
