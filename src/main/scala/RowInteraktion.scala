import org.apache.spark.sql.{DataFrame, Dataset, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.{SparkConf, SparkContext}

//Matrixelemete
case class RowData(rowIndex: Int, rowValue: Triangle)

class RowMatrix(
                 rowElems: Seq[Triangle],
                 val colElems: Seq[Triangle],
                 val func: (Triangle, Triangle) => Double
               )  extends Serializable {
  val spark: SparkSession = SparkSession.builder()
    .appName("SparkInteraktionsmatrix")
    .master("local[*]")
    .getOrCreate()

  import spark.implicits._

  //  val colDS: Dataset[ColInfo] = colElems.zipWithIndex.map { case (value, index) => (index, value) }.toDS().map {
  //    case (col, colVal) => ColInfo(col, colVal)
  //  }

  val rowDS: Dataset[RowData] = rowElems.zipWithIndex.map { case (rowValue, rowIndex) =>
      RowData(rowIndex, rowValue)
    }.toDS()

  //Brauch ich eigentlich nicht (???)
//  def get(rowIndex: Int, colIndex: Int): Double = {
//    val rowValue = rowElems(rowIndex)
//    val colValue = colElems(colIndex)
//    func(rowValue, colValue)
//  }
}


object rowMult {
  def rowMatrixVectorMult(
                           rowMatrix: RowMatrix,
                           vector: Seq[Double],
                           outputPath: String
                         ): Unit = {
    val spark = rowMatrix.spark
    import spark.implicits._

    //Vector und Spalten auf alle Worker verteilen
    val vectorBroadcast = spark.sparkContext.broadcast(vector)


    val resultVector: Dataset[Double] = rowMatrix.rowDS.mapPartitions { partition =>
      val colValues = rowMatrix.colElems
      val vecValues = vectorBroadcast.value
      partition.map { row =>
        val rowValue = row.rowValue
        colValues.zip(vecValues).map { case (colValue, vecValue) =>
          rowMatrix.func(rowValue, colValue) * vecValue
        }.sum
      }
    }
    resultVector.show()
    resultVector
      //.coalesce(1)
      .toDF("result")
      .write
      .csv(outputPath)
  }
}
