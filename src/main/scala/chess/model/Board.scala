package chess.model

import chess.model.Color.{Black, White}
import chess.model.PieceType._

/**
 * Chess board - an immutable collection of pieces at positions.
 *
 * Use Map[Position, Piece], where key is position, value is piece.
 * Empty square = position is not in the Map.
 *
 * @param pieces all pieces on the board
 */
case class Board(pieces: Map[Position, Piece]) {

  /**
   * Returns the piece at the given position, or None if the square is empty.
   */
  def pieceAt(pos: Position): Option[Piece] = pieces.get(pos)

  /**
   * Moves a piece from one position to another. Returns a NEW board (the old one stays unchanged).
   *
   * If there is an opponent's piece at the target - it will be replaced (capture).
   */
  def movePiece(move: Move): Board =
    pieceAt(move.from) match {
      case Some(piece) => Board(pieces - move.from + (move.to -> piece))
      case None => this
    }

  /**
   * Finds the position of the king of the given color on the board.
   */
  def findKing(color: Color): Option[Position] =
    pieces.collectFirst {
      case (pos, Piece(King, c)) if c == color => pos
    }

  /**
   * Returns all pieces of the given color as a Map.
   */
  def allPiecesOf(color: Color): Map[Position, Piece] =
    pieces.filter { case (_, piece) => piece.color == color }

  /**
   * Returns a list of all positions between two squares (not including the squares themselves).
   *
   * Works for horizontal, vertical, and diagonal lines.
   *
   * Example: between a1 and a4 it returns [a2, a3].
   */
  def positionsBetween(from: Position, to: Position): List[Position] = {
    val dc = Integer.signum(to.col - from.col)
    val dr = Integer.signum(to.row - from.row)

    val steps = Math.max(Math.abs(to.col - from.col), Math.abs(to.row - from.row))

    if (steps <= 1) Nil
    else (1 until steps).map(i => Position(from.col + i * dc, from.row + i * dr)).toList
  }

  /**
   * Checks if the path between two positions is clear (no pieces in the way).
   */
  def isPathClear(from: Position, to: Position): Boolean =
    positionsBetween(from, to).forall(pos => pieceAt(pos).isEmpty)
}

object Board {

  /**
   * Creates a board with the standard starting chess position.
   *
   * Row 0 - black pieces (rank 8), row 7 - white pieces (rank 1).
   */
  val initial: Board = {
    // Back row (rook, knight, bishop, queen, king, bishop, knight, rook)
    def backRow(row: Int, color: Color): Map[Position, Piece] = Map(
      Position(0, row) -> Piece(Rook, color),
      Position(1, row) -> Piece(Knight, color),
      Position(2, row) -> Piece(Bishop, color),
      Position(3, row) -> Piece(Queen, color),
      Position(4, row) -> Piece(King, color),
      Position(5, row) -> Piece(Bishop, color),
      Position(6, row) -> Piece(Knight, color),
      Position(7, row) -> Piece(Rook, color)
    )

    // Pawn row - 8 pawns in a row
    def pawnRow(row: Int, color: Color): Map[Position, Piece] =
      (0 to 7).map(col => Position(col, row) -> Piece(Pawn, color)).toMap

    val blackBack = backRow(0, Black)
    val blackPawns = pawnRow(1, Black)
    val whitePawns = pawnRow(6, White)
    val whiteBack = backRow(7, White)


    Board(blackBack ++ blackPawns ++ whitePawns ++ whiteBack)
  }
}
