---
"hiddenlayer-sdk-java-ledger": patch
---

`client.oauth2().token(...)` returns an access token whatever credentials the client was built with

- fixed: `client.oauth2().token(...)` no longer sends the client's own token. On a client built with a client ID and secret, or with a token, it used to fail with 401 `invalid_client`, the README's example included.
