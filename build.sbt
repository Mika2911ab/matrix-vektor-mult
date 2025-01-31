ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.12.19"

unmanagedBase := baseDirectory.value / "lib"

lazy val root = (project in file("."))
  .settings(
    name := "Thesis",
  )

libraryDependencies ++= Seq(
  "org.apache.spark" %% "spark-core" % "3.0.1",
  "org.apache.spark" %% "spark-sql" % "3.0.1",
  "org.apache.spark" %% "spark-mllib" % "3.0.1",
  "org.apache.commons" % "commons-math3" % "3.6.1"
)
