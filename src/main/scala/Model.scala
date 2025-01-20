import scala.io.Source

//nodes: KP
//elements: Dreiecke
//charges: aus der pqr-Datei einlesen
//params: [εΩ, εΣ, ε∞, λ] | Standardwerte: Seq(2.0, 78.0, 1.8, 20.0)
case class Model(
                //nodes
                elements: Seq[Triangle],
                charges: Seq[Charge] = Seq(),
                params: Params = Params()
                )

case class Params(
                   εΩ: Double = 2.0,
                   εΣ: Double = 78.0,
                   εinf: Double = 1.8,    //Syntaxpeoblem mit ∞
                   λ: Double = 20.0
                 )

case class Charge(
                 pos: (Double, Double, Double),
                 value: Double
                 )



//val exampleModel = Model(
//  elements = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"),
//  charges = PqrReader.readPqr("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-macro.pqr"),
//  params = Params(λ = 4.0)  //einzelen Werte von params überschrieben oder halt nicht
//)



object PqrReader {

  /**
   * Reads a PQR file and returns a sequence of charges.
   * @param filePath Path to the PQR file.
   * @return Seq[Charge] containing all charges with non-zero values.
   */
  def readPqr(filePath: String): Seq[Charge] = {
    // Open the file and process each line
    val charges = Source.fromFile(filePath).getLines().flatMap { line =>
      // Skip lines that don't start with "ATOM"
      if (!line.startsWith("ATOM")) None
      else {
        // Split the line into parts, assuming fixed-width format for PQR
        try {
          val x = line.substring(30, 38).trim.toDouble // Spalte 31-38
          val y = line.substring(38, 46).trim.toDouble // Spalte 39-46
          val z = line.substring(46, 54).trim.toDouble // Spalte 47-54
          val charge = line.substring(54, 62).trim.toDouble // Spalte 55-62

          // Skip charges with zero value
          if (charge == 0.0) None
          else Some(Charge((x, y, z), charge))
        } catch {
          case _: Throwable => None // Handle malformed lines gracefully
        }
      }
    }.toSeq // Convert to Seq

    charges
  }

  // Example usage
  def main(args: Array[String]): Unit = {
    val filePath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-macro.pqr"
    val charges = readPqr(filePath)

    // Print the first 5 charges
    charges.take(5).foreach(println)
    println(s"Total charges: ${charges.size}")
  }
}

