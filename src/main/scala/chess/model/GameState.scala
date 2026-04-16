package chess.model

/**
 * Game state - the current board and whose turn it is.
 *
 * @param currentPlayer whose turn it is (White or Black)
 */
case class GameState(board: Board, currentPlayer: Color) {

  /**
   * Passes the turn to the other player. Returns a new GameState with the switched player.
   */
  def switchPlayer: GameState = copy(currentPlayer = currentPlayer.opponent)
}

object GameState {

  /**
   * Initial game state: standard board, white goes first.
   */
  val initial: GameState = GameState(
    board = Board.initial,
    currentPlayer = Color.White
  )
}
