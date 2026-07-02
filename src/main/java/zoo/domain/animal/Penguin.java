package zoo.domain.animal;

public record Penguin(String name) implements Bird {
  public Penguin {
    name = AnimalName.require(name);
  }
}
