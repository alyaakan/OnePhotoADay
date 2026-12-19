# One Photo a Day (CTIS 487 group project)

Android app in Kotlin. Take one photo per day, add a mood and a note, see your days on a calendar, keep streaks, and earn badges.

## 1. Open and run
1. Unzip and open the `OnePhotoADay` folder in Android Studio (File → Open). Wait for Gradle sync.
2. **Upload the JSON:** open `jsonkeeper/onephoto.json`, copy everything, paste it at https://jsonkeeper.com and press Save. You get a link like `https://jsonkeeper.com/b/ABCD`.
3. Open `app/src/main/java/com/ctis487/onephoto/retrofit/Constants.kt` and replace `b/REPLACE_ME` with your code (for example `b/ABCD`).
4. Run on an emulator or phone (Android 7.0+). The camera works best on a real phone. On the emulator, use Gallery.

## 2. Where each requirement is
| Requirement | Where |
|---|---|
| Multiple resolutions | `mipmap-mdpi … mipmap-xxxhdpi` (icon PNGs), `drawable-mdpi … drawable-xxxhdpi/img_empty.png`, vector icons in `drawable/`, tablet sizes in `values-sw600dp/` (`dimens.xml`, `integers.xml`) |
| Custom app icon | `drawable/ic_launcher_foreground.xml` + `mipmap-anydpi-v26/` (adaptive) + PNGs for older Android; `store/play_store_icon_512.png` for the Play Store |
| Professional UI | Own theme (`values/themes.xml`, `colors.xml`, dark mode in `values-night/`), cards, empty states, animations |
| Material design (2+ views) | MaterialToolbar, ExtendedFloatingActionButton, MaterialCardView, ChipGroup/Chip, TextInputLayout, MaterialButton, LinearProgressIndicator, MaterialAlertDialog, Snackbar |
| Gesture | `DetailActivity.kt`: `GestureDetectorCompat`. Swipe left/right goes to the next/previous day, and double tap marks a favourite |
| View Binding | `viewBinding = true` in `app/build.gradle.kts`; every screen, item and dialog uses `…Binding` |
| RecyclerView with two layouts | `adapter/DayRecyclerViewAdapter.kt`: `getItemViewType` uses `item_day_photo.xml` for days with a photo and `item_day_empty.xml` for days without one. Badges use a linear list and Community uses a grid |
| Room database | `db/PhotoDB.kt`, `EntryDAO`, `BadgeDAO`, `PromptDAO`, `PostDAO`; tables in `model/` |
| Retrofit + JSON | `retrofit/ApiClient.kt`, `PhotoService.kt`, `DataDownloader.kt`, `model/Parent.kt`; JSON in `jsonkeeper/onephoto.json` |
| Worker | `worker/ReminderWorker.kt` + `worker/ReminderScheduler.kt` (daily 8 PM reminder if there is no photo today) |
| Sound file | `res/raw/shutter.wav` (photo saved), `res/raw/badge.wav` (new badge); `util/SoundPlayer.kt` (MediaPlayer) |
| Extra sub-packages | `adapter`, `db`, `model`, `retrofit`, `worker`, `util` |
| External library | **Lottie** (`com.airbnb.android:lottie`): `res/raw/flame.json` (streak card) and `res/raw/celebrate.json` (badge dialog) |
| Testing | `app/src/test/.../StreakHelperTest.kt` (streak logic) and `LiveServiceTest.kt` (checks the jsonkeeper JSON). The device testing report is separate |

## 3. Screens
- **MainActivity**: streak card, month calendar (tap a day to add a photo or open it), button for today's photo, menu with Badges and Community
- **AddEntryActivity**: camera or gallery, photo idea of the day, mood chips, note, Save (plays a sound and checks for new badges)
- **DetailActivity**: photo, mood, note, swipe and double-tap gestures, edit and delete
- **BadgesActivity**: badges from the JSON with progress bars
- **CommunityActivity**: read-only inspiration feed from the JSON (this replaces the friends feature from the proposal)

## 4. Suggested split (4 people)
- A: Room + MainActivity + DayRecyclerViewAdapter (two layouts)
- B: AddEntryActivity + DetailActivity (camera, gesture, sound)
- C: JSON + Retrofit + Badges + Community + Lottie
- D: Worker/notification, icon & multi-resolution, testing report, Play Store steps

Everyone should be able to explain the whole app in the demo.

## 5. Notes
- To test the reminder quickly, temporarily change `REMINDER_HOUR` in `Constants.kt`, or use Android Studio's App Inspection → Background Task Inspector.
- Photos are stored in the app's private storage. Uninstalling the app deletes them.
- `flame.json` and `celebrate.json` are simple hand-made animations. You can swap in any free animation from lottiefiles.com, keeping the same file names.
