package zoo.domain.animal;

public sealed interface Reptile extends Animal permits Snake, Turtle {}
