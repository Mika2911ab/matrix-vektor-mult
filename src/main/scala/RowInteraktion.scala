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

  val rowDS: Dataset[RowData] = {
    rowElems.zipWithIndex.map { case (rowValue, rowIndex) =>
      RowData(rowIndex, rowValue)
    }.toDS()
  }

  //Brauch ich eigentlich nicht (???)
  def get(rowIndex: Int, colIndex: Int): Double = {
    val rowValue = rowElems(rowIndex)
    val colValue = colElems(colIndex)
    func(rowValue, colValue)
  }
}


object rowMult {
  def rowMatrixVectorMult(
                           rowMatrix: RowMatrix,
                           vector: Seq[Double],
                           outputPath: String
                         ): Unit = {
    val spark: SparkSession = SparkSession.builder()
      .master("local[*]")
      .getOrCreate()

    import spark.implicits._

    //Vector und Spalten auf alle Worker verteilen
    val vectorBroadcast = spark.sparkContext.broadcast(vector)
    val colElemsBroadcast = spark.sparkContext.broadcast(rowMatrix.colElems)

    //Über alle Elemente (Zeilen) mappen
    val resultVector: Dataset[Double] = rowMatrix.rowDS.map { row =>
      val rowValue = row.rowValue
      val colValues = colElemsBroadcast.value
      val vecValues = vectorBroadcast.value
      //Werte nach jeder Berechnung summieren
      var sum = 0.0

      for (colIndex <- colValues.indices) {
        val colValue = colValues(colIndex)
        val matrixValue = rowMatrix.func(rowValue, colValue)
//        println("rowValue: " +  rowValue)
//        println("colValue: " + colValue)
//        println("MatrixValue: " + matrixValue)
        val vecValue = vecValues(colIndex)
        val product = matrixValue * vecValue
        sum += product
      }
      sum
    }
    resultVector.show()
    resultVector
      //.coalesce(1)
      .toDF("result") // Konvertiere Dataset[Double] zu DataFrame mit Spaltenname "result"
      .write
      .csv(outputPath) // Speichere als CSV
  }
}