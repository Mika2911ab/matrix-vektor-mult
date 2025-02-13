import scala.io.Source
import scala.util.matching.Regex
import scala.math._
import java.nio.{ByteBuffer, ByteOrder}
import java.nio.file.{Files, Paths}

case class Triangle(
                     x: Array[Double],
                     y: Array[Double],
                     z: Array[Double],
                     nVector: Array[Double],
                     xi: Array[Double],
                     distorig: Double
)

object TriangleProps{
  def xi(
        x: Array[Double],
        y: Array[Double],
        z: Array[Double]
        ): Array[Double] = {
    Array(
      (x(0) + y(0) + z(0))/3,
      (x(1) + y(1) + z(1))/3,
      (x(2) + y(2) + z(2))/3
    )
  }

  def nVec(
            x: Array[Double],
            y: Array[Double],
            z: Array[Double]
          ): Array[Double] = {

    val vectorA = Array(y(0) - x(0), y(1) - x(1), y(2) - x(2))
    val vectorB = Array(z(0) - x(0), z(1) - x(1), z(2) - x(2))
    val normalVector = Array(
      vectorA(1) * vectorB(2) - vectorA(2) * vectorB(1),
      vectorA(2) * vectorB(0) - vectorA(0) * vectorB(2),
      vectorA(0) * vectorB(1) - vectorA(1) * vectorB(0)
    )
    val magnitude = math.sqrt(
      normalVector(0) * normalVector(0) +
        normalVector(1) * normalVector(1) +
        normalVector(2) * normalVector(2)
    )
    Array(normalVector(0) / magnitude, normalVector(1) / magnitude, normalVector(2) / magnitude)
  }

  def distorig(
                x: Array[Double],
                y: Array[Double],
                z: Array[Double]
              ): Double = {
    val left = Array(
      y(0) - x(0),
      y(1) - x(1),
      y(2) - x(2)
    )
    val right = Array(
      z(0) - x(0),
      z(1) - x(1),
      z(2) - x(2)
    )
    val normal = Math.cross(left, right)
    val vnorm = Math.norm(normal)
    val normal2 = Array(
      normal(0) / vnorm,
      normal(1) / vnorm,
      normal(2) / vnorm
    )
    Math.dot(normal2, x)
  }
}

object BinarySTLParser {
  //Einlesen von STL Datein (nicht ascii.stl!).
  //Ausgabe: Seq[Triangle]
  def readBinarySTL(filePath: String): Seq[Triangle] = {
    val fileBytes = Files.readAllBytes(Paths.get(filePath))
    val buffer = ByteBuffer.wrap(fileBytes).order(ByteOrder.LITTLE_ENDIAN)

    buffer.position(80)

    val numTriangles = buffer.getInt()

    val triangles = (0 until numTriangles).map { _ =>
      val normal = Array(
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )

      val vertex1 = Array(
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )
      val vertex2 = Array(
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )
      val vertex3 = Array(
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )

      buffer.getShort()


      //NormalenVektor (normiert)
      val nVec = TriangleProps.nVec(vertex1, vertex2, vertex3)
      //xi/center
      val xi = TriangleProps.xi(vertex1, vertex2, vertex3)
      //distorig
      val distorig = TriangleProps.distorig(vertex1, vertex2, vertex3)

      Triangle(vertex1, vertex2, vertex3, nVec, xi, distorig)
    }

    triangles
  }

  def main(args: Array[String]): Unit = {
    val filePath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"

    val triangles = readBinarySTL(filePath)
    println(s"Parsed ${triangles.length} triangles")
    triangles.take(5).foreach(println)
  }
}

