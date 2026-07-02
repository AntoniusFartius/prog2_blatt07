# Zoo-Verwaltung – Blatt 07

## Projektidee

Das Projekt setzt die Aufgabenstellung als kleines Verwaltungssystem für Zoo-Gehege um. Im Mittelpunkt stehen eine fest begrenzte Tierhierarchie, typsichere Gehege, Auswertungen über Streams und nachvollziehbare Log-Ausgaben.

Die Quelltexte sind bewusst in vier Bereiche getrennt:

- `zoo.domain.animal`: Tiermodell mit `sealed interfaces` und `records`
- `zoo.habitat`: generische und spezialisierte Gehegetypen
- `zoo.service`: zentrale Zoo-Verwaltung
- `zoo.demo`: Beispielprogramm mit Logger-Konfiguration

## Entwurfsentscheidungen

Die Tierarten werden über `sealed interfaces` eingeschränkt. Dadurch ist im Code sichtbar, welche konkreten Records zur Modellhierarchie gehören dürfen. Jedes Tier besitzt einen Namen und wird als unveränderliches `record` modelliert.

Gehege sind generisch aufgebaut. Die Basisklasse `Enclosure<T extends Animal>` erlaubt nur Tierobjekte und keine fachfremden Typen. Spezialklassen wie `Aquarium<T extends Fish>` oder `Terrarium<T extends Reptile>` schränken den erlaubten Tierbereich weiter ein. Das `CatHouse` ist in dieser Variante auf `Tiger` festgelegt.

Als interne Sammlung der Bewohner wird ein `LinkedHashSet` verwendet. Ein Tier kann dadurch nicht doppelt im selben Gehege gespeichert werden. Gleichzeitig bleibt die Reihenfolge der eingefügten Tiere erhalten, was die Demo-Ausgaben leichter nachvollziehbar macht.

## Reflexion

### Generics

Generics verhindern in dieser Lösung vor allem fachlich falsche Kombinationen. Ein `Terrarium<Snake>` kann keine Forelle aufnehmen, ein `Aquarium<Trout>` keine Schlange und das `CatHouse` keine beliebige Katze, sondern nur `Tiger`. Solche Fehler werden bereits vom Compiler erkannt. Außerdem muss die Zoo-Verwaltung beim Arbeiten mit Gehegen und Tieren deutlich weniger casten.

### Logging

Statt einfacher Konsolenausgaben verwendet die Klasse `Zoo` einen Logger aus `java.util.logging`. Das ist sinnvoll, weil Meldungen nach Wichtigkeit getrennt werden können. Normale Methodenaufrufe und erfolgreiche Aktionen werden mit `INFO` bzw. `FINE` dokumentiert. Wenn ein Tier oder Gehege nicht gefunden wird, ist `WARNING` passend. `SEVERE` ist für widersprüchliche Zustände vorgesehen, etwa wenn ein Tier laut Suche vorhanden ist, aber nicht korrekt entfernt werden kann.

Die Demo zeigt außerdem, dass nicht nur der Logger selbst, sondern auch der zugehörige Handler auf das gewünschte Level gesetzt werden muss. Erst dann erscheinen z.B. auch `FINE`-Meldungen auf der Konsole.

### Streams

Streams werden vor allem dort eingesetzt, wo Daten aus mehreren Gehegen zusammengeführt oder gefiltert werden. `flatMap` ist dafür nützlich, aus mehreren Bewohnerlisten eine gemeinsame Tierliste zu erzeugen. Mit `filter` lassen sich Säugetiere oder beliebige Prädikate kompakt abfragen. Für Statistiken wie die Anzahl pro Tierklasse ist `Collectors.groupingBy(..., counting())` kürzer und klarer als mehrere verschachtelte Schleifen.

Unübersichtlich werden Streams dann, wenn zu viele Bedingungen und Umwandlungen in einer einzigen Pipeline stehen. Deshalb wurden kleinere Hilfsmethoden ausgelagert, z.B. für Momentaufnahmen der Tiere oder für die Bestimmung der Tierkategorie.

## Starten

Mit Gradle:

```bash
./gradlew run
```

Ohne Gradle, direkt mit Java 17:

```bash
javac --release 17 -d out $(find src/main/java -name "*.java")
java -cp out zoo.demo.DemoMain
```
