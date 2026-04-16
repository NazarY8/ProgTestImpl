package chess.validation

import chess.model.Color.{Black, White}
import chess.model.PieceType._
import chess.model._

/**
 * Checks if the move shape (geometry) is correct for a specific piece type.
 *
 * Does not check path or check - only whether the piece CAN move this way.
 */
object PieceMoveValidator {

  /**
   * Main method - determines piece type and delegates to the appropriate method.
   *
   * @param piece the piece that is moving
   * @param move  the move (from-to)
   * @param board board (needed for pawn - capture check)
   */
  def isValidMoveShape(piece: Piece, move: Move, board: Board): Boolean =
    piece.pieceType match {
      case King => isValidKingMove(move)
      case Queen => isValidQueenMove(move)
      case Rook => isValidRookMove(move)
      case Bishop => isValidBishopMove(move)
      case Knight => isValidKnightMove(move)
      case Pawn => isValidPawnMove(piece.color, move, board)
    }

  /**
   * The king moves 1 square in any direction.
   */
  private def isValidKingMove(move: Move): Boolean =
    move.absDeltaCol <= 1 && move.absDeltaRow <= 1

  /**
   * The rook moves horizontally or vertically (one coordinate stays the same).
   */
  private def isValidRookMove(move: Move): Boolean =
    move.deltaCol == 0 || move.deltaRow == 0

  /**
   * The bishop moves diagonally (X shift == Y shift).
   */
  private def isValidBishopMove(move: Move): Boolean =
    move.absDeltaCol == move.absDeltaRow

  /**
   * The queen moves like a rook OR like a bishop (horizontal/vertical/diagonal).
   */
  private def isValidQueenMove(move: Move): Boolean =
    isValidRookMove(move) || isValidBishopMove(move)

  /**
   * The knight moves in an "L" shape - 2 squares in one direction and 1 in the other.
   */
  private def isValidKnightMove(move: Move): Boolean =
    (move.absDeltaCol == 2 && move.absDeltaRow == 1) ||
      (move.absDeltaCol == 1 && move.absDeltaRow == 2)

  /**
   * Pawn move validation. The most complex logic, because the pawn has many rules:
   */
  private def isValidPawnMove(color: Color, move: Move, board: Board): Boolean = {
    // Movement direction: white goes up (-1), black goes down (+1) in rows
    val direction = color match {
      case White => -1
      case Black => 1
    }

    // Starting row: white on row 6 (rank 2), black on row 1 (rank 7)
    val startRow = color match {
      case White => 6
      case Black => 1
    }

    // Is there an opponent's piece on the target square (for capture)
    val isCapture = board.pieceAt(move.to).exists(_.color != color)

    if (isCapture) {
      // Capture: 1 step forward + 1 step sideways
      move.deltaRow == direction && move.absDeltaCol == 1
    } else {
      // Normal forward move by 1 square
      val oneStep = move.deltaCol == 0 && move.deltaRow == direction

      // Move 2 squares from starting position (check that the middle square is empty)
      val twoStep = move.deltaCol == 0 &&
        move.deltaRow == 2 * direction &&
        move.from.row == startRow &&
        board.pieceAt(Position(move.from.col, move.from.row + direction)).isEmpty
      oneStep || twoStep
    }
  }
}
