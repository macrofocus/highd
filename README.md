# High-D examples

Examples of the [High-D](https://www.high-d.com) library of Macrofocus, for each language and user interface toolkit:
interactive parallel coordinates and scatter plots in your own applications, on the desktop, on Android and in the
browser.

This repository holds the code of the examples, not that of the library, which is a commercial product. The library
comes from the Maven repository of Macrofocus, `https://maven.macrofocus.com/releases`, and for JavaScript and TypeScript
from npm, as [`@macrofocus/highd`](https://www.npmjs.com/package/@macrofocus/highd): the examples already name them.

## The examples

Each folder is a complete project of its own: copy it to start yours.

| Language | Toolkit | Example | Library | Run |
|---|---|---|---|---|
| Java | Swing | [java/swing](java/swing) | `io.highd:highd-swing` | `./gradlew run` |
| Java | JavaFX | [java/javafx](java/javafx) | `io.highd:highd-javafx` | `./gradlew run` |
| Kotlin | Swing | [kotlin/swing](kotlin/swing) | `io.highd:highd-swing` | `./gradlew run` |
| Kotlin | Compose for Desktop | [kotlin/compose](kotlin/compose) | `io.highd:highd` | `./gradlew run` |
| Kotlin | Android (Jetpack Compose) | [kotlin/android](kotlin/android) | `io.highd:highd` | `./gradlew installDebug` |
| Kotlin | Compose in the browser (Kotlin/Wasm) | [kotlin/wasm](kotlin/wasm) | `io.highd:highd` | `./gradlew wasmJsBrowserDevelopmentRun` |
| Kotlin | React (Kotlin/JS) | [kotlin/react](kotlin/react) | `io.highd:highd` | `./gradlew jsBrowserDevelopmentRun` |
| JavaScript | A plain HTML page | [javascript/html5](javascript/html5) | `@macrofocus/highd` | `npx serve .` |
| JavaScript | React | [javascript/react](javascript/react) | `@macrofocus/highd` | `npm install && npm run dev` |

They all show the same data: the 2000 largest public companies, in a scatter plot above parallel coordinates. The two
views are linked: the row under the mouse, the selection, the rows filtered out by dragging the ends of an axis and the
colors show in both. A few controls change the color and the columns of the scatter plot. `kotlin/compose` also has
`Factory.kt`, which makes the other views of the library: the heat map, the matrices, the clustering and the
multidimensional scaling.

To run one:

```
git clone https://github.com/macrofocus/highd.git
cd highd/java/swing
./gradlew run
```

A JDK 25 runs all those of Gradle (`./gradlew`), and Node.js 24 those of npm. The README of each example says
what it needs.

## Versions

The examples are updated with each release of High-D: those here use High-D 2027.1.0. The tag `v<version>` has the
examples of an earlier release.

## Documentation

[The developer guide of the libraries](https://www.high-d.com/documentation/libraries/)

## The licence of the library

Without a licence, the library works for evaluation, that is development and internal testing: its views show the mark
_Unlicensed — evaluation_. To develop an application with it, you need High-D Pro. The *App keys* section of
[your account](https://www.high-d.com/account/#app-keys) gives the key to register in your application, on the line that
each example has commented out. For public websites and for software that you sell, ask sales@macrofocus.com.

## The licence of the examples

Copyright 2026 Macrofocus GmbH. The code of the examples is under the [Apache License 2.0](LICENSE): use it in your own
software as you like. This covers neither the High-D library nor the data, `Forbes Global 2000 - 2021.json`, taken from
the Global 2000 list of Forbes.

## Questions and changes

Open an issue for a question or a problem, with an example or with the library. Pull requests are welcome: as this
repository is written from ours at each release, we apply them there, and they appear here with the next release.
