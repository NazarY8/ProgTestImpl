package chess.validation

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import chess.model._
import chess.model.Color.{White, Black}
import chess.model.PieceType._

/**
 * Tests for move shape (geometry) for each piece type.
 */
class PieceMoveValidatorSpec extends AnyFlatSpec with Matchers {

  private val emptyBoard = Board(Map.empty)

  private def validate(piece: Piece, from: Position, to: Position, board: Board = emptyBoard): Boolean =
    PieceMoveValidator.isValidMoveShape(piece, Move(from, to), board)

  "King" should "move one square in any direction" in {
    val king = Piece(King, White)
    val from = Position(4, 4)

    validate(king, from, Position(4, 3)) shouldBe true
    validate(king, from, Position(4, 5)) shouldBe true
    validate(king, from, Position(3, 4)) shouldBe true
    validate(king, from, Position(5, 4)) shouldBe true
    validate(king, from, Position(3, 3)) shouldBe true
    validate(king, from, Position(5, 5)) shouldBe true
  }

  it should "not move more than one square" in {
    val king = Piece(King, White)
    validate(king, Position(4, 4), Position(4, 2)) shouldBe false
    validate(king, Position(4, 4), Position(6, 6)) shouldBe false
  }

  "Rook" should "move horizontally" in {
    val rook = Piece(Rook, White)
    validate(rook, Position(0, 0), Position(7, 0)) shouldBe true
  }


  it should "move vertically" in {
    val rook = Piece(Rook, White)
    validate(rook, Position(0, 0), Position(0, 7)) shouldBe true
  }

  it should "not move diagonally" in {
    val rook = Piece(Rook, White)
    validate(rook, Position(0, 0), Position(3, 3)) shouldBe false
  }

  "Bishop" should "move diagonally" in {
    val bishop = Piece(Bishop, White)
    validate(bishop, Position(2, 0), Position(5, 3)) shouldBe true
    validate(bishop, Position(2, 0), Position(0, 2)) shouldBe true
  }
  it should "not move horizontally or vertically" in {
    val bishop = Piece(Bishop, White)
    validate(bishop, Position(2, 0), Position(2, 5)) shouldBe false
    validate(bishop, Position(2, 0), Position(5, 0)) shouldBe false
  }

  "Queen" should "move horizontally, vertically, and diagonally" in {
    val queen = Piece(Queen, White)
    validate(queen, Position(3, 3), Position(3, 7)) shouldBe true
    validate(queen, Position(3, 3), Position(7, 3)) shouldBe true
    validate(queen, Position(3, 3), Position(6, 6)) shouldBe true
  }

  it should "not move in L-shape" in {
    val queen = Piece(Queen, White)
    validate(queen, Position(3, 3), Position(4, 5)) shouldBe false
  }

  "Knight" should "move in L-shape" in {
    val knight = Piece(Knight, White)
    val from = Position(3, 3)

    validate(knight, from, Position(4, 1)) shouldBe true
    validate(knight, from, Position(5, 2)) shouldBe true
    validate(knight, from, Position(5, 4)) shouldBe true
    validate(knight, from, Position(4, 5)) shouldBe true
    validate(knight, from, Position(2, 5)) shouldBe true
    validate(knight, from, Position(1, 4)) shouldBe true
    validate(knight, from, Position(1, 2)) shouldBe true
    validate(knight, from, Position(2, 1)) shouldBe true
  }

  it should "have exactly 8 valid moves from center" in {
    val knight = Piece(Knight, White)
    val from = Position(3, 3)

    val allPositions = for {
      col <- 0 to 7
      row <- 0 to 7
      if !(col == 3 && row == 3)
    } yield Position(col, row)

    allPositions.count(to => validate(knight, from, to)) shouldBe 8
  }

  it should "not move diagonally or in straight line" in {
    val knight = Piece(Knight, White)
    validate(knight, Position(3, 3), Position(5, 5)) shouldBe false
    validate(knight, Position(3, 3), Position(3, 5)) shouldBe false
  }

  "White Pawn" should "move one square forward" in {
    val pawn = Piece(Pawn, White)
    validate(pawn, Position(4, 5), Position(4, 4)) shouldBe true
  }

  it should "move two squares forward from starting row" in {
    val pawn = Piece(Pawn, White)
    validate(pawn, Position(4, 6), Position(4, 4)) shouldBe true
  }

  it should "not move two squares forward from non-starting row" in {
    val pawn = Piece(Pawn, White)
    validate(pawn, Position(4, 5), Position(4, 3)) shouldBe false
  }

  it should "not move backward" in {
    val pawn = Piece(Pawn, White)
    validate(pawn, Position(4, 5), Position(4, 6)) shouldBe false
  }

  it should "capture diagonally" in {
    val pawn = Piece(Pawn, White)
    val board = Board(Map(Position(5, 4) -> Piece(Pawn, Black)))
    validate(pawn, Position(4, 5), Position(5, 4), board) shouldBe true
  }

  it should "not move diagonally without capture" in {
    val pawn = Piece(Pawn, White)
    validate(pawn, Position(4, 5), Position(5, 4)) shouldBe false
  }

  it should "not move two squares if path is blocked" in {
    val pawn = Piece(Pawn, White)
    val board = Board(Map(Position(4, 5) -> Piece(Pawn, Black)))
    validate(pawn, Position(4, 6), Position(4, 4), board) shouldBe false
  }

  "Black Pawn" should "move one square forward (downward)" in {
    val pawn = Piece(Pawn, Black)
    validate(pawn, Position(4, 2), Position(4, 3)) shouldBe true
  }

  it should "move two squares forward from starting row" in {
    val pawn = Piece(Pawn, Black)
    validate(pawn, Position(4, 1), Position(4, 3)) shouldBe true
  }

  it should "not move backward" in {
    val pawn = Piece(Pawn, Black)
    validate(pawn, Position(4, 3), Position(4, 2)) shouldBe false
  }

  it should "capture diagonally" in {
    val pawn = Piece(Pawn, Black)
    val board = Board(Map(Position(3, 3) -> Piece(Pawn, White)))
    validate(pawn, Position(4, 2), Position(3, 3), board) shouldBe true
  }
}
