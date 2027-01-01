# Nova Browser

Nova Browser is an independent Android browser project built with Kotlin and Mozilla GeckoView.

## Current status

The initial development scaffold includes:
- A native Android application module.
- GeckoView as the web rendering engine.
- A basic address/search bar and page display.
- A GitHub Actions workflow that builds a debug APK.

## Build

The project uses JDK 17 and Gradle 8.11.1. Open the repository in Android Studio or run:

```bash
gradle assembleDebug
```

The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Roadmap

- Multi-tab browsing and tab switcher.
- Bookmarks and browsing history.
- Downloads and permissions UI.
- Private browsing.
- Separate, persistent Secret Space profile.
- Settings, themes, and polished animations.
- Investigate GeckoView WebExtension support and compatibility.

## Important notes

Nova is an independent browser project. It is inspired by familiar browser workflows but is not affiliated with Mozilla or Firefox. GeckoView is an engine component; Nova must implement its own browser interface and features. Full Firefox feature parity and support for every Firefox add-on are not promised.

## License

License selection is pending.
