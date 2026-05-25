# JavaFX Systems Sandbox

> [!WARNING]
> This project uses AI as part of the learning process.  
> See [AI Usage Disclaimer](#ai-usage-disclaimer) for more info.

Small JavaFX sandbox project made while learning Java.

This project started as a way to learn:

- Java basics
- JavaFX UI/rendering
- Game loops
- Camera systems
- Tile maps
- Input handling
- Project structure
- General engine-style architecture

Right now it includes:

- WASD movement
- Camera follow system
- Tile map rendering
- World bounds
- Basic UI/buttons
- Grid/world rendering
- Map loading from `.txt` files

## Example Map Format

```txt
00201100
00201110
02011100
```

Tile meanings:

```txt
0 = grass
1 = path
2 = water
```

You can also write the same map with names and spaces when readability matters:

```txt
grass grass water path
grass path path water
```

## Running

Requires:

- Java 21+
- Maven

Run with:

```bash
mvn javafx:run
```

## Project Structure

```txt
JavaProject/
├─ assets/
│  ├─ palette.txt
│  ├─ player.txt
│  └─ tiles/
├─ maps/
├─ src/main/java/
│  ├─ GameConfig.java
│  ├─ Main.java
│  ├─ MathUtil.java
│  ├─ Palette.java
│  ├─ Player.java
│  ├─ TileMap.java
│  ├─ TileSet.java
│  ├─ TileTexture.java
│  └─ TileType.java
├─ .gitignore
├─ README.md
└─ pom.xml
```

## AI Usage Disclaimer

AI tools were used during development of this project.

This is primarily a learning project, and AI was used to:

- explain Java concepts
- help debug issues
- explain architecture ideas
- answer questions while learning
- provide examples/references

The goal was not to blindly generate code, but to use AI as a learning/tooling resource while understanding and modifying the code manually.

I believe AI should be used as a learning accelerator and reference tool, not as a replacement for understanding what you're building.

A large portion of the code has been manually modified, restructured, debugged, or rewritten while learning the language/framework.
