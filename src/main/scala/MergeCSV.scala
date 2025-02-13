object MergeCSV {

  def main(args: Array[String]): Unit = {
    val inputDir = ""
    val outputPath = ""

    import org.apache.spark.sql.SparkSession
    import org.apache.hadoop.fs.{FileSystem, Path}

    val spark = SparkSession.builder()
      .appName("MergeCSV")
      .master("local[*]")
      .getOrCreate()

    val fs = FileSystem.get(spark.sparkContext.hadoopConfiguration)
    val files = fs.listStatus(new Path(inputDir))
      .filter(_.getPath.getName.endsWith(".csv"))
      .map(_.getPath.toString)
      .sorted

    val df = files.map(file => {
      spark.read
        .option("header", "false")
        .option("inferSchema", "true")
        .csv(file)
    }).reduce(_ union _)

    df.coalesce(1)
      .write
      .option("header", "false")
      .mode("overwrite")
      .csv(outputPath)

    println(s"Merged CSV saved to $outputPath")
  }
}
