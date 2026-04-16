package chess.validation

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import chess.model._
import chess.model.Color.{White, Black}
import chess.model.PieceType._

/**
 * Tests for check detection (is the king under attack).
 */
class CheckDetectorSpec extends AnyFlatSpec with Matchers {

  "isInCheck" should "detect check by rook" in {
    val board = Board(Map(
      Position(4, 0) -> Piece(King, Black),
      Position(4, 7) -> Piece(Rook, White)
    ))
    CheckDetector.isInCheck(board, Black) shouldBe true
  }

  it should "not detect check when path is blocked" in {
    val board = Board(Map(
      Position(4, 0) -> Piece(King, Black),
      Position(4, 3) -> Piece(Pawn, Black),
      Position(4, 7) -> Piece(Rook, White)
    ))
    CheckDetector.isInCheck(board, Black) shouldBe false
  }

  it should "detect check by bishop" in {
    val board = Board(Map(
      Position(4, 4) -> Piece(King, White),
      Position(6, 6) -> Piece(Bishop, Black)
    ))
    CheckDetector.isInCheck(board, White) shouldBe true
  }

  it should "detect check by queen diagonally" in {
    val board = Board(Map(
      Position(4, 0) -> Piece(King, Black),
      Position(7, 3) -> Piece(Queen, White)
    ))
    CheckDetector.isInCheck(board, Black) shouldBe true
  }

  it should "detect check by knight" in {
    val board = Board(Map(
      Position(4, 4) -> Piece(King, White),
      Position(5, 2) -> Piece(Knight, Black)
    ))
    CheckDetector.isInCheck(board, White) shouldBe true
  }

  it should "detect check by pawn" in {
    val board = Board(Map(
      Position(4, 4) -> Piece(King, White),
      Position(5, 3) -> Piece(Pawn, Black)
    ))
    CheckDetector.isInCheck(board, White) shouldBe true
  }

  it should "not detect check from pawn moving backward" in {
    val board = Board(Map(
      Position(4, 4) -> Piece(King, White),
      Position(5, 5) -> Piece(Pawn, Black)
    ))
    CheckDetector.isInCheck(board, White) shouldBe false
  }

  it should "return false when king is safe" in {
    CheckDetector.isInCheck(Board.initial, White) shouldBe false
    CheckDetector.isInCheck(Board.initial, Black) shouldBe false
  }

  it should "detect discovered check" in {
    val board = Board(Map(
      Position(4, 0) -> Piece(King, Black),
      Position(4, 4) -> Piece(Rook, White),
      Position(0, 0) -> Piece(King, White)
    ))
    CheckDetector.isInCheck(board, Black) shouldBe true
  }
}
