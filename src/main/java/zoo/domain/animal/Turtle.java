package zoo.domain.animal;

public record Turtle(String name) implements Reptile {
  public Turtle {
    name = AnimalName.require(name);
  }
}
