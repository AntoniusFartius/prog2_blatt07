package zoo.domain.animal;

public sealed interface Bird extends Animal permits Eagle, Penguin {}
