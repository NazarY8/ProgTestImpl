package chess.model

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import chess.model.Color.{White, Black}
import chess.model.PieceType._

/**
 * Tests for the chess board (Board).
 */
class BoardSpec extends AnyFlatSpec with Matchers {

  "Board.initial" should "have 32 pieces" in {
    Board.initial.pieces.size shouldBe 32
  }

  it should "have 16 white pieces and 16 black pieces" in {
    Board.initial.allPiecesOf(White).size shouldBe 16
    Board.initial.allPiecesOf(Black).size shouldBe 16
  }

  it should "have white king at e1" in {
    Board.initial.pieceAt(Position(4, 7)) shouldBe Some(Piece(King, White))
  }

  it should "have black king at e8" in {
    Board.initial.pieceAt(Position(4, 0)) shouldBe Some(Piece(King, Black))
  }

  it should "have white pawns on rank 2" in {
    (0 to 7).foreach { col =>
      Board.initial.pieceAt(Position(col, 6)) shouldBe Some(Piece(Pawn, White))
    }
  }

  it should "have black pawns on rank 7" in {
    (0 to 7).foreach { col =>
      Board.initial.pieceAt(Position(col, 1)) shouldBe Some(Piece(Pawn, Black))
    }
  }

  it should "have empty squares in the middle" in {
    for {
      row <- 2 to 5
      col <- 0 to 7
    } Board.initial.pieceAt(Position(col, row)) shouldBe None
  }

  //movement tests
  "movePiece" should "move a piece and clear the source square" in {
    val move = Move(Position(4, 6), Position(4, 4))
    val newBoard = Board.initial.movePiece(move)

    newBoard.pieceAt(Position(4, 6)) shouldBe None
    newBoard.pieceAt(Position(4, 4)) shouldBe Some(Piece(Pawn, White))
  }

  it should "capture opponent piece on destination" in {
    val board = Board(Map(
      Position(0, 0) -> Piece(Rook, White),
      Position(0, 7) -> Piece(Rook, Black)
    ))
    val newBoard = board.movePiece(Move(Position(0, 0), Position(0, 7)))

    newBoard.pieces.size shouldBe 1
    newBoard.pieceAt(Position(0, 7)) shouldBe Some(Piece(Rook, White))
  }

  "isPathClear" should "return true when no pieces in the way" in {
    val board = Board(Map(
      Position(0, 0) -> Piece(Rook, White)
    ))
    board.isPathClear(Position(0, 0), Position(0, 7)) shouldBe true
  }

  it should "return false when a piece blocks the path" in {
    val board = Board(Map(
      Position(0, 0) -> Piece(Rook, White),
      Position(0, 3) -> Piece(Pawn, Black)
    ))
    board.isPathClear(Position(0, 0), Position(0, 7)) shouldBe false
  }

  it should "return true for adjacent moves" in {
    Board.initial.isPathClear(Position(0, 0), Position(0, 1)) shouldBe true
  }

  "positionsBetween" should "return correct squares for vertical move" in {
    val board = Board.initial
    board.positionsBetween(Position(0, 0), Position(0, 4)) shouldBe List(
      Position(0, 1), Position(0, 2), Position(0, 3)
    )
  }

  it should "return correct squares for diagonal move" in {
    val board = Board.initial
    board.positionsBetween(Position(0, 0), Position(3, 3)) shouldBe List(
      Position(1, 1), Position(2, 2)
    )
  }

  "findKing" should "find white king on initial board" in {
    Board.initial.findKing(White) shouldBe Some(Position(4, 7))
  }

  it should "find black king on initial board" in {
    Board.initial.findKing(Black) shouldBe Some(Position(4, 0))
  }
}
