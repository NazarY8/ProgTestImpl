package chess.validation

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import chess.model._
import chess.model.Color.{White, Black}
import chess.model.PieceType._

/**
 * Tests for the main move validator.
 */
class MoveValidatorSpec extends AnyFlatSpec with Matchers {

  private val initialState = GameState.initial

  "MoveValidator" should "accept valid opening move e2-e4" in {
    val move = Move(Position(4, 6), Position(4, 4))
    MoveValidator.validate(initialState, move) shouldBe a[MoveResult.Valid]
  }

  it should "reject move from empty square" in {
    val move = Move(Position(4, 4), Position(4, 3))
    MoveValidator.validate(initialState, move) shouldBe a[MoveResult.Invalid]
  }

  it should "reject move of opponent's piece" in {
    val move = Move(Position(4, 1), Position(4, 3))
    MoveValidator.validate(initialState, move) shouldBe a[MoveResult.Invalid]
  }

  it should "reject capturing own piece" in {
    val state = GameState(
      Board(Map(
        Position(0, 7) -> Piece(Rook, White),
        Position(0, 6) -> Piece(Pawn, White),
        Position(4, 7) -> Piece(King, White),
        Position(4, 0) -> Piece(King, Black)
      )),
      White
    )
    val move = Move(Position(0, 7), Position(0, 6))
    MoveValidator.validate(state, move) shouldBe a[MoveResult.Invalid]
  }

  it should "reject move that leaves own king in check" in {
    val state = GameState(
      Board(Map(
        Position(4, 7) -> Piece(King, White),
        Position(4, 6) -> Piece(Rook, White),
        Position(4, 0) -> Piece(Rook, Black),
        Position(0, 0) -> Piece(King, Black)
      )),
      White
    )
    val move = Move(Position(4, 6), Position(3, 6))
    MoveValidator.validate(state, move) shouldBe a[MoveResult.Invalid]
  }

  it should "detect check on opponent after move" in {
    val state = GameState(
      Board(Map(
        Position(4, 7) -> Piece(King, White),
        Position(0, 1) -> Piece(Rook, White),
        Position(4, 0) -> Piece(King, Black)
      )),
      White
    )
    val move = Move(Position(0, 1), Position(0, 0))
    val result = MoveValidator.validate(state, move)
    result match {
      case MoveResult.Valid(_, isCheck) => isCheck shouldBe true
      case _ => fail("Expected valid move")
    }
  }

  it should "switch player after valid move" in {
    val move = Move(Position(4, 6), Position(4, 4))
    val result = MoveValidator.validate(initialState, move)
    result match {
      case MoveResult.Valid(newState, _) => newState.currentPlayer shouldBe Black
      case _ => fail("Expected valid move")
    }
  }

  it should "reject rook move when path is blocked" in {
    val move = Move(Position(0, 7), Position(0, 5))
    MoveValidator.validate(initialState, move) shouldBe a[MoveResult.Invalid]
  }

  it should "allow knight to jump over pieces" in {
    val move = Move(Position(1, 7), Position(2, 5))
    MoveValidator.validate(initialState, move) shouldBe a[MoveResult.Valid]
  }

  it should "allow capturing opponent piece" in {
    val state = GameState(
      Board(Map(
        Position(4, 7) -> Piece(King, White),
        Position(3, 3) -> Piece(Rook, White),
        Position(3, 0) -> Piece(Rook, Black),
        Position(0, 0) -> Piece(King, Black)
      )),
      White
    )
    val move = Move(Position(3, 3), Position(3, 0))
    val result = MoveValidator.validate(state, move)
    result match {
      case MoveResult.Valid(newState, _) =>
        newState.board.pieceAt(Position(3, 0)) shouldBe Some(Piece(Rook, White))
      case _ => fail("Expected valid capture")
    }
  }
}
