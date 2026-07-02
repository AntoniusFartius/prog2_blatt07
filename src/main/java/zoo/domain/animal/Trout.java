package zoo.domain.animal;

public record Trout(String name) implements Fish {
  public Trout {
    name = AnimalName.require(name);
  }
}
