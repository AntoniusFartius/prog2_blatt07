package zoo.habitat;

import zoo.domain.animal.Tiger;

/** Spezialgehege für genau eine konkrete Katzenart: Tiger. */
public final class CatHouse extends Enclosure<Tiger> {
  public CatHouse(String name) {
    super(name);
  }
}
