package chess.game

import chess.model._
import chess.rendering.BoardRenderer
import chess.validation.{CheckDetector, MoveValidator}
import com.whitehatgaming.UserInput

/**
 * Main game engine. Reads moves, validates them, and manages game state.
 */
object GameEngine {

  /**
   * Runs the game: reads moves from input until end of file.
   *
   * For each move:
   * 1. Checks if current player is in check
   * 2. Validates the move
   * 3. If valid - updates board and displays it
   * 4. If invalid - shows reason, turn does NOT switch
   *
   * @param input source of moves (UserInput from the library)
   * @return final game state after all moves
   */
  def run(input: UserInput): GameState = {
    var state = GameState.initial

    println("=== Chess Game Started ===")
    println(BoardRenderer.render(state.board))
    println()

    var rawMove = input.nextMove()

    while (rawMove != null) {
      val move = Move(
        from = Position(rawMove(0), rawMove(1)),
        to = Position(rawMove(2), rawMove(3))
      )

      val playerName = state.currentPlayer match {
        case Color.White => "White"
        case Color.Black => "Black"
      }

      if (CheckDetector.isInCheck(state.board, state.currentPlayer)) {
        println(s"$playerName is in check!")
      }

      println(s"$playerName attempts: $move")

      MoveValidator.validate(state, move) match {
        case MoveResult.Valid(newState, isCheck) =>
          state = newState
          println(BoardRenderer.render(state.board))

          if (isCheck) {
            val opponentName = state.currentPlayer match {
              case Color.White => "White"
              case Color.Black => "Black"
            }
            println(s"$opponentName is in check!")
          }

        case MoveResult.Invalid(reason) =>
          println(s"Invalid move: $reason")
      }

      println()
      rawMove = input.nextMove()
    }

    println("=== Game Over - no more moves ===")
    state
  }
}
