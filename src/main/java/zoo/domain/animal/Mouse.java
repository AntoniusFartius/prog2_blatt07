package zoo.domain.animal;

public record Mouse(String name) implements Rodent {
  public Mouse {
    name = AnimalName.require(name);
  }
}
