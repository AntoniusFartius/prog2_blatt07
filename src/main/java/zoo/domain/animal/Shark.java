package zoo.domain.animal;

public record Shark(String name) implements Fish {
  public Shark {
    name = AnimalName.require(name);
  }
}
