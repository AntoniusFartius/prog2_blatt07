package zoo.demo;

import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import zoo.domain.animal.Bird;
import zoo.domain.animal.Eagle;
import zoo.domain.animal.Fish;
import zoo.domain.animal.Mammal;
import zoo.domain.animal.Penguin;
import zoo.domain.animal.Shark;
import zoo.domain.animal.Snake;
import zoo.domain.animal.Tiger;
import zoo.domain.animal.Trout;
import zoo.habitat.Aquarium;
import zoo.habitat.CatHouse;
import zoo.habitat.Enclosure;
import zoo.habitat.MammalHouse;
import zoo.habitat.Terrarium;
import zoo.service.Zoo;

public class DemoMain {
  public static void main(String[] args) {
    Logger zooLogger = Logger.getLogger(Zoo.class.getName());
    setConsoleLogging(zooLogger, Level.INFO);

    Zoo zoo = new Zoo();

    Aquarium<Fish> mixedAquarium = new Aquarium<>("Gemischtes Aquarium");
    Terrarium<Snake> snakeTerrarium = new Terrarium<>("Schlangenhaus");
    MammalHouse<Mammal> mammalHouse = new MammalHouse<>("Saeugetierhaus");
    CatHouse tigerHouse = new CatHouse("Tigeranlage");
    Enclosure<Bird> aviary = new Enclosure<>("Voliere");

    zoo.addEnclosure(mixedAquarium);
    zoo.addEnclosure(snakeTerrarium);
    zoo.addEnclosure(mammalHouse);
    zoo.addEnclosure(tigerHouse);
    zoo.addEnclosure(aviary);

    Trout trout = new Trout("Frieda");
    Shark shark = new Shark("Nemo");
    Snake snake = new Snake("Kaa");
    Tiger tiger = new Tiger("Tara");
    Eagle eagle = new Eagle("Ari");
    Penguin penguin = new Penguin("Pingu");

    zoo.admitAnimal(mixedAquarium, trout);
    zoo.admitAnimal(mixedAquarium, shark);
    zoo.admitAnimal(snakeTerrarium, snake);
    zoo.admitAnimal(tigerHouse, tiger);
    zoo.admitAnimal(aviary, eagle);
    zoo.admitAnimal(aviary, penguin);

    System.out.println(zoo.summary());
    System.out.println("Alle Tiere: " + zoo.getAllAnimals());
    System.out.println("Saeugetiere: " + zoo.getAllMammals());
    System.out.println(
        "Tiere mit kurzem Namen: " + zoo.getAnimalsByPredicate(a -> a.name().length() <= 4));
    System.out.println("Zaehlung nach konkretem Typ: " + zoo.countAnimalsByType());

    setConsoleLogging(zooLogger, Level.FINE);
    zoo.releaseAnimal(new Penguin("Nicht-da"));
    zoo.moveAnimal(shark, mixedAquarium);
    System.out.println(zoo.summary());
  }

  private static void setConsoleLogging(Logger logger, Level level) {
    logger.setUseParentHandlers(false);
    logger.setLevel(level);

    for (Handler oldHandler : logger.getHandlers()) {
      logger.removeHandler(oldHandler);
    }

    ConsoleHandler console = new ConsoleHandler();
    console.setLevel(level);
    console.setFormatter(new SimpleFormatter());
    logger.addHandler(console);
  }
}
