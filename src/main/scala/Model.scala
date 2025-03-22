import scala.io.Source

//nodes: KP
//elements: Dreiecke
//charges: aus der pqr-Datei einlesen
//params: [εΩ, εΣ, ε∞, λ] | Standardwerte: Array(2.0, 78.0, 1.8, 20.0)
case class Model(
                //nodes
                elements: Array[Triangle],
                charges: Array[Charge] = Array(),
                params: Params = Params()
                )

case class Params(
                   εΩ: Double = 2.0,
                   εΣ: Double = 78.0,
                   εinf: Double = 1.8,    //Syntaxproblem mit ∞
                   λ: Double = 20.0
                 )

case class Charge(
                 pos: Array[Double],
                 value: Double
                 )



//val exampleModel = Model(
//  elements = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"),
//  charges = PqrReader.readPqr("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-macro.pqr"),
//  params = Params(λ = 4.0)  //einzelen Werte von params überschrieben oder halt nicht
//)

object PqrReader {

  def readPqr(filePath: String): Array[Charge] = {
    val charges = Source.fromFile(filePath).getLines().flatMap { line =>
      if (!line.startsWith("ATOM")) None
      else {
        try {
          val parts = line.trim.split("\\s+")

          val x = parts(5).toDouble
          val y = parts(6).toDouble
          val z = parts(7).toDouble
          val charge = parts(8).toDouble

          if (charge == 0.0) None
          else Some(Charge(Array(x, y, z), charge))
        } catch {
          case e: Throwable => None
        }
      }
    }
    charges.toArray
  }

  def main(args: Array[String]): Unit = {
    //Beispiel:
    val filePath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k\\1c4k-macro.pqr"
    //val filePath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\born\\ca.pqr"
    val charges = readPqr(filePath)
    charges.take(5).foreach(println)
    println(s"Total charges: ${charges.size}")
  }
}

