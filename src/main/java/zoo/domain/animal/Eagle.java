package zoo.domain.animal;

public record Eagle(String name) implements Bird {
  public Eagle {
    name = AnimalName.require(name);
  }
}
