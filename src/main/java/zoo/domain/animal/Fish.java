package zoo.domain.animal;

public sealed interface Fish extends Animal permits Trout, Shark {}
