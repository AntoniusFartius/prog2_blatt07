package zoo.domain.animal;

public sealed interface Rodent extends Mammal permits Mouse, Beaver {}
