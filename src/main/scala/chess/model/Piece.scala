package chess.model

/**
 * A chess piece - combines the piece type and its color.
 *
 * @param pieceType piece type (King, Queen, etc.)
 * @param color     color of the piece (White or Black)
 */
case class Piece(pieceType: PieceType, color: Color) {

  /**
   * Returns a character for displaying on the board.
   * White pieces - uppercase (K, Q, R), black pieces - lowercase (k, q, r).
   */
  def display: Char = color match {
    case Color.White => pieceType.letter.toUpper
    case Color.Black => pieceType.letter.toLower
  }
}