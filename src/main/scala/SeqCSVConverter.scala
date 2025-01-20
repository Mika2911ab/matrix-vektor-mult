import java.io.PrintWriter

object SeqCSVConverter {


  //ToDo: vllt effizienter spark zu übergeben, anstatt immer neu zu erstellen
  def readCsvAsSeq(
                    path: String
                  ): Seq[Double] = {
    import org.apache.spark.sql.SparkSession

    val spark = SparkSession.builder()
      .appName("readCsvAsSeq")
      .master("local[*]")
      .getOrCreate()

    val df = spark.read
      .option("header", "false")
      .csv(path)

    df.rdd
      .map(row => row.getString(0).toDouble)
      .collect()
      .toSeq
  }


  //Name der Datei muss im Pfad angegeben werden. z.B.: "C\\Pfad\\Dateiname.csv"
  def writeSeqToCsv(
                     data: Seq[Double],
                     filePath: String
                   ): Unit = {
    val writer = new PrintWriter(filePath)
    try {
      // Write each value in a new line
      data.foreach(value => writer.println(value))
    } finally {
      writer.close()
    }
  }

}
