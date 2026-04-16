package chess.validation

import chess.model.PieceType.Knight
import chess.model._

/**
 * Determines if a king is in check (attacked by an opponent's piece).
 */
object CheckDetector {

  /**
   * Checks if the king of the given color is in check.
   *
   * Finds the king's position, then checks if any opponent piece can attack it.
   *
   * @param board the board
   * @param color color of the king we are checking
   */
  def isInCheck(board: Board, color: Color): Boolean =
    board.findKing(color) match {
      case None => false // Немає короля - немає шаху / No king - no check
      case Some(kingPos) => isSquareAttacked(board, kingPos, color.opponent)
    }

  /**
   * Checks if a specific square is attacked by pieces of the given color.
   *
   * Goes through all opponent's pieces and checks:
   * 1. Can the piece move this way (shape)
   * 2. Is the path clear (except knight - it jumps)
   *
   * @param board   the board
   * @param target  the square we are checking
   * @param byColor color of pieces that may attack
   */
  def isSquareAttacked(board: Board, target: Position, byColor: Color): Boolean =
    board.allPiecesOf(byColor).exists { case (pos, piece) =>
      val move = Move(pos, target)
      val validShape = PieceMoveValidator.isValidMoveShape(piece, move, board)
      val pathClear = piece.pieceType match {
        case Knight => true // Knight jumps over pieces
        case _ => board.isPathClear(pos, target)
      }
      validShape && pathClear
    }
}
