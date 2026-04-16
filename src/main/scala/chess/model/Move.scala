package chess.model

case class Move(from: Position, to: Position) {

  /**
   * Column shift (positive = right, negative = left).
   */
  def deltaCol: Int = to.col - from.col

  /**
   * Row shift (positive = down, negative = up).
   */
  def deltaRow: Int = to.row - from.row

  /**Absolute column shift. */
  def absDeltaCol: Int = Math.abs(deltaCol)

  /** Absolute row shift. */
  def absDeltaRow: Int = Math.abs(deltaRow)

  /**
   * Human-readable move representation, for example "e2 -> e4".
   */
  override def toString: String =
    s"${from.file}${from.rank} -> ${to.file}${to.rank}"
}
