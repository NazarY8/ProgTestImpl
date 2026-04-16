package chess.validation

import chess.model.PieceType.Knight
import chess.model._

/**
 * Main move validator. Combines all checks into one method.
 *
 * Validation order:
 * 1. Is there a piece on the starting square
 * 2. Does the piece belong to the current player
 * 3. Are we not capturing our own piece
 * 4. Is the move shape correct
 * 5. Is the path clear (except knight)
 * 6. Does our king not stay in check
 */
object MoveValidator {

  /**
   * Validates a move and returns the result: Valid or Invalid.
   *
   * @param state current game state
   * @param move  the move we are validating
   */
  def validate(state: GameState, move: Move): MoveResult = {
    val board = state.board
    val player = state.currentPlayer

    // Check 1 and 2: is there a piece and is it ours
    board.pieceAt(move.from) match {
      case None =>
        MoveResult.Invalid(s"No piece at ${move.from.file}${move.from.rank}")

      case Some(piece) if piece.color != player =>
        MoveResult.Invalid(s"Piece at ${move.from.file}${move.from.rank} belongs to opponent")

      case Some(piece) =>
        validatePieceMove(state, piece, move)
    }
  }

  /**
   * Detailed validation of a specific piece's move (after basic checks).
   */
  private def validatePieceMove(state: GameState, piece: Piece, move: Move): MoveResult = {
    val board = state.board
    val player = state.currentPlayer

    // Check 3: cannot capture own piece
    board.pieceAt(move.to) match {
      case Some(target) if target.color == player =>
        return MoveResult.Invalid("Cannot capture own piece")
      case _ => ()
    }

    // Check 4: is the move shape allowed for this piece type
    if (!PieceMoveValidator.isValidMoveShape(piece, move, board))
      return MoveResult.Invalid(s"Invalid move for ${piece.pieceType}")

    // Check 5: is the path clear (knight jumps, so we skip it)
    if (piece.pieceType != Knight && !board.isPathClear(move.from, move.to))
      return MoveResult.Invalid("Path is blocked")

    // Check 6: simulate the move and check if our king is not in check
    val newBoard = board.movePiece(move)

    if (CheckDetector.isInCheck(newBoard, player))
      return MoveResult.Invalid("Move would leave own king in check")

    // Move is valid! Check if the opponent is now in check
    val opponentInCheck = CheckDetector.isInCheck(newBoard, player.opponent)
    val newState = state.copy(board = newBoard).switchPlayer

    MoveResult.Valid(newState, isCheck = opponentInCheck)
  }
}
