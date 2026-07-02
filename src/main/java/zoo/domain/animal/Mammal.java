package zoo.domain.animal;

public sealed interface Mammal extends Animal permits Cat, Primate, Rodent, Elephant, Giraffe {}
