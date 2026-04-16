package chess

import chess.game.GameEngine
import com.whitehatgaming.UserInputFile

object Main {

  def main(args: Array[String]): Unit = {
    if (args.isEmpty) {
      println("Usage: chess.Main <path-to-moves-file>")
      sys.exit(1)
    }

    val filePath = args(0)

    val input = new UserInputFile(filePath)

    GameEngine.run(input)
  }
}
