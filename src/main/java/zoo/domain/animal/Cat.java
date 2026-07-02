package zoo.domain.animal;

public sealed interface Cat extends Mammal permits Lion, Tiger {}
