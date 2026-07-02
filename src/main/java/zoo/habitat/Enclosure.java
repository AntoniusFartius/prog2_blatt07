package zoo.habitat;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import zoo.domain.animal.Animal;

/**
 * Ein generisches Gehege. Der Bound verhindert, dass Gehege für Nicht-Tiere angelegt werden können.
 */
public class Enclosure<T extends Animal> {
  private final String name;
  private final Set<T> residents;

  public Enclosure(String name) {
    this.name = requireName(name);
    this.residents = new LinkedHashSet<>();
  }

  public String getName() {
    return name;
  }

  public boolean add(T animal) {
    return residents.add(Objects.requireNonNull(animal, "animal must not be null"));
  }

  public boolean remove(T animal) {
    return residents.remove(Objects.requireNonNull(animal, "animal must not be null"));
  }

  public List<T> getInhabitants() {
    return List.copyOf(residents);
  }

  public int size() {
    return residents.size();
  }

  public boolean containsAnimal(Animal animal) {
    return residents.contains(Objects.requireNonNull(animal, "animal must not be null"));
  }

  public boolean removeKnownAnimal(Animal animal) {
    return residents.remove(Objects.requireNonNull(animal, "animal must not be null"));
  }

  @Override
  public String toString() {
    return "%s[%s, residents=%d]".formatted(getClass().getSimpleName(), name, size());
  }

  private static String requireName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("enclosure name must not be blank");
    }
    return name.strip();
  }
}
