import org.apache.spark.sql.{DataFrame, Dataset, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.{SparkConf, SparkContext}
import scala.math._

object CalcRMSE {
  val spark: SparkSession = SparkSession.builder()
    .appName("CalcRMSE")
    .master("local[*]")
    .getOrCreate()

  import spark.implicits._

  //Vfun
//  val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\Merged15kVfun\\part-00000-d46e3284-9612-49b2-b287-4c4abf1cabbc-c000.csv"
//  val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\output.csv"

  //Kfun
//  val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\Merged15kKfun\\part-00000-87a58acd-a006-49f5-a840-8d1b85bd26ed-c000.csv"
//  val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\output15kKfun.csv"

  //Umol
//    val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\umol.csv"
//    val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\JuliaUmol.csv"

  //Qmol
//  val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\qmol.csv"
//  val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\JuliaQmol.csv"

  //Kumol
//  val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\MergedKumol\\part-00000-98348e36-361f-4845-86d9-4d272bc51916-c000.csv"
//  val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\Kumol.csv"

  //Kumol
//  val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\MergedVqmol\\part-00000-e2092abb-1263-4b0e-8860-83489d847778-c000.csv"
//  val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\Vqmol.csv"

  //vectorb
  val sparkPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\vectorb.csv"
  val juliaPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\JuliaOutputs\\vectorb.csv"


  def main(args: Array[String]): Unit = {
    val sparkDF = spark.read
      .option("header", "true")
      .csv(sparkPath)
      .toDF("Spark")

    val juliaDF = spark.read
      .option("header", "true")
      .csv(juliaPath)
      .toDF("Julia")

    //small Test
//    val sparkDF = Seq(1.0, 2.0, 3.0, 4.0, 5.0).toDF("Spark")
//    val juliaDF = Seq(1.1, 2.1, 2.9, 4.0, 5.2).toDF("Julia")


    //Index zu den DF hinzufügen um Joinen möglich zu machen
    val sparkWithIndex = sparkDF.withColumn("id", monotonically_increasing_id())
    val juliaWithIndex = juliaDF.withColumn("id", monotonically_increasing_id())

    val mse = sparkWithIndex
      .join(juliaWithIndex, "id")
      .withColumn("calc", (col("Spark") - col("Julia")) *
                                   (col("Spark") - col("Julia")))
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
  }
}
