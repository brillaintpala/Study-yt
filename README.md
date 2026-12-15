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

Search sends the typed query to YouTube via NewPipe. It shows regular video results in source order, without a classifier cutoff or channel whitelist. The home feed rotates fixed topic queries. Neither uses saved items or playback history for ranking. More pages load near the end until YouTube stops returning continuations. Duplicate URLs are skipped. Dates marked ≈ are estimates from relative upload times.

### Playback and review

- Tap a video to check its title, description excerpt and duration locally. The hand-weighted classifier has no channel input and cannot verify the actual video. Uncertain results may be blocked. Short clips below one minute fail the local check.
- **Revise** is available on every video. It sends title, description excerpt and duration to NVIDIA's hosted `meta/llama-3.3-70b-instruct` endpoint only after confirmation. Enter your own NVIDIA API key on the device, not in the repository. Availability, pricing and quota are determined by NVIDIA. Key and review verdicts are held in memory, not written to preferences. A failed request does not change the decision. Review is based on metadata, not the full video.
- **Open ▾** selects built-in NewPipe or hands approved URLs to an installed PipePipe, LibreTube or Grayjay app. Seal receives an Android share intent for downloading. Other apps control their own feeds, privacy and playback; the gate applies only inside Study Tube. This is not parental control.
- Saved and opened lists are local (up to 100 each); NewPipe also maintains its own playback data. No general related feed, automatic queue extension or comments on the built-in video detail screen.

Run the classifier fixtures without Android:

```sh
javac -d /tmp/study-check overlay/LectureModel.java tests/LectureModelTest.java
java -cp /tmp/study-check LectureModelTest
```
