package zoo.domain.animal;

public record Beaver(String name) implements Rodent {
  public Beaver {
    name = AnimalName.require(name);
  }
}
