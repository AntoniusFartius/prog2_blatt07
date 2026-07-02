# Blatt 07: Zoo


## Struktur

- `zoo.domain.animal`: Tierhierarchie und konkrete Tierarten
- `zoo.habitat`: generische und spezialisierte Gehege
- `zoo.service`: Zoo-Verwaltung
- `zoo.demo`: Beispielprogramm mit Logger-Konfiguration


### Generics

Generics verhindern falsche Tier-Gehege-Kombinationen schon beim Kompilieren. Ein `Aquarium<Trout>` kann keine Schlange aufnehmen, ein `Terrarium<Snake>` keinen Fisch. Das `CatHouse` ist konkret auf `Tiger` beschränkt. Dadurch sind weniger Casts nötig und typische Laufzeitfehler werden vermieden.

### Logging

Logging ist flexibler als `IO.println`, weil Meldungen nach Leveln gefiltert und zentral konfiguriert werden können. `INFO` nutze ich für normale Aufrufe, `FINE` für Zustandsdetails, `WARNING` für nicht gefundene Tiere oder Gehege und `SEVERE` für widersprüchliche Zustände.

### Streams

Streams helfen besonders bei Abfragen über alle Gehege hinweg. Mit `flatMap` werden alle Bewohner zusammengeführt, mit `filter` werden passende Tiere ausgewählt und mit `groupingBy`/`counting` wird nach Tierarten gezählt. Bei längeren Pipelines sind Hilfsmethoden besser lesbar.