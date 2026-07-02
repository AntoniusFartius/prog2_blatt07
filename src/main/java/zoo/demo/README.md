# Blatt 07: Zoo

## Kurzüberblick

Diese Variante modelliert einen Zoo mit `sealed interfaces`, `records`, generischen Gehegen, Stream-Abfragen und Logging über `java.util.logging`.

Die Tierklassen liegen im Paket `zoo.domain.animal`. Die Gehege liegen in `zoo.habitat`, die Verwaltung in `zoo.service` und die ausführbare Demo in `zoo.demo`.

## Reflexion

### 1. Generics

- Generics sorgen dafür, dass ein Gehege nur Tiere des passenden Typs aufnehmen kann.
- `Enclosure<T extends Animal>` verhindert Gehege für fachlich falsche Typen wie `String` oder `Integer`.
- Ein `Terrarium<Snake>` akzeptiert zum Beispiel eine `Snake`, aber keinen `Trout`.
- Das `CatHouse` ist als `Enclosure<Tiger>` umgesetzt und erlaubt dadurch nur Tiger.
- Dadurch werden falsche Kombinationen schon beim Kompilieren sichtbar und nicht erst zur Laufzeit.

### 2. Logging

- Logging ist flexibler als `IO.println`, weil Meldungen nach Leveln gefiltert werden können.
- Außerdem kann die Ausgabe zentral umgestellt werden, z.B. auf Konsole, Datei oder ein anderes Ziel.
- `INFO` nutze ich für normale Methodenaufrufe und wichtige Aktionen der Zoo-Verwaltung.
- `WARNING` nutze ich, wenn eine Aktion fachlich nicht ausgeführt werden kann, z.B. weil ein Tier oder Gehege fehlt.
- `SEVERE` ist für echte Inkonsistenzen gedacht, etwa wenn ein gefundenes Tier nicht entfernt werden kann.

### 3. Streams

- Streams sind hilfreich, wenn Daten aus allen Gehegen gemeinsam verarbeitet werden.
- Mit `flatMap` entsteht aus mehreren Bewohnerlisten eine gemeinsame Tierliste.
- `filter` macht Abfragen wie „alle Säugetiere“ oder frei übergebene Prädikate kompakt.
- `groupingBy` und `counting` vereinfachen die Zählung nach konkreten Tierklassen.
- Zu lange Pipelines werden schnell schwer lesbar; deshalb sind Hilfsmethoden wie `animalsSnapshot()` und `categoryOf(...)` sinnvoll.

## Ausführen

```bash
./gradlew run
```

Alternativ ohne Gradle:

```bash
javac --release 17 -d out $(find src/main/java -name "*.java")
java -cp out zoo.demo.DemoMain
```
