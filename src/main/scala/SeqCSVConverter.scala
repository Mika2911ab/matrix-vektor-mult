import java.io.PrintWriter
import java.io.File
import scala.io.Source



object SeqCSVConverter {
  def readCsvAsSeq(
                    path: String
                  ): Seq[Double] = {

    val files = new File(path).listFiles
      .filter(_.getName.endsWith(".csv"))
      .sortBy(_.getName)

    files.flatMap(f => Source.fromFile(f).getLines().map(_.toDouble)).toSeq
  }


  //Name der Datei muss im Pfad angegeben werden. z.B.: "C\\Pfad\\Dateiname.csv"
  def writeSeqToCsv(
                     data: Seq[Double],
                     filePath: String
                   ): Unit = {
    val writer = new PrintWriter(filePath)
    try {
      data.foreach(value => writer.println(value))
    } finally {
      writer.close()
    }
  }

  //ohne SPARK!!!!
  def readCSVAsVectorSimple(filePath: String): Seq[Double] = {
    val result = Source.fromFile(filePath).getLines().map(_.toDouble).toList.toSeq
    result
  }
}
