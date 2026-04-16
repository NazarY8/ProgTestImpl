package chess.rendering

import chess.model.{Board, Position}

/**
 * Draws the chess board in text (ASCII) format for console output.
 *
 * Output example:
 * a   b   c   d   e   f   g   h
 * +---+---+---+---+---+---+---+---+
 * 8 | r | n | b | q | k | b | n | r |
 * +---+---+---+---+---+---+---+---+
 */
object BoardRenderer {

  /**
   * Converts the board to a string for printing.
   *
   * @param board board to draw
   * @returntext representation of the board
   */
  def render(board: Board): String = {
    val separator = "  +---+---+---+---+---+---+---+---+"
    val header = "    a   b   c   d   e   f   g   h"

    // Go through rows 0-7 (ranks 8-1 from top to bottom)
    val rows = (0 to 7).map { row =>
      val rank = 8 - row
      val cells = (0 to 7).map { col =>
        board.pieceAt(Position(col, row)) match {
          case Some(piece) => s" ${piece.display} "
          case None => "   "
        }
      }.mkString("|")

      s"$rank |$cells|"
    }

    val lines = header :: rows.toList.flatMap(row => List(separator, row)) ::: List(separator, header)
    lines.mkString("\n")
  }
}
