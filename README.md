# Verba

[Українською](README.uk.md)

A minimalist word game for Android. Guess the hidden English word in six attempts, as many rounds a
day as you like. After every round the game explains the word in simple English, with a Ukrainian
translation if you want it.

- 108,965 words are accepted as guesses; 6,102 words can be hidden, and every one of them is explained
- words of 5, 6, 7 or 8 letters
- hints in every round: the meaning of the word, two to four revealed letters, five wrong letters removed
- the interface is in English and Ukrainian, and a button in the help switches between them
- Android 5.0 and newer, 32-bit and 64-bit processors, phones and tablets
- no ads, no purchases, no data collection, no permissions, not even internet access

<p>
  <img src="docs/board.png" width="24%" alt="A round">
  <img src="docs/meaning.png" width="24%" alt="The meaning of the word">
  <img src="docs/hints.png" width="24%" alt="Hints">
  <img src="docs/stats.png" width="24%" alt="Statistics">
</p>

## Build

Open the folder in Android Studio, or use JDK 17 or 21 and the Android SDK from the command line.
Gradle downloads the NDK and CMake by itself if the SDK licenses are accepted.

```
./gradlew assembleRelease
```

The APK appears in `app/build/outputs/apk/release`. It is signed with the debug key, so set your own
key in `app/build.gradle` before you publish it.

```
./gradlew testDebugUnitTest            # rules, hints, statistics and the word files
./gradlew connectedDebugAndroidTest    # whole rounds and the C++ engine on a connected device
./gradlew lintDebug                    # every warning is an error
```

## How it is made

One module, plain Java, a small search engine in C++ and no libraries. The app consists of small
services that know nothing about each other except what `Services` gives them.

| Package | What it does |
| --- | --- |
| `words` | word files, the dictionary, the glossary, the deck of hidden words |
| `game` | rounds, marks, hints, saving |
| `stats` | results for every word length |
| `settings`, `storage` | the player's choices and the place where everything is kept |
| `motion` | the animation engine: motions, easing, groups of motions |
| `ui` | the only activity and its views, all drawn by the app itself |

The C++ engine in `app/src/main/cpp` searches the word files right in the memory-mapped APK, so a
hundred thousand words take almost no memory and no loading time.

Pictures for app stores, the icon and the header, are in `store`.

## Word files

- `app/src/main/assets/words/N.txt`: accepted words of N letters, one per line
- `app/src/main/assets/glossary/N.tsv`: words that can be hidden, with tabs between the columns:
  word, part of speech, explanation, Ukrainian translation

Lines are sorted by word, and every glossary word must also be in the word list. The unit tests check
all of this, so run them after every change. Corrections of explanations and translations are very
welcome: AI wrote and proofread them, and no person has checked them all yet.

## License

Verba is free software under the [GNU General Public License, version 3](LICENSE).

- The word list comes from [Letterpress](https://github.com/lorenbrichter/Words) by Loren Brichter
  (CC0). Only words of 5 to 8 letters are used, and slurs are left out.
- The typeface is [Fixel](https://github.com/MacPaw/Fixel) by MacPaw
  ([SIL Open Font License 1.1](app/src/main/assets/fonts/OFL.txt)), cut down to the characters the
  game needs.
- The Gradle wrapper is distributed under the Apache License 2.0.

Verba is not connected with The New York Times or its game Wordle.
