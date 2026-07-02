package zoo.domain.animal;

public record Lion(String name) implements Cat {
  public Lion {
    name = AnimalName.require(name);
  }
}
