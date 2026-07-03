# Chain Reaction Game

This project is a Java implementation of the classic **Chain Reaction** strategy game, developed using core Java concepts such as functions, arrays, conditional statements, recursion, and object-oriented programming. The objective of the game is to strategically place atoms on a grid, trigger chain reactions, capture your opponent's cells, and ultimately dominate the entire board.

Each cell on the board has a **critical capacity** determined by its position. Corner cells can hold a maximum of **2 atom** before exploding on the second, edge cells can hold **4 atoms** before exploding on the third, and center cells can hold **7 atoms** before exploding on the fourth. When a cell reaches its critical capacity, it becomes unstable and explodes.

During an explosion, all atoms from the unstable cell are distributed equally to its adjacent neighboring cells . The original cell becomes empty, while each neighboring cell receives one additional atom. If any neighboring cell also reaches its critical capacity after receiving an atom, it explodes as well, creating a cascading **chain reaction**. This recursive process continues automatically until every cell on the board becomes stable.

An important feature of the game is **cell ownership**. Every atom belongs to the player who placed it. When an explosion sends atoms into neighboring cells, those cells immediately change ownership to the exploding player, regardless of who owned them previously. This mechanic allows players to capture entire regions of the board through carefully planned chain reactions, making every move both offensive and defensive.

The explosion mechanism has been implemented using **recursion**, allowing the program to naturally handle consecutive explosions without requiring complex loops or additional data structures. Each explosion is processed independently, and any newly unstable neighboring cell recursively triggers another explosion until the chain reaction is complete.

This project demonstrates the practical application of recursion, two-dimensional arrays, game-state management, event-driven programming, and algorithmic thinking. It serves as both an engaging strategy game and an educational project for understanding recursive algorithms, grid-based simulations, and Java GUI development.
view of the game 
<img width="1105" height="1022" alt="image" src="https://github.com/user-attachments/assets/dad5bcb9-78b8-4509-899c-a2c2bd361ef7" />
holding of the cells
<img width="1097" height="1017" alt="image" src="https://github.com/user-attachments/assets/51cb18c5-fa37-4977-bfe1-36b6966da9da" />

