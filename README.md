# Maze Runner Game by Team 404

## Overview
The Maze Runner game is a 2D maze navigation adventure built using Java and the **libGDX** framework. It tasks the player with navigating through complex mazes while avoiding obstacles, collecting keys, and reaching the exit. The game incorporates exciting features such as dynamic enemies, collectables, and engaging graphics.

## Installation and Setup
1. Install IntelliJ IDEA
2. Select the option to start a project by 'Clone Repository'
3. Paste this URL: `https://go49pag@artemis.tum.de/git/FOPHN2425PROJECTFOP/fophn2425projectfop-team404.git`
4. Select a directory to clone into
5. Select edit run configuration from settings or Run Game button at the top
6. For Windows users
   - remove the -XstartOnFirstThread VM option in the run configuration
   - change the -cp <no module> to (your-project directory).desktop.main
   - To fix Gradle issues; click `Open Gradle settings` and select the `Project SDK` as your `Gradle JVM`
   - Sync all Gradle projects if needed
7. For Mac Users 
    - change the -cp <no module> to (your-project directory).desktop.main
    - To fix Gradle issues; click `Open Gradle settings` and select the `Project SDK` as your `Gradle JVM`
    - Sync all Gradle projects if needed
8. Run Game 

## Features

### Core Mechanics
1. **Maze Navigation**
    - A top-down view of a maze where players can move in four directions.
    - The maze includes walls, paths, traps, and exits.
2. **Character Controls**
    - Use arrow keys to navigate.
    - Press **Shift + Arrow Key** to sprint.
3. **Obstacles**
    - Static traps.
    - Dynamic enemies(skeleton) that chase the player using pathfinding algorithms.
4. **Key Collection**
    - Collect keys to unlock the exit and complete the maze.

### Additional Features
1. **Interactive HUD**
    - Displays:
        - Remaining lives.
        - Key collection status.
        - Arrow pointing to the nearest exit.
2. **Game Menu**
    - Options:
        - Start the game.
        - Select levels.
        - Adjust settings (e.g., music volume and mute toggle).
        - How to play with a Tutorial 
        - Return to the main menu or exit.
3. **Dynamic Elements**
    - Collectable power-ups such as shields and health-restoring hearts.
4. **Collectable Power-Ups**
In the game, players can collect various power-ups to enhance their abilities or gain advantages:
- **Shield**: Collect shields to absorb damage and protect the player from losing health.
- **Hextech**: A special power-up that unlocks advanced abilities, such as removing maze boundaries or other unique effects. This collectible adds an element of strategy to the gameplay, allowing players to manipulate the environment or gain powerful boosts.
5. **Victory and Game Over Screens**
    - Victory: Celebrate success with a star-based rating.
    - Game Over: Show retry or menu options when lives are depleted.
6. **Scoring System**
    - Earn points based on time and performance.
7. **Music and Sound Effects**
    - Background music for menus and gameplay.
    - Sound effects for key events like collecting items, taking damage, and winning.
8. **Game Screen**
    - Toggle fullscreen using F6.
    - Zoom in and out of maze with 'Q' AND 'E'
9. **Narrative Elements**
    - Comic System:
        - Displays story content through animated comic frames.
        - Includes skip options for player convenience.
        - Seamlessly integrates with the game's narrative flow.
10. **Enhanced Gameplay Elements**
   - Shimmer Power-Up:
       - Floating collectible that temporarily increases player movement speed
       - Features animated visual effects.
       - Provides strategic advantage in maze navigation.
     - Spike Trap System:
         - Dynamic trap that activates when player comes within range
         - Features animation sequence and sound effects
         - Adds additional challenge to maze navigation.
10. **Tutorial System**
- Tutorial Screen:
    - Guided introduction to game mechanics
    - Interactive learning experience
    - Step-by-step instructions for new players
11. **Loading Screen**
    - Smooth transitions between game states
    - Progress bar visualization
    - Different handling for tutorial and standard levels
     
    
    

## How to Play

1. **Start the Game**:
    - Launch the game. The game starts with a small background story.
    - After reading the story click skip to access the **Menu screen**.
    - You can play a small tutorial to understand how the game works.
    - Use the menu options to start the game, select levels, or adjust settings.

2. **Navigate the Maze**:
    - Use the **Arrow Keys** to move:
        - **Up Arrow**: Move up.
        - **Down Arrow**: Move down.
        - **Left Arrow**: Move left.
        - **Right Arrow**: Move right.
    - **Sprint** by holding **Shift + Arrow Key**.

3. **Collect Keys**:
    - Search for the 3 keys scattered across the maze.
    - **HINT:** follow the yellow arrow to find the keys.
    - you must collect the 3 keys to unlock the exit.

4. **Avoid Obstacles**:
    - **Traps**: Static obstacles that reduce your lives on contact.
    - **Enemies**: Dynamic obstacles (e.g., ghosts and skeletons) that chase you.
    - Use strategy to evade or defeat enemies.

5. **Use Power-Ups**:
    - Collect hearts to restore health.
    - Grab shields for temporary protection.
    - Pick up a Hextech to unlock super abilities.
    - Collect the Shimmer to get a speed boost.
   
6. **Reach the Exit**:
    - Navigate through the maze to find the exit.
    - Ensure you have collected the required keys to unlock the exit.

7. **Game Outcomes**:
    - **Victory**: Successfully reach the exit before losing all lives.
    - **Game Over**: Lose all lives before reaching the exit.

8. **Pause and Menu Options**:
    - Press **Esc** to pause the game and access the menu.
    - Options:
        - Resume gameplay.
        - Retry.
        - Setting to adjust the music or sounds.
        - Return to the main menu.





## Code Structure

### Project Layout
- **`MazeRunnerGame`**: The main game class managing screens and global resources.
- **Screens**:
    - `GameScreen`: The main gameplay screen where all interactions occur.
    - `MenuScreen`: Main menu for navigating game options.
    - `LevelsScreen`: Allows players to choose specific levels.
    - `SettingsScreen`: Provides music volume and mute options.
    - `GameOverScreen`: Displays when the player loses all lives.
    - `VictoryScreen`: Displays after successfully completing the game.
    - `LevelCompletionScreen`: Shows results and options after completing a level.
- **Game Elements**:
    - **Character**: Player-controlled character with animations and interactions.
    - **Obstacles**:
        - `Ghost`: Dynamic enemy with pathfinding and health.
        - `Skeleton`: Intelligent enemy capable of attacking.
        - `Trap`: Static obstacle.
    - **Collectables**:
        - `Key`: Required to unlock exits.
        - `Heart`: Restores lives.
        - `Shield`: Provides a temporary defensive boost.
        - `Shimmer`: Provides a small speed boost.
        - `Hextech`: to unlock super abilites.
    - **Environment**:
        - `Door`: Locks and unlocks exits based on key collection.

## Collaborators 
- Yahya Taha
- Eyas Sakran
- Kirlin Mensah



## Legal

### Hextech Trademark
The term "Hextech" used in this project is a registered trademark owned by Riot Games, Inc. (Serial Number: 87191190).

For more details about the trademark, please visit the [Hextech Trademark Details on Justia](https://trademarks.justia.com/871/91/hextech-87191190.html).

### Disclaimer
This project is for educational purposes only. The use of "Hextech" is not associated with, endorsed by, or affiliated with Riot Games, Inc.


## UML Diagram

Below is the UML diagram for the Maze Runner game:

![UML Diagram](images/uml_diagram-main.svg)


### File Structure
```plaintext
src/
└── de.tum.cit.fop.maze/
    ├── MazeRunnerGame.java
    ├── GameScreen.java
    ├── MenuScreen.java
    ├── LevelsScreen.java
    ├── SettingsScreen.java
    ├── GameOverScreen.java
    ├── VictoryScreen.java
    ├── LevelCompletionScreen.java
    ├── Ghost.java
    ├── Skeleton.java
    ├── Heart.java
    ├── Shield.java
    ├── Key.java
    ├── Door.java
    ├── HUD.java
    ├── LoadingScreen.java
    ├── Hextech.java
    ├── Comic.java
    ├── Shimmer.java
    ├── SpikeTrap.java
    ├── TutorialCompleted.java
    └── TutorialScreen.java



