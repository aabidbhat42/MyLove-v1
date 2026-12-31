# CI debug signing

Debug APKs built by GitHub Actions must use one persistent debug keystore. The keystore is not in this repository. CI reads it from Actions secrets and deletes the temporary file after the job. If any required secret is missing, the debug APK is not built. The runner's generated debug key is not a fallback.

The release APK stays unsigned. This debug identity is not a Play signing key.

## Why the installed app cannot be updated by a new key

These two debug APKs were signed by different keys:

| Run | Debug certificate SHA-256 |
|---|---|
| [52742779319](https://github.com/aabidbhat42/MyLove-v1/actions/runs/52742779319) | `35eac8f2c46355273a5f8492b8df1d531d24c8df5d0d43a55ae8a8aced7da918` |
| [52920829153](https://github.com/aabidbhat42/MyLove-v1/actions/runs/52920829153) | `8edb0b2a5e968cb9462d6005c81ec31b82bf96c867e4ce40547a40f7c6aa5f87` |

`assembleDebug` on `ubuntu-latest` had no signing config. Android Gradle Plugin created `~/.android/debug.keystore` on that runner, and the runner disk was discarded at the end of the job. The uploaded artifacts are `app-debug` and `app-release-unsigned` only. No keystore is in git history. The Gradle Actions cache does not keep that home-directory keystore.

Those private keys cannot be recovered from the material available here. A new persistent keystore will have a third certificate. Android will reject it as an update to an install signed with either certificate above. The existing install is left in place when that rejection happens.

Do not uninstall the installed app to force a newer APK on. `android:allowBackup` is false, and cycle export is not a full backup of the database, photos, and other private records. Uninstalling would delete that data.

Keep using the currently installed build. Future CI debug APKs are for a new install only after you have decided that the lost data is acceptable. This document does not make that decision.

## Secrets

Create these in repository `aabidbhat42/MyLove-v1`. Do not put the keystore or passwords in git, in a workflow log, in an artifact, or in chat.

| Secret | Value |
|---|---|
| `DEBUG_KEYSTORE_BASE64` | Base64 of the keystore file, one line, no `data:` prefix |
| `DEBUG_KEYSTORE_PASSWORD` | Store password you chose |
| `DEBUG_KEY_ALIAS` | Key alias, for example `mylove-ci-debug` |
| `DEBUG_KEY_PASSWORD` | Key password you chose |
| `DEBUG_CERT_SHA256` | Certificate SHA-256, 64 hex characters, colons optional |

## Create the keystore

Run this on a computer you control, outside the clone. Choose the passwords in the prompts. They are not stored in the shell history by this example.

```bash
mkdir -p "$HOME/private/mylove-keys"
cd "$HOME/private/mylove-keys"
read -rsp "Keystore password: " STORE_PASS
echo
keytool -genkeypair -v \
  -keystore mylove-ci-debug.keystore \
  -alias mylove-ci-debug \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass "$STORE_PASS" \
  -keypass "$STORE_PASS" \
  -dname "CN=MyLove CI Debug, OU=MyLove, O=MyLove, C=US"
```

Copy the SHA-256 from this output and delete the colons:

```bash
keytool -list -v \
  -keystore mylove-ci-debug.keystore \
  -alias mylove-ci-debug \
  -storepass "$STORE_PASS"
```

The published fingerprint is the lowercase hex without colons. Keep `mylove-ci-debug.keystore` in a private backup. GitHub cannot show a secret again. If this file is lost and the secrets are replaced, the next APK will not update installs made with this key either.

## Store the secrets

From a checkout of `rebuild/mylove-v1`, still outside any committed path:

```bash
base64 -w 0 "$HOME/private/mylove-keys/mylove-ci-debug.keystore" > "$HOME/private/mylove-keys/mylove-ci-debug.keystore.b64"
# macOS has no -w: base64 -i "$HOME/private/mylove-keys/mylove-ci-debug.keystore" | tr -d '\n' > "$HOME/private/mylove-keys/mylove-ci-debug.keystore.b64"

gh secret set DEBUG_KEYSTORE_BASE64 < "$HOME/private/mylove-keys/mylove-ci-debug.keystore.b64"
gh secret set DEBUG_KEYSTORE_PASSWORD --body "$STORE_PASS"
gh secret set DEBUG_KEY_ALIAS --body "mylove-ci-debug"
gh secret set DEBUG_KEY_PASSWORD --body "$STORE_PASS"
gh secret set DEBUG_CERT_SHA256 --body "the64hexcharacterswithnocolons"

rm -f "$HOME/private/mylove-keys/mylove-ci-debug.keystore.b64"
unset STORE_PASS
```

Confirm the names exist without printing values:

```bash
gh secret list
```

## What CI checks

After the secrets exist, re-run the workflow. The log prints `Debug certificate SHA-256:` and `Debug certificate matches the configured CI identity.` The printed fingerprint is public. The release step must still print `SIGNED=no`.

Until the five secrets exist, the job runs unit tests and lint, then stops at `Prepare CI debug keystore`. It does not upload a debug APK from that failed job.
