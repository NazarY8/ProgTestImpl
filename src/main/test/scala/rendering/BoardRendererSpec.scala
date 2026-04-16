package chess.rendering

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import chess.model.Board

/**
 * Tests for ASCII board rendering.
 */
class BoardRendererSpec extends AnyFlatSpec with Matchers {

  "BoardRenderer" should "render initial board with correct dimensions" in {
    val output = BoardRenderer.render(Board.initial)
    val lines = output.split("\n")

    lines.head should include("a")
    lines.head should include("h")
  }

  it should "show white pieces in uppercase on rank 1" in {
    val output = BoardRenderer.render(Board.initial)
    output should include("| R | N | B | Q | K | B | N | R |")
  }

  it should "show black pieces in lowercase on rank 8" in {
    val output = BoardRenderer.render(Board.initial)
    output should include("| r | n | b | q | k | b | n | r |")
  }

  it should "show empty board correctly" in {
    val output = BoardRenderer.render(Board(Map.empty))
    output should not include "R"
    output should not include "r"
  }
}
