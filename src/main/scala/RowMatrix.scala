import Solve.getClass
import org.apache.spark.sql.{DataFrame, Dataset, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.{SparkConf, SparkContext}
import org.slf4j.LoggerFactory

//Matrixelemete
case class RowData(rowIndex: Int, rowValue: Triangle)

class RowMatrix(
                 rowElems: Array[Triangle],
                 val colElems: Array[Triangle],
                 val func: (Triangle, Triangle) => Double
               )  extends Serializable {
  val spark: SparkSession = SparkSession.builder()
    .appName("SparkInteraktionsmatrix")
    .master("local[*]")
    .getOrCreate()

  import spark.implicits._

//  val rowDS: Dataset[RowData] = rowElems.zipWithIndex.map { case (rowValue, rowIndex) =>
//    RowData(rowIndex, rowValue)
//  }.toDS()

  val rowDS: Dataset[Triangle] = rowElems.toSeq.toDS()

  //Da rowDS = colDS gilt, wird in diesem Fall colDS nicht benötigt.
  //  val colDS: Dataset[ColInfo] = colElems.zipWithIndex.map { case (value, index) => (index, value) }.toDS().map {
  //    case (col, colVal) => ColInfo(col, colVal)
  //  }

  def get(rowIndex: Int, colIndex: Int): Double = {
    val rowValue = rowElems(rowIndex)
    val colValue = colElems(colIndex)
    func(rowValue, colValue)
  }
}


object rowMult {

  val logger = LoggerFactory.getLogger(getClass)

  //Matrix-Vektor_Mult, wobei das Ergebnis automatisch in "outputPath" gespeichert wird
  def rowMatrixVectorMult(
                           rowMatrix: RowMatrix,
                           vector: Array[Double],
                           outputPath: String
                         ): Unit = {

    //val logger = LoggerFactory.getLogger(getClass)

    val spark = rowMatrix.spark
    import spark.implicits._


    //val startTime = System.nanoTime()

    //Vector und Spalten auf alle Worker verteilen
    val vectorBroadcast = spark.sparkContext.broadcast(vector)
    val resultVector: Dataset[Double] = rowMatrix.rowDS.mapPartitions { partition =>
      val colValues = rowMatrix.colElems
      val vecValues = vectorBroadcast.value
      partition.map { row =>
        val rowValue = row
        colValues.zip(vecValues).map { case (colValue, vecValue) =>
          rowMatrix.func(rowValue, colValue) * vecValue
        }.sum
      }
    }

    //    resultVector.count() //Sicherstellen, das resultVector berechnet ist
    //    val endTime = System.nanoTime()
    //    val duration = (endTime - startTime) / 1e9
    //    logger.info(f"[INFO] Mult-Dauer: $duration%.2f sec")

    resultVector.show()
    resultVector
      .toDF("result")
      .write
      .csv(outputPath)
  }


  //Matrix-Vektor-Mult, wobei das Ergbnis als Array[Double] ausgegeben wird - kein outputPath, Ergebnis wird gespeichert
  def rowMatrixVectorMult(
                           rowMatrix: RowMatrix,
                           vector: Array[Double],
                         ): Array[Double] = {

    val startTime = System.nanoTime()

    val spark = rowMatrix.spark
    import spark.implicits._

    //Vector und Spalten auf alle Worker verteilen
    val vectorBroadcast = spark.sparkContext.broadcast(vector.toArray)
    val colBroadcast = spark.sparkContext.broadcast(rowMatrix.colElems.toArray)

    val resultVector: Dataset[Double] = rowMatrix.rowDS
      .mapPartitions { partition =>
        partition.map { row =>
          var sum = 0.0
          for (i <- colBroadcast.value.indices) {
            sum += rowMatrix.func(row, colBroadcast.value(i)) *
              vectorBroadcast.value(i)
          }
          sum
        }
      }
    val result = resultVector.collect()

    val endTime = System.nanoTime()
    val duration = (endTime - startTime) / 1e9
    logger.info(f"[INFO] Apply-Dauer: $duration%.2f sec")

    result
  }
}
