import org.apache.spark.sql.{DataFrame, Dataset, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.{SparkConf, SparkContext}
import scala.math._

object CalcRMSE {

  def RMSEwithPaths (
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
      .toDF("First")

    val secondDF = spark.read
      .option("header", "true")
      .csv(secondPath)
      .toDF("Second")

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

  def RMSEwithSequences(
                         firstSeq: Seq[Double],
                         secondSeq: Seq[Double]
                       ): Double = {
    val spark: SparkSession = SparkSession.builder()
      .appName("CalcRMSE")
      .master("local[*]")
      .getOrCreate()
    import spark.implicits._

    if (firstSeq.length != secondSeq.length) {
      throw new IllegalArgumentException("Beide Sequenzen müssen die gleiche Länge haben!")
    }

    val firstDF = firstSeq.toDF("First").withColumn("id", monotonically_increasing_id())
    val secondDF = secondSeq.toDF("Second").withColumn("id", monotonically_increasing_id())

    val mse = firstDF
      .join(secondDF, "id")
      .withColumn("squaredError", pow(col("First") - col("Second"), 2))
      .agg(avg("squaredError").as("mse"))
      .collect()
      .head
      .getAs[Double]("mse")

    val rmse = math.sqrt(mse)

    // Ausgabe
    println("---------------------------------------------------------------------------------------------------------")
    println("")
    println(s"RMSE: $rmse")
    println("")
    println("---------------------------------------------------------------------------------------------------------")

    rmse
  }


  def main(args: Array[String]): Unit = {
    val APath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\u\\u_2lzx5k_i200_l1e-10.csv"
    val BPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\NESSie_Solve_Outputs\\NESSie_u.csv"

    val rmse = CalcRMSE.RMSEwithPaths(APath, BPath)

    println("RMSE: " + rmse)
  }
}
