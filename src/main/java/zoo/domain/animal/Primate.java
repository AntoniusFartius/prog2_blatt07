package zoo.domain.animal;

public sealed interface Primate extends Mammal permits Gorilla, Chimpanzee {}
