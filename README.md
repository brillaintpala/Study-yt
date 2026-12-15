# Study Tube · native Android preview

This is a GPL-3.0-or-later source overlay for [NewPipe 0.29.3](https://github.com/TeamNewPipe/NewPipe/tree/8e15d04efea1285839c9e1f9fcd0792d8476770b). `apply.py` installs the native feed into NewPipe's main activity. It uses NewPipe’s network stack, Coil thumbnails, single-item play queue and native video detail player. The old WebView site and embedded YouTube player are gone. This is an independent derivative, not an official NewPipe or YouTube release.

## Build from source

With JDK 21 and Android SDK installed, from this repository:

```sh
git clone --branch v0.29.3 --depth 1 https://github.com/TeamNewPipe/NewPipe.git upstream
test "$(git -C upstream rev-parse HEAD)" = 8e15d04efea1285839c9e1f9fcd0792d8476770b
python3 apply.py upstream
(cd upstream && ./gradlew :app:assembleRelease -DskipFormatKtlint)
```

Use a fresh upstream tree per build. Output is under `upstream/app/build/outputs/apk/release/`. Test signing only: builds from separate machines may require uninstalling first. App ID `in.studytube.nativeapp` installs separately from the old preview. Uninstalling clears local data.

## Filtering and layout

The feed uses a dark navigation rail and grid on tablets (600 dp and wider), bottom tabs on phones. References: [tablet Figma kit, Home and Navigation rail](https://www.figma.com/design/kxp5kJOyDYm3wZ6htn7Ed9/) and [responsive redesign](https://github.com/simoncheam/youtube-redesign). No Next.js runtime or exported kit assets.

Search tries the original query first, up to three pages per term, then lecture-oriented variants for sparse results. LectureModel is a small hand-weighted linear decision model with hard exclusions, not a trained neural network. It uses subject, exam, lesson, channel, summary and duration features. Unknown instructors are eligible. Only normal videos of at least five minutes qualify. This is a heuristic, not a guarantee: titles can mislead and vocabulary is mainly English. Searches go to YouTube. Saved and opened lists are local (up to 100 each); NewPipe also maintains its own playback data. No general related feed, automatic queue extension, or comments on the video detail screen.

Run the classifier fixtures without Android:

```sh
javac -d /tmp/study-check overlay/LectureModel.java tests/LectureModelTest.java
java -cp /tmp/study-check LectureModelTest
```
