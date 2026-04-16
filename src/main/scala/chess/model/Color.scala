package chess.model

/**
 * Color of a chess player (white or black).
 * sealed trait - means no other colors can exist, only White and Black.
 */
sealed trait Color {
  /**
   * Returns the opponent's color. If I am White - opponent is Black, and vice versa.
   */
  def opponent: Color
}

object Color {
  case object White extends Color {
    val opponent: Color = Black
  }


  case object Black extends Color {
    val opponent: Color = White
  }

}
