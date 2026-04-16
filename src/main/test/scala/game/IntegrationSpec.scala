package chess.game

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import chess.model._
import chess.model.Color.{White, Black}
import chess.model.PieceType._
import com.whitehatgaming.UserInputFile

/**
 * Integration tests - run the game with real move files and check the final state.
 */
class IntegrationSpec extends AnyFlatSpec with Matchers {

  "GameEngine with sample-moves.txt" should "process all valid moves" in {
    val input = new UserInputFile("data/sample-moves.txt")
    val finalState = GameEngine.run(input)

    finalState.board.pieceAt(Position(4, 4)) shouldBe Some(Piece(Pawn, White))

    finalState.board.pieceAt(Position(4, 3)) shouldBe Some(Piece(Pawn, Black))

    finalState.board.pieceAt(Position(2, 5)) shouldBe Some(Piece(Knight, White))
  }

  "GameEngine with sample-moves-invalid.txt" should "reject invalid moves and keep correct state" in {
    val input = new UserInputFile("data/sample-moves-invalid.txt")
    val finalState = GameEngine.run(input)

    finalState.board.pieceAt(Position(1, 7)) shouldBe Some(Piece(Knight, White))

    finalState.board.pieceAt(Position(4, 4)) shouldBe Some(Piece(Pawn, White))
  }

  "GameEngine with checkmate.txt" should "end with black king in check" in {
    val input = new UserInputFile("data/checkmate.txt")
    val finalState = GameEngine.run(input)

    finalState.board.pieceAt(Position(5, 1)) shouldBe Some(Piece(Queen, White))

    import chess.validation.CheckDetector
    CheckDetector.isInCheck(finalState.board, Black) shouldBe true
  }
}
