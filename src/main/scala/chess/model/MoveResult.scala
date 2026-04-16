package chess.model

/**
 * Result of move validation - either valid or invalid.
 *
 * sealed trait - the compiler checks that we handle both cases.
 */
sealed trait MoveResult

object MoveResult {
  /**
   * Valid move. Contains the new game state and whether the opponent is in check.
   *
   * @param newState new game state after the move
   * @param isCheck  whether the opponent is now in check
   */
  case class Valid(newState: GameState, isCheck: Boolean) extends MoveResult

  /**
   * Invalid move. Contains the reason why the move was rejected.
   *
   * @param reason text description of the error
   */
  case class Invalid(reason: String) extends MoveResult
}
