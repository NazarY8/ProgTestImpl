package chess.validation

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks
import org.scalacheck.Gen
import chess.model._
import chess.model.Color.{White, Black}
import chess.model.PieceType._

/**
 * Property-based tests - we generate RANDOM data and check INVARIANTS.
 *
 * Unlike regular tests (specific values), here ScalaCheck generates
 * hundreds of random moves and checks that rules ALWAYS hold.
 */
class PropertyBasedSpec extends AnyFlatSpec with Matchers with ScalaCheckPropertyChecks {

  private val posGen: Gen[Position] = for {
    col <- Gen.choose(0, 7)
    row <- Gen.choose(0, 7)
  } yield Position(col, row)

  private val moveGen: Gen[Move] = for {
    from <- posGen
    to <- posGen
    if from != to
  } yield Move(from, to)

  private val emptyBoard = Board(Map.empty)

  "Pawn" should "never move backward (property-based)" in {
    val whitePawn = Piece(Pawn, White)
    forAll(Gen.choose(0, 7), Gen.choose(0, 6)) { (col, fromRow) =>
      forAll(Gen.choose(fromRow + 1, 7)) { toRow =>
        PieceMoveValidator.isValidMoveShape(
          whitePawn, Move(Position(col, fromRow), Position(col, toRow)), emptyBoard
        ) shouldBe false
      }
    }
  }

  it should "never move backward for black (property-based)" in {
    val blackPawn = Piece(Pawn, Black)
    forAll(Gen.choose(0, 7), Gen.choose(1, 7)) { (col, fromRow) =>
      forAll(Gen.choose(0, fromRow - 1)) { toRow =>
        PieceMoveValidator.isValidMoveShape(
          blackPawn, Move(Position(col, fromRow), Position(col, toRow)), emptyBoard
        ) shouldBe false
      }
    }
  }

  "Knight" should "always move in L-shape (property-based)" in {
    val knight = Piece(Knight, White)
    forAll(moveGen) { move =>
      val valid = PieceMoveValidator.isValidMoveShape(knight, move, emptyBoard)
      val isLShape =
        (move.absDeltaCol == 2 && move.absDeltaRow == 1) ||
          (move.absDeltaCol == 1 && move.absDeltaRow == 2)
      valid shouldBe isLShape
    }
  }

  "King" should "never move more than 1 square (property-based)" in {
    val king = Piece(King, White)
    forAll(moveGen) { move =>
      if (move.absDeltaCol > 1 || move.absDeltaRow > 1) {
        PieceMoveValidator.isValidMoveShape(king, move, emptyBoard) shouldBe false
      }
    }
  }

  "Bishop" should "only move diagonally (property-based)" in {
    val bishop = Piece(Bishop, White)
    forAll(moveGen) { move =>
      val valid = PieceMoveValidator.isValidMoveShape(bishop, move, emptyBoard)
      val isDiagonal = move.absDeltaCol == move.absDeltaRow
      valid shouldBe isDiagonal
    }
  }

  "Rook" should "only move in straight lines (property-based)" in {
    val rook = Piece(Rook, White)
    forAll(moveGen) { move =>
      val valid = PieceMoveValidator.isValidMoveShape(rook, move, emptyBoard)
      val isStraight = move.deltaCol == 0 || move.deltaRow == 0
      valid shouldBe isStraight
    }
  }

  "Any move" should "be invalid when moving to the same square" in {
    forAll(posGen) { pos =>
      val move = Move(pos, pos)
      val state = GameState(
        Board(Map(pos -> Piece(King, White), Position(0, 0) -> Piece(King, Black))),
        White
      )
      MoveValidator.validate(state, move) shouldBe a[MoveResult.Invalid]
    }
  }
}
