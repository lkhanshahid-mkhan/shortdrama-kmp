# ShortDrama (KMP) - Laiba's own short-drama app

An original short-drama streaming app built with Kotlin Multiplatform + Compose Multiplatform.
Same *feature set* as modern short-drama apps (vertical player, episodes, coins, VIP, rewards),
with original name, branding, placeholder design and sample content.
APIs and final design will be replaced with Laiba's own later - the UI talks only to the
`ContentDataSource` interface and `AppStore`, so swapping data/design does not change screen logic.

## Content right now (important)
The player currently plays a built-in **Sample Catalog** (`SampleContentDataSource`):
6 sample series x 12 episodes, posters drawn in Compose, videos = public sample streams
(Google sample bucket MP4s + Mux test HLS). This is only placeholder content for development.

Later, when Laiba connects her AI content pipeline / own backend, a remote
`ContentDataSource` implementation will return the same `Series` / `Episode` models
from her APIs (title, poster, HLS URL, coin price, free-episode count) and the sample
source is deleted. Nothing in the UI needs to change.

## What is real vs simulated in v0.1
- Real: navigation, home shelves/search/tabs, series detail + episode grid, vertical
  player (Android: Media3 ExoPlayer; iOS: AVPlayer), follow/history/progress state,
  coin unlock logic (bonus coins spent first), rewards check-in/tasks, downloads list.
- Simulated locally (server/store in production): coin purchases, VIP subscription,
  rewarded ads, sign-in. These sit behind the same functions that will call the real
  Play Billing / StoreKit / ad SDKs and server ledger later.

## Structure
- `composeApp/src/commonMain` - shared UI, models (`core`), sample data (`data`),
  design system (`design`), screens (`ui`), player contract (`player`)
- `androidMain` - MainActivity + ExoPlayer actual
- `iosMain` - MainViewController + AVPlayer actual (builds only on a Mac with Xcode)

## Build (Android)
    JAVA_HOME=<jdk17> GRADLE_USER_HOME=<gradle-home> GRADLE_OPTS="-Djava.net.preferIPv4Stack=true" \
    gradle :composeApp:assembleDebug

## iOS
Open the generated framework in an Xcode project on a Mac. iOS cannot be compiled on Linux.
