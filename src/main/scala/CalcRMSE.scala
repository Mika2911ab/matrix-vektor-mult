import org.apache.spark.sql.{DataFrame, Dataset, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.{SparkConf, SparkContext}
import scala.math._

object CalcRMSE {

  def RMSE (
           firstPath: String,
           secondPath: String
           ): Double = {
    val spark: SparkSession = SparkSession.builder()
      .appName("CalcRMSE")
      .master("local[*]")
      .getOrCreate()
    import spark.implicits._

    val firstDF = spark.read
      .option("header", "true")
      .csv(firstPath)
      .toDF("Spark")

    val secondDF = spark.read
      .option("header", "true")
      .csv(secondPath)
      .toDF("Julia")

    val firstWithIndex = firstDF.withColumn("id", monotonically_increasing_id())
    val secondWithIndex = secondDF.withColumn("id", monotonically_increasing_id())

    val mse = firstWithIndex
      .join(secondWithIndex, "id")
      .withColumn("calc", (col("First") - col("Second")) *
        (col("First") - col("Second")))
      .agg(avg("calc").as("mse"))
      .collect()
      .head
      .getAs[Double]("mse")

    val rmse = scala.math.sqrt(mse)

    println("---------------------------------------------------------------------------------------------------------")
    println("")
    println(s"RMSE: $rmse")
    println("")
    println("---------------------------------------------------------------------------------------------------------")
    rmse
  }
}
