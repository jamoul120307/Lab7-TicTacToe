# Lab 7 — Multiplayer Tic-Tac-Toe

Two JavaFX clients play through an OCSF server. The server assigns X and O, chooses the starting player, validates moves, and sends both players the updated board. Each client uses GreenRobot EventBus to update its screen. The project builds on the [lecturer's starter project](https://github.com/DorKovachi/OCSFwarningApp).

## Run the game

The packaged JARs were tested with 64-bit Windows and Temurin JDK 25.0.5. Run these commands from the repository root.

1. On the host computer, start the server and leave its terminal open.

   ```powershell
   java -jar jars/server.jar
   ```

2. Launch one client per player in a separate terminal.

   ```powershell
   java -jar jars/client.jar
   ```

3. Enter the server address and port `3000`, then click **Connect**. Use `localhost` on the host. On a second computer, use the host's LAN IPv4 address. Both computers need network access to the host on TCP port 3000.
4. The first player waits for the second to connect. When the game starts, the player whose screen says **Your turn** selects an empty cell.

## Build from source

Run `mvn clean install` from the repository root to build the shared messages in `entities`, the OCSF server in `server`, and the JavaFX application in `client`.
