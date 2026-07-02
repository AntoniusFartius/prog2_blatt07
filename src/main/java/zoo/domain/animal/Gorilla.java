package zoo.domain.animal;

public record Gorilla(String name) implements Primate {
  public Gorilla {
    name = AnimalName.require(name);
  }
}
