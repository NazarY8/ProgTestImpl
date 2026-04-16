lazy val root = (project in file("."))
  .settings(
    name := "chess-game",
    version := "1.0.0",
    scalaVersion := "2.13.16",

    // Provided library (userinput.jar)
    Compile / unmanagedJars += baseDirectory.value / "libs" / "userinput.jar",

    // Test dependencies
    libraryDependencies ++= Seq(
      "org.scalatest"  %% "scalatest"  % "3.2.19" % Test,
      "org.scalatestplus" %% "scalacheck-1-18" % "3.2.19.0" % Test
    ),

    // Main class
    Compile / mainClass := Some("chess.Main")
  )
