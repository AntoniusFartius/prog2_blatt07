package zoo.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import zoo.domain.animal.Animal;
import zoo.domain.animal.Bird;
import zoo.domain.animal.Fish;
import zoo.domain.animal.Mammal;
import zoo.domain.animal.Reptile;
import zoo.habitat.Enclosure;

public class Zoo {
  private static final Logger LOG = Logger.getLogger(Zoo.class.getName());

  private final List<Enclosure<? extends Animal>> managedEnclosures = new ArrayList<>();

  public boolean addEnclosure(Enclosure<? extends Animal> enclosure) {
    LOG.info(() -> "addEnclosure: " + readableName(enclosure));
    Objects.requireNonNull(enclosure, "enclosure must not be null");

    if (hasEnclosureNamed(enclosure.getName())) {
      LOG.warning(() -> "Gehegename ist bereits vergeben: " + enclosure.getName());
      return false;
    }

    boolean changed = managedEnclosures.add(enclosure);
    logState(Level.FINE, "nach addEnclosure");
    checkForDuplicateAnimals();
    return changed;
  }

  public List<Enclosure<? extends Animal>> getEnclosures() {
    LOG.info("getEnclosures");
    List<Enclosure<? extends Animal>> copy = List.copyOf(managedEnclosures);
    logState(Level.FINE, "nach getEnclosures");
    return copy;
  }

  public Enclosure<? extends Animal> findEnclosureByName(String name) {
    LOG.info(() -> "findEnclosureByName: " + name);
    Objects.requireNonNull(name, "name must not be null");

    Enclosure<? extends Animal> found =
        managedEnclosures.stream()
            .filter(enclosure -> enclosure.getName().equals(name))
            .findFirst()
            .orElse(null);

    if (found == null) {
      LOG.warning(() -> "Kein Gehege gefunden: " + name);
    } else {
      logState(Level.FINE, "nach findEnclosureByName");
    }
    return found;
  }

  public List<Animal> getAllAnimals() {
    LOG.info("getAllAnimals");
    List<Animal> animals = animalsSnapshot();
    logState(Level.FINE, "nach getAllAnimals");
    return animals;
  }

  public List<Mammal> getAllMammals() {
    LOG.info("getAllMammals");
    List<Mammal> mammals =
        animalsSnapshot().stream()
            .filter(Mammal.class::isInstance)
            .map(Mammal.class::cast)
            .toList();
    logState(Level.FINE, "nach getAllMammals");
    return mammals;
  }

  public List<Animal> getAnimalsByPredicate(Predicate<Animal> predicate) {
    LOG.info(() -> "getAnimalsByPredicate: " + predicate);
    Objects.requireNonNull(predicate, "predicate must not be null");

    List<Animal> matches = animalsSnapshot().stream().filter(predicate).toList();
    logState(Level.FINE, "nach getAnimalsByPredicate");
    return matches;
  }

  public Map<Class<? extends Animal>, Long> countAnimalsByType() {
    LOG.info("countAnimalsByType");
    Map<Class<? extends Animal>, Long> counts =
        animalsSnapshot().stream()
            .collect(
                Collectors.groupingBy(
                    animal -> animal.getClass().asSubclass(Animal.class),
                    LinkedHashMap::new,
                    Collectors.counting()));
    logState(Level.FINE, "nach countAnimalsByType");
    return counts;
  }

  public List<Enclosure<? extends Animal>> getOvercrowdedEnclosures(int maxAnimals) {
    LOG.info(() -> "getOvercrowdedEnclosures: maxAnimals=" + maxAnimals);
    if (maxAnimals < 0) {
      LOG.severe(() -> "Ungültiger Grenzwert für Überfüllung: " + maxAnimals);
      throw new IllegalArgumentException("maxAnimals must not be negative");
    }

    List<Enclosure<? extends Animal>> result =
        managedEnclosures.stream().filter(enclosure -> enclosure.size() > maxAnimals).toList();
    logState(Level.FINE, "nach getOvercrowdedEnclosures");
    return result;
  }

  public String summary() {
    LOG.info("summary");
    String text = createSummary();
    LOG.fine(() -> "summary: " + text);
    return text;
  }

  public <T extends Animal> boolean admitAnimal(Enclosure<T> enclosure, T animal) {
    LOG.info(
        () -> "admitAnimal: enclosure=%s, animal=%s".formatted(readableName(enclosure), animal));
    Objects.requireNonNull(enclosure, "enclosure must not be null");
    Objects.requireNonNull(animal, "animal must not be null");

    if (!managedEnclosures.contains(enclosure)) {
      LOG.warning(() -> "Aufnahme abgelehnt, Gehege wird nicht verwaltet: " + enclosure.getName());
      return false;
    }
    if (findAnimalLocation(animal) != null) {
      LOG.warning(() -> "Aufnahme abgelehnt, Tier ist bereits im Zoo: " + animal.name());
      return false;
    }

    boolean added = enclosure.add(animal);
    if (!added) {
      LOG.warning(() -> "Tier konnte nicht eingefügt werden: " + animal.name());
      return false;
    }

    logState(Level.FINE, "nach admitAnimal");
    checkForDuplicateAnimals();
    return true;
  }

  public boolean releaseAnimal(Animal animal) {
    LOG.info(() -> "releaseAnimal: " + animal);
    Objects.requireNonNull(animal, "animal must not be null");

    Enclosure<? extends Animal> source = findAnimalLocation(animal);
    if (source == null) {
      LOG.warning(() -> "Abgabe nicht möglich, Tier nicht gefunden: " + animal.name());
      return false;
    }

    if (!source.removeKnownAnimal(animal)) {
      LOG.severe(
          () -> "Inkonsistenz: gefundenes Tier konnte nicht entfernt werden: " + animal.name());
      return false;
    }

    logState(Level.FINE, "nach releaseAnimal");
    checkForDuplicateAnimals();
    return true;
  }

  public <T extends Animal> boolean moveAnimal(T animal, Enclosure<T> target) {
    LOG.info(() -> "moveAnimal: animal=%s, target=%s".formatted(animal, readableName(target)));
    Objects.requireNonNull(animal, "animal must not be null");
    Objects.requireNonNull(target, "target must not be null");

    if (!managedEnclosures.contains(target)) {
      LOG.warning(() -> "Umsetzen abgelehnt, Zielgehege wird nicht verwaltet: " + target.getName());
      return false;
    }

    Enclosure<? extends Animal> source = findAnimalLocation(animal);
    if (source == null) {
      LOG.warning(() -> "Umsetzen abgelehnt, Tier nicht gefunden: " + animal.name());
      return false;
    }
    if (source == target) {
      LOG.warning(() -> "Umsetzen abgelehnt, Tier ist bereits im Zielgehege: " + animal.name());
      return false;
    }

    if (!source.removeKnownAnimal(animal)) {
      LOG.severe(
          () ->
              "Inkonsistenz: Tier konnte vor dem Umsetzen nicht entfernt werden: " + animal.name());
      return false;
    }

    if (!target.add(animal)) {
      LOG.severe(
          () -> "Inkonsistenz: Tier konnte im Zielgehege nicht eingefügt werden: " + animal.name());
      source.removeKnownAnimal(animal);
      return false;
    }

    logState(Level.FINE, "nach moveAnimal");
    checkForDuplicateAnimals();
    return true;
  }

  private boolean hasEnclosureNamed(String name) {
    return managedEnclosures.stream().anyMatch(enclosure -> enclosure.getName().equals(name));
  }

  private Enclosure<? extends Animal> findAnimalLocation(Animal animal) {
    return managedEnclosures.stream()
        .filter(enclosure -> enclosure.containsAnimal(animal))
        .findFirst()
        .orElse(null);
  }

  private List<Animal> animalsSnapshot() {
    return managedEnclosures.stream()
        .flatMap(enclosure -> enclosure.getInhabitants().stream())
        .map(Animal.class::cast)
        .toList();
  }

  private String createSummary() {
    List<Animal> animals = animalsSnapshot();
    String categories =
        animals.stream()
            .collect(
                Collectors.groupingBy(this::categoryOf, LinkedHashMap::new, Collectors.counting()))
            .entrySet()
            .stream()
            .sorted(Comparator.comparing(Map.Entry::getKey))
            .map(entry -> "%d %s".formatted(entry.getValue(), entry.getKey()))
            .collect(Collectors.joining(", "));

    if (categories.isBlank()) {
      categories = "keine Tiere";
    }

    return "Zoo mit %d Gehegen und %d Tieren: %s"
        .formatted(managedEnclosures.size(), animals.size(), categories);
  }

  private String categoryOf(Animal animal) {
    if (animal instanceof Mammal) {
      return "Mammals";
    }
    if (animal instanceof Bird) {
      return "Birds";
    }
    if (animal instanceof Fish) {
      return "Fish";
    }
    if (animal instanceof Reptile) {
      return "Reptiles";
    }
    return "Animals";
  }

  private void checkForDuplicateAnimals() {
    animalsSnapshot().stream()
        .collect(Collectors.groupingBy(animal -> animal, LinkedHashMap::new, Collectors.counting()))
        .entrySet()
        .stream()
        .filter(entry -> entry.getValue() > 1)
        .findAny()
        .ifPresent(
            entry ->
                LOG.severe(() -> "Inkonsistenz: Tier mehrfach im Zoo: " + entry.getKey().name()));
  }

  private void logState(Level level, String label) {
    LOG.log(level, () -> label + " -> " + createSummary());
  }

  private static String readableName(Enclosure<? extends Animal> enclosure) {
    return enclosure == null ? "null" : enclosure.getName();
  }
}
