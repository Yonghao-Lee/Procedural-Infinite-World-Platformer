# Pepse - Procedural Infinite World Platformer

Pepse is a 2D side-scrolling platformer featuring an infinitely generated procedural world. Built in Java using the Danogl game engine, it features a dynamic environment with realistic terrain generation, a day-night cycle, and a physics-based avatar system.

## Gameplay

Explore an endless forest where the world is created as you move.

* **Objective:** Explore the infinite terrain, jump over obstacles, and gather fruits to maintain your energy.
* **Energy System:** Movement and jumping consume energy. If you run out, you cannot move until you rest (idle) to regenerate or eat a fruit.

### Controls

| Key | Action |
| :--- | :--- |
| **Left / Right Arrow** | Move Avatar |
| **Space** | Jump |
| **Space (In Air)** | Double Jump (Costs extra energy) |

## Key Features

### 1. Infinite Procedural Generation
The world is not pre-designed but generated mathematically using noise algorithms.

* **Terrain:** Uses Perlin noise to create smooth, non-repetitive ground heights.
* **Flora:** Trees, leaves, and fruits are procedurally placed based on pseudo-random seeds.
* **Color Variation:** Uses a color supplier utility to generate slight color variations for leaves and terrain, creating a natural, organic look.

### 2. Dynamic Day-Night Cycle
The game features a complete 30-second day-night cycle that affects the visual atmosphere.

* **Sun & Halo:** A rotating sun traverses the sky with a glowing halo effect.
* **Night Overlay:** A smooth transition darkens the screen to simulate night, using opacity gradients.

### 3. Smart Resource Management (Chunking)
To allow for an infinite world without crashing memory:

* The world is divided into Chunks (based on window width).
* Only the visible chunks (Left, Center, Right) are loaded in memory.
* As the avatar moves, old chunks are unloaded and new chunks are generated on the fly.

### 4. Physics & Animation

* **Avatar State Machine:** The character uses a State Pattern (Idle, Run, Jump) to manage animations and physics logic cleanly.
* **Wind Effects:** Leaves on trees have randomized scheduled transitions to simulate swaying in the wind.

## Project Structure

### Core
* `PepseGameManager.java`: The main entry point. Manages the game loop, window initialization, and the chunking system.

### World Generation
* `Terrain.java`: Handles ground height calculation and block generation.
* `Flora.java`: Generates trees (trunks and leaves) and manages fruit spawning/respawning logic.
* `Block.java`: Represents the basic static building unit of the world.
* `Sky.java`: Renders the background.

### Day & Night System
* `Sun.java`: Creates the sun object and its circular trajectory.
* `SunHalo.java`: Adds the visual halo following the sun.
* `Night.java`: Manages the darkness overlay transition.

### Avatar
* `Avatar.java`: Controls player physics, input handling, and animation states.
* `EnergyIndicator.java`: UI component displaying current energy levels.

### Utilities
* `NoiseGenerator.java`: Implementation of Perlin-like noise for terrain smoothness.
* `ColorSupplier.java`: Utility for generating variations of a base color.

## Getting Started

### Prerequisites
* Java SDK (Version 11 or higher recommended)
* DanoGameLab (danogl) library

### Running the Game
1.  Clone the repository.
2.  Open the project in IntelliJ IDEA (or your preferred IDE).
3.  Ensure the `danogl` library is configured in the classpath.
4.  Run the `main` method in `PepseGameManager.java`.

## Authors
* Omer Cohen - Terrain, Sky, Sun
* Dan Nirel - Color Utilities
