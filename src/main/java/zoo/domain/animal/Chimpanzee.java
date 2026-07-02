package zoo.domain.animal;

public record Chimpanzee(String name) implements Primate {
  public Chimpanzee {
    name = AnimalName.require(name);
  }
}
