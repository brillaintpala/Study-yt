# Study Tube

Android 8+ lecture browser. Search runs through NewPipeExtractor 0.27.1 on the device. No API key, analytics SDK or AI runtime. Queries and requests for thumbnails and playback go to YouTube. Bookmarks and recently opened lessons stay in WebView storage (100 each). Clear app data to erase both.

## Scope

`Gate.java` requires an exact channel display name, a 10-minute minimum, academic subject and lesson cues, and no excluded title phrases. Unknowns are rejected. Names can be imitated, and titles do not establish the actual content. This is a focus aid, not parental controls. YouTube embeds may show advertising or links not screened by the app. There is no Shorts tab, autoplay queue or general trending feed.

The UI uses the [Figma mobile kit](https://www.figma.com/design/jFkJJ3lHsR7itFAEfNULtg/) as a structural reference and the [recreated kit](https://www.figma.com/design/dLiMU6S9YZGqbNDQ8Sgs8W/) white thumbnail surface and rounded corners. No exported kit assets.

## Build

Use JDK 17, Gradle 8.11.1 and Android SDK 35. Run `gradle assembleRelease`. This preview uses the build machine's debug certificate; uninstall before installing a differently signed build. Configure a persistent private signing key before distributing updates. Code licensed GPL-3.0-or-later; see LICENSE and [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor/tree/v0.27.1).
