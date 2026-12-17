<p align="center">
  <img src="docs/images/icon.png" width="84" alt="">
</p>

<h1 align="center">Wardrobe</h1>

<p align="center">Photograph your clothes, tag them with AI, find them in your own words, and see outfits on a model.</p>

<p align="center">
  English · <a href="README.zh-CN.md">简体中文</a>
</p>

<p align="center">
  <a href="https://nix18.github.io/wardrobe-website/download/?lang=en"><img src="https://img.shields.io/github/v/release/nix18/wardrobe-website?label=Download&color=B85D6F" alt="Download"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/license-GPL--3.0-6B5E53" alt="GPL-3.0">
</p>

<p align="center">
  <a href="https://nix18.github.io/wardrobe-website/?lang=en">Website</a> ·
  <a href="https://nix18.github.io/wardrobe-website/changelog/?lang=en">Changelog</a> ·
  <a href="docs/architecture.md">Architecture (Chinese)</a>
</p>

![Wardrobe, garment details, AI try-on, search, and profile](docs/images/en/banner.png)

Wardrobe follows your phone’s language by default. In the app, open **Profile → Language** to choose English, Simplified Chinese, Traditional Chinese, French, Portuguese, Spanish, German, or Japanese. Select **Follow system** to use your phone’s language again. English is the fallback.

## Organize

Take a photo or import one from your gallery. A multimodal model identifies categories, colors, seasons, materials, and styles and writes a short description. A garment can belong to more than one category, and you can add your own categories, styles, and storage locations. Bulk recognition runs in the background and supports retrying individual failures.

## Find

Search for “a coat for commuting in winter.” The app turns your wording into filters such as season and occasion and ranks results with a local vector index. Tag and keyword search also work offline. Before buying something new, take a photo to find similar items and ask AI to compare them individually.

## Try on

Choose a model and garments to generate front, side, and back views. The model’s reference views are generated together to keep the person consistent. Each try-on view is created directly from its reference to limit artifacts from repeated edits.

![Garments and a model produce front, side, and back try-on views](docs/images/en/tryon.png)

- **AI Outfit Stylist**: Describe an occasion, weather, or mood so AI curates 2–3 cohesive outfit combinations from your closet; freely check or uncheck pieces in any look (or pin a centerpiece) and send your chosen combo straight to AI Try-On.
- Layer up to eight garments, selecting inner layers first.
- Choose one of six model presets or use your own photo. The app can suggest measurements using Chinese standard sizing.
- Select one of 11 built-in poses or create one from a photo. Try-on uses its gestures and perspective as references.
- Use one of four studio backgrounds or extract an empty scene from a photo. Background and outfit are generated together.
- A head-and-shoulders reference helps preserve facial detail and likeness.
- Choose makeup, retouching, expressions, and visual style, or override them for a single try-on.
- Generation continues in the background when you leave the screen.

## Sync

Sync through Google Drive, WebDAV (Nutstore, Nextcloud, or Synology), or FTP/FTPS. Automatic sync uploads changes in the background and pulls updates on launch. You can also export a ZIP backup. API keys stay on your device and must be re-entered on a new phone.

## Interface

![Sidebar, add garment, dark mode, and dynamic colors](docs/images/en/more.png)

The v2.1 interface pairs warm cotton watercolor paper backgrounds with breeze-swaying garment cards, four handcrafted collage album card styles, dusty rose (`#B85D6F`) accents, a proactive non-intrusive studio cat companion (“Rongrong”), breeze page-turn transitions, a Silk-Ribbon & Brass-Loupe image duplicate stage, an AI Outfit Stylist + 3D-flipping OOTD Card Spread (with per-garment selection for AI Try-On), and a 30-second visual AI setup guide. It supports boudoir-lamp dark mode, wallpaper colors, and Android 13 themed icons.

## AI providers

| Task | Supported providers and APIs |
| --- | --- |
| Tagging, duplicate checks, and query interpretation | OpenAI Chat Completions, Responses, and Anthropic Messages. Presets include OpenAI, Claude, Gemini, DeepSeek, Qwen, Zhipu, Doubao, Kimi, SiliconFlow, OpenRouter, and Ollama. |
| Model images and try-on | Doubao Seedream, Qwen Image, Wanxiang, Gemini (Nano Banana), OpenAI gpt-image, and providers that return images through Chat Completions. |

Assign providers to individual tasks, configure concurrency and retries per provider, and edit model-family prompt templates in the app.

## Privacy

- Wardrobe has no app backend. Photos go to your configured AI provider only when you use AI features.
- The app asks you to accept the [privacy policy](app/src/main/res/raw/privacy_policy.txt) on first launch and asks separately before sending photos of people for AI processing. You can withdraw consent in About.
- AI-generated images display a label. Saved or shared images also include a visible label and embedded XMP metadata under GB 45438-2025.

## Development

Use JDK 21 and Android SDK 37.

```bash
./gradlew :app:assemblePreview
./gradlew :app:assembleDebug
./gradlew :core:model:test :core:ai:test :core:vector:test :core:domain:test :core:sync:test
./gradlew :app:testDebugUnitTest
./gradlew :app:testDebugUnitTest -Pscreenshots  # app/build/screens/
```

| Module | Contents |
| --- | --- |
| `core/model` | Garments, tags, categories, body profiles, AI and sync settings |
| `core/ai` | Chat and image APIs, prompts, provider presets |
| `core/vector` | Offline hash vectors and cosine indexing |
| `core/domain` | Size suggestions, duplicate checks, ranking, image cleanup, model sheet slicing |
| `core/sync` | Google Drive, WebDAV, and FTP storage and merging |
| `app` | Compose, Room, DataStore, WorkManager, Hilt |

The core modules run their tests on the JVM. CI builds Debug and Preview APKs. Both use `app/debug.keystore` and share the same application ID so they can replace one another. The version code is the Git commit count. The local version name is `0.2.<commit count>`, and releases take their name from the tag.

### Releases

The release application ID is `io.github.nix18.wardrobe`. Release builds use R8 and the release key. APKs include both v1 and v2 signatures for installer compatibility.

1. Set `RELEASE_KEYSTORE_BASE64` and `RELEASE_KEYSTORE_PASSWORD` in repository secrets. The default alias is `wardrobe`; set `RELEASE_KEY_ALIAS` to override it. Keep a separate copy of the signing key to update existing installs.
2. CI builds, tests, and generates screenshots. To check R8 manually, run CI with `release_check`.
3. Write `docs/releases/v1.2.3.md` and push the `v1.2.3` tag. The release workflow builds, verifies signatures, runs a smoke test, and attaches the R8 mapping.
4. Publish the APK through the public [website repository](https://github.com/nix18/wardrobe-website) using its release command with `--source-repo`. See the [release guide in Chinese](docs/releasing.md).

For a local release build, set `RELEASE_STORE_FILE` and `RELEASE_STORE_PASSWORD`, with optional `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD`, then run `./gradlew :app:assembleRelease -PappVersion=1.2.3`. Without release credentials the APK uses the debug key for local testing.

### Google Drive

Enable the Drive API in [Google Cloud Console](https://console.cloud.google.com/), use an external OAuth consent screen, and add the `https://www.googleapis.com/auth/drive.appdata` scope. Add your account as a test user while the app is in testing.

Create an Android OAuth client for each package and signing certificate:

- Debug and Preview: `io.github.nix18.wardrobe.debug`, SHA-1 `94:B8:C6:1D:57:6C:0F:FA:37:C7:C9:B4:0E:97:D3:68:3D:F1:7C:90`
- Release: `io.github.nix18.wardrobe`. Read the SHA-1 with `keytool -list -v -keystore <release-keystore> -storetype PKCS12`.

The app shows the active package name and SHA-1 if Google sign-in is unconfigured. On devices without Google Play Services, use WebDAV or FTP.

## License

[GPL-3.0](LICENSE). See About › Open source licenses for third-party components.

For item recognition, layering, and view coordinates, see [Garment pieces and layers (Chinese)](docs/garment-parts.md).
