package zoo.domain.animal;

/** Gemeinsamer Basistyp aller Tiere in diesem vereinfachten Zoo. */
public sealed interface Animal permits Bird, Fish, Mammal, Reptile {
  String name();
}
