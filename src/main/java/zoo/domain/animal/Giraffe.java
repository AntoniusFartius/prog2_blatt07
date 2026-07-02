package zoo.domain.animal;

public record Giraffe(String name) implements Mammal {
  public Giraffe {
    name = AnimalName.require(name);
  }
}
