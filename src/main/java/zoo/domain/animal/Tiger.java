package zoo.domain.animal;

public record Tiger(String name) implements Cat {
  public Tiger {
    name = AnimalName.require(name);
  }
}
