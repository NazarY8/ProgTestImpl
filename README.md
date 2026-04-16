# Chess Move Validator

A console application that reads chess moves from a file, validates them according to standard chess rules, and displays the board state after each valid move.

## Why Scala?

Scala was agreed upon with HR as the implementation language for this position.

## How to Run

**Run the game** with one of the provided move files:
```bash
sbt "run data/sample-moves.txt"
sbt "run data/sample-moves-invalid.txt"
sbt "run data/checkmate.txt"
```

**Run all tests:**
```bash
sbt test
```

## Design Approach

The solution follows Separation of Concerns — each package has a single responsibility:

### Project Setup
- `build.sbt` — Scala 2.13, ScalaTest, ScalaCheck, `libs/userinput.jar`
- `project/build.properties` — sbt 1.10.11

### Domain Model (`chess.model`)
Core data types, all immutable:
- `Color.scala` — White / Black with opponent switching
- `PieceType.scala` — King, Queen, Rook, Bishop, Knight, Pawn
- `Piece.scala` — piece type + color + display character
- `Position.scala` — board coordinates (col, row), conversion to chess notation
- `Move.scala` — from → to with delta calculations
- `Board.scala` — `Map[Position, Piece]`, initial setup, piece movement, path checking
- `GameState.scala` — board + current player
- `MoveResult.scala` — Valid (with check flag) or Invalid (with reason)

### Game Loop & Rendering (`chess.game`, `chess.rendering`)
- `Main.scala` — entry point, takes file path as command line argument
- `GameEngine.scala` — reads moves, validates, prints board, reports check
- `BoardRenderer.scala` — ASCII board with rank/file labels

### Move Validation (`chess.validation`)
Layered validation, each class does one thing:
- `PieceMoveValidator.scala` — move geometry per piece type (can this piece move this way?)
- `CheckDetector.scala` — is a king under attack?
- `MoveValidator.scala` — orchestrator: piece ownership → shape → path → check safety

### Testing
- `BoardSpec` — initial position, movement, path checking
- `PieceMoveValidatorSpec` — move geometry for every piece type
- `CheckDetectorSpec` — check by each piece type, blocked paths, discovered check
- `MoveValidatorSpec` — valid/invalid moves, captures, pinned pieces, turn switching
- `PropertyBasedSpec` — property-based tests (ScalaCheck: random moves verify invariants)
- `BoardRendererSpec` — rendering correctness
- `IntegrationSpec` — end-to-end with all provided data files

## Excluded Rules

Per the specification document (`PlatformDeveloperTest.doc`), the following rules are explicitly excluded:
- Castling
- Pawn promotion
- En passant
- Checkmate/stalemate detection

Input is read via the provided `com.whitehatgaming.UserInputFile` library (`libs/userinput.jar`), as described in the Javadoc.
