import scala.io.Source
import scala.util.matching.Regex
import scala.math._
import java.nio.{ByteBuffer, ByteOrder}
import java.nio.file.{Files, Paths}

case class Triangle(
                     x: (Double, Double, Double),
                     y: (Double, Double, Double),
                     z: (Double, Double, Double),
                     nVector: (Double, Double, Double),
                     xi: (Double, Double, Double),
                     distorig: Double
)


object TriangleProps{
  def xi(
        x: (Double, Double, Double),
        y: (Double, Double, Double),
        z: (Double, Double, Double)
        ): (Double, Double, Double) = {
    (
      (x._1 + y._1 + z._1)/3,
      (x._2 + y._2 + z._2)/3,
      (x._3 + y._3 + z._3)/3
    )
  }

  def nVec(
            x: (Double, Double, Double),
            y: (Double, Double, Double),
            z: (Double, Double, Double)
          ): (Double, Double, Double) = {

    val vectorA = (y._1 - x._1, y._2 - x._2, y._3 - x._3)
    val vectorB = (z._1 - x._1, z._2 - x._2, z._3 - x._3)
    val normalVector = (
      vectorA._2 * vectorB._3 - vectorA._3 * vectorB._2,
      vectorA._3 * vectorB._1 - vectorA._1 * vectorB._3,
      vectorA._1 * vectorB._2 - vectorA._2 * vectorB._1
    )
    val magnitude = math.sqrt(
      normalVector._1 * normalVector._1 +
        normalVector._2 * normalVector._2 +
        normalVector._3 * normalVector._3
    )
    (normalVector._1 / magnitude, normalVector._2 / magnitude, normalVector._3 / magnitude)
  }

  def distorig(
                x: (Double, Double, Double),
                y: (Double, Double, Double),
                z: (Double, Double, Double)
              ): Double = {
    val left = (
      y._1 - x._1,
      y._2 - x._2,
      y._3 - x._3
    )
    val right = (
      z._1 - x._1,
      z._2 - x._2,
      z._3 - x._3
    )
    val normal = Math.cross(left, right)
    val vnorm = Math.norm(normal)
    val normal2 = (
      normal._1 / vnorm,
      normal._2 / vnorm,
      normal._3 / vnorm
    )
    Math.dot(normal2, x)
  }
}



object BinarySTLParser {
  //Einlesen von STL Datein (nicht ascii.stl).
  //Ausgabe: Seq[Triangle]
  def readBinarySTL(filePath: String): Seq[Triangle] = {
    val fileBytes = Files.readAllBytes(Paths.get(filePath))
    val buffer = ByteBuffer.wrap(fileBytes).order(ByteOrder.LITTLE_ENDIAN)

    // Skip the 80-byte header
    buffer.position(80)

    // Read the number of triangles
    val numTriangles = buffer.getInt()

    val triangles = (0 until numTriangles).map { _ =>
      // Read normal vector
      val normal = (
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )

      // Read vertices
      val vertex1 = (
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )
      val vertex2 = (
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )
      val vertex3 = (
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble,
        buffer.getFloat().toDouble
      )

      // Skip the 2-byte attribute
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
    triangles.take(5).foreach(println) // Die ersten 5 Dreiecke anzeigen
  }
}


//Fix: Arbeitet noch mit Some(nVector)
//object ASCIISTLParser {
//  //facet normal Double Double Double
//  private val facetNormalPattern: Regex = """facet normal\s+([-.\d]+)\s+([-.\d]+)\s+([-.\d]+)""".r
//  //vertex Double Double Double
//  private val vertexPattern: Regex = """vertex\s+([-.\d]+)\s+([-.\d]+)\s+([-.\d]+)""".r
//
//
//
//  def readASCIISTL(filePath: String): Seq[Triangle] = {
//    val source = Source.fromFile(filePath)
//    val lines = source.getLines()
//
//    val triangles = collection.mutable.ArrayBuffer[Triangle]()                  //Speicher aller Dreiecke
//    var currentNormal: Option[(Double, Double, Double)] = None                  //aktuelle Normale
//    var vertices = collection.mutable.ArrayBuffer[(Double, Double, Double)]()   //aktuelle Eckpunkte
//
//    lines.foreach { line =>
//      line.trim match {
//        case facetNormalPattern(nx, ny, nz) =>  //Normalenvektor
//          currentNormal = Some((nx.toDouble, ny.toDouble, nz.toDouble))
//        case vertexPattern(vx, vy, vz) =>       //Eckpunkte
//          vertices.append((vx.toDouble, vy.toDouble, vz.toDouble))
//        case "endfacet" =>                      //Dreieck vollständig
//          if (vertices.size == 3) {
//            val triangle = Triangle(vertices(0), vertices(1), vertices(2)).copy(nVector = currentNormal)
//            triangles.append(triangle)
//          }
//          vertices.clear()
//        case _ =>
//      }
//    }
//
//    source.close()
//    triangles.toSeq
//  }
//
//  def main(args: Array[String]): Unit = {
//    val filePath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.ascii.stl"
//
//    val triangles = readASCIISTL(filePath)
//    println(s"Parsed ${triangles.length} triangles")
//    triangles.take(5).foreach(println) //Die ersten 5 Dreiecke anzeigen
//  }
//}

