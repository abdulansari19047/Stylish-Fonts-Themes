# Stylish Fonts & Themes — Phase 1

Original Android app (Kotlin native). Phase 1 v2: lavender/purple
design with bottom navigation (Themes / Fonts / Mine / Settings),
30 original keyboard themes with code-drawn previews, 100 fancy text
styles, emoji, symbols, kaomoji, templates (English, Hindi/Hinglish,
German, French), favourites, search, copy/share.

## Build (GitHub Actions)
Upload this project to a GitHub repo, then:
Actions → "Build Stylish Fonts APK" → Run workflow.
Download the `stylish-fonts-themes-apk` artifact and install `app-debug.apk`.

## Toolchain
- AGP 8.13.2, Gradle wrapper 8.14.5, Kotlin 2.2.21, JDK 17
- compileSdk / targetSdk 36, minSdk 26
- No third-party dependencies, no permissions, no ads, no network

## Notes
- applicationId is `com.stylishfonts.themes`. It can be changed before Play
  Store launch; after publishing, changing it means a brand-new app.
- Styles/themes with a crown are Premium placeholders (Phase 4 adds real Premium).
  Tapping them shows a "Premium coming soon" dialog — no payment in Phase 1.
- Next phases: keyboard (IME) with English/German/French/Hindi layouts,
  keyboard themes + photo keyboard, widgets/icons/wallpapers, Premium + ads.
