package chess.model

/**
 * Type of chess piece. Each piece has a letter for displaying on the board.
 *
 * sealed trait - the compiler guarantees we handle all piece types in pattern matching.
 */
sealed trait PieceType {
  /** Letter of the piece (K, Q, R, B, N, P). */
  def letter: Char
}

object PieceType {
  case object King extends PieceType {
    val letter = 'K'
  }

  case object Queen extends PieceType {
    val letter = 'Q'
  }

  case object Rook extends PieceType {
    val letter = 'R'
  }

  case object Bishop extends PieceType {
    val letter = 'B'
  }

  case object Knight extends PieceType {
    val letter = 'N'
  }

  case object Pawn extends PieceType {
    val letter = 'P'
  }
}
