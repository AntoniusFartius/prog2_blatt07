package zoo.domain.animal;

final class AnimalName {
  private AnimalName() {}

  static String require(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("animal name must not be blank");
    }
    return value.strip();
  }
}
