# PO_2025_pn1645_Dworzycki_Stoch

## Project Description

This repository contains a **Darwin World** simulation implemented in Java. It models a complex ecosystem where animals
roam a map, consume plants to gain energy, reproduce based on their health, and evolve over generations. The project
demonstrates core Object-Oriented Programming principles and features a dynamic graphical user interface built with
**JavaFX** to visualize the simulation and track statistics in real-time.

## Authors

- [Julian Dworzycki](https://github.com/MrJujek)
- [Mateusz Stoch](https://github.com/mateuszstoch)

## Design Patterns

Reflecting on the architecture of the project, we have employed several design patterns to ensure modularity,
maintainability, and clear separation of concerns:

- **Builder Pattern**: Simplifies object creation.
    - Used in the `Animal` class via the `Spawner` static inner class. This allows for fluent configuration of an
      animal's initial state (position, energy, genotype, etc.) before spawning it into the world. It makes the
      instantiation code much more readable, especially given the number of parameters involved.

- **Facade Pattern**: Simplifies interaction with complex subsystems.
    - The `Simulation` class acts as a facade for the simulation logic. It encapsulates the complex operations of a
      single day (moving animals, eating, breeding, growing plants) into a cohesive interface. The `SimulationEngine`
      interacts with this facade rather than managing individual ecosystem details.

- **Delegation (Composition over Inheritance)**: Favoring object composition.
    - We favor delegation over inheritance in several places. For example, `Simulation` delegates movement logic and
      boundary checks to the specific `WorldMap` implementation. This allows the simulation behavior to remain
      consistent while the map rules can vary independently.

- **SOLID Principles**:
    - **Single Responsibility Principle (SRP)**: Classes are designed with a single focus. For example, `Genotype`
      handles only DNA logic, `MapRenderer` is solely responsible for drawing the map, and `StatisticsSaver` deals
      exclusively with CSV export.
    - **Open/Closed Principle (OCP)**: The system is open for extension but closed for modification. The `WorldMap`
      interface allows for different map implementations (like `ClassicMap`) to be plugged into the simulation without
      rewriting the core `Simulation` logic.
    - **Liskov Substitution Principle (LSP)**: Subtypes must be substitutable for their base types. `FastAnimal` can be
      used wherever `Animal` is expected, and `ClassicMap` can be used wherever `AbstractWorldMap` or `WorldMap` is
      expected, without breaking the simulation.
    - **Interface Segregation Principle (ISP)**: Interfaces like `MoveValidator` and `MapChangeListener` are specific
      and focused. This prevents implementing classes from depending on methods they do not need.
    - **Dependency Inversion Principle (DIP)**: High-level modules should not depend on low-level modules. The
      `Simulation` (high-level) depends on the `WorldMap` abstraction, not on concrete map implementations like
      `ClassicMap`.

## Credits & Assets

Graphic assets were used from the following resources:

- **Animals**:
  [Free Top Down Hunt Animals Pixel Sprite Pack](https://craftpix.net/freebies/free-top-down-hunt-animals-pixel-sprite-pack/)
  by CraftPix.net
- **Map Tiles**: [Tiny Town](https://kenney.nl/assets/tiny-town) by Kenney