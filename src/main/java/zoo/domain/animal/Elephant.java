package zoo.domain.animal;

public record Elephant(String name) implements Mammal {
  public Elephant {
    name = AnimalName.require(name);
  }
}
