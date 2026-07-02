package zoo.domain.animal;

public record Snake(String name) implements Reptile {
  public Snake {
    name = AnimalName.require(name);
  }
}
