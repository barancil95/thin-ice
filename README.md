# Thin Ice

CSE4082 Project #2. A two-player Isolation variant for the console, written in Java.

## Requirements

JDK 17 or newer. No external libraries.

## Run

From the project folder:

```
javac -d out src/thinice/*.java
java -cp out thinice.Main
```

## Configure

The program asks for everything at startup:

1. **Mode:** human vs. human, human vs. AI, or AI vs. AI
2. **Side:** in human vs. AI, whether the human plays X (first) or O
3. **Heuristic:** h1, h2 or h3, separately for each AI
4. **Search depth:** in plies, separately for each AI (one ply is one move by one player)

## Play

Type the target square, such as `A3`. Type `quit` to leave.
On the board, `X` and `O` are the pieces, `#` is a broken square and `.` is an empty square.
An illegal move is rejected and the same player is asked again.

After each AI move, the program shows the heuristic, depth, score, chosen move and time.
At the end, it shows the winner and the longest move time of each AI.

## Test the rules

```
javac -d out src/thinice/*.java test/thinice/*.java
java -cp out thinice.RulesTest
```
# thin-ice
