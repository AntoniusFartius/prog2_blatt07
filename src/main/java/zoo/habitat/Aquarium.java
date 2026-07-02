package zoo.habitat;

import zoo.domain.animal.Fish;

public final class Aquarium<T extends Fish> extends Enclosure<T> {
  public Aquarium(String name) {
    super(name);
  }
}
