object MergeCSV {

  def main(args: Array[String]): Unit = {
    import org.apache.spark.sql.SparkSession
    import org.apache.hadoop.fs.{FileSystem, Path}

    // SparkSession erstellen
    val spark = SparkSession.builder()
      .appName("MergeCSV")
      .master("local[*]") // Lokaler Modus
      .getOrCreate()

    // Alle Dateien aus dem Verzeichnis holen und sortieren
    val inputDir = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\Vqmol"
    val fs = FileSystem.get(spark.sparkContext.hadoopConfiguration)
    val files = fs.listStatus(new Path(inputDir))
      .filter(_.getPath.getName.endsWith(".csv")) // Nur CSV-Dateien
      .map(_.getPath.toString)
      .sorted // Alphabetische Sortierung (natürlich)

    // Dateien einzeln laden und zusammenfügen
    val df = files.map(file => {
      spark.read
        .option("header", "false") // Kein Header
        .option("inferSchema", "true")
        .csv(file)
    }).reduce(_ union _)

    // Output-Pfad
    val outputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\MergedVqmol"
    df.coalesce(1)
      .write
      .option("header", "false") // Kein Header schreiben
      .mode("overwrite") // Überschreibt bestehende Dateien
      .csv(outputPath)

    println(s"Merged CSV saved to $outputPath")
  }
}
