package zoo.habitat;

import zoo.domain.animal.Mammal;

public final class MammalHouse<T extends Mammal> extends Enclosure<T> {
  public MammalHouse(String name) {
    super(name);
  }
}
