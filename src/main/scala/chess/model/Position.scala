package chess.model

/**
 * A position on the chess board.
 *
 * The coordinate system matches UserInput from the library:
 *
 * @param col column (0 = file a, 7 = file h)
 * @param row row (0 = rank 8 top, 7 = rank 1 bottom)
 */
case class Position(col: Int, row: Int) {

  /**
   * Checks if the position is inside the board (0-7 for both coordinates).
   */
  def isValid: Boolean = col >= 0 && col <= 7 && row >= 0 && row <= 7

  /**
   * Converts column to chess file letter (a-h).
   */
  def file: Char = ('a' + col).toChar

  /**
   * Converts row to chess rank number (1-8).
   */
  def rank: Int = 8 - row
}
