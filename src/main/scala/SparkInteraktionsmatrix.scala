import org.apache.spark.sql.{DataFrame, Dataset, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.{SparkConf, SparkContext}

case class RowInfo(row: Int, rowVal: Int)
case class ColInfo(col: Int, colVal: Int)
case class MatrixEntry(row: Int, col: Int, value: Int)


//Implementierung ohne UDF. Dafür werden (value, index) Paare erstellt. Sinnvoller?
//extends Serializable damit die UDF funktioniert
class SparkInteraktionsmatrix(rowElems: Seq[Int], colElems: Seq[Int], func: (Int, Int) => Int)  extends Serializable {

  val spark: SparkSession = SparkSession.builder()
    .appName("SparkInteraktionsmatrix")
    .master("local[*]")
    .getOrCreate()

  import spark.implicits._

  //einmaliges erstellen von (index, value) Paaren als DataFrame
  //private val rowDF = rowElems.zipWithIndex.map { case (value, index) => (index, value) }.toDF("row", "rowVal")
  //private val colDF = colElems.zipWithIndex.map { case (value, index) => (index, value) }.toDF("col", "colVal")

  //(index, value)-Paare als DataSets
  private val rowDS = rowElems.zipWithIndex.map { case (value, index) => (index, value) }.toDS().map {
    case (row, rowVal) => RowInfo(row, rowVal)
  }
  private val colDS = colElems.zipWithIndex.map { case (value, index) => (index, value) }.toDS().map {
    case (col, colVal) => ColInfo(col, colVal)
  }


  def get(indices: Seq[(Int, Int)]): Dataset[MatrixEntry] = {
    import spark.implicits._

    val indicesDS = indices.toDS().map { case (row, col) => (row, col) } //indices als DataSet

    val resultDS = indicesDS
      .joinWith(rowDS, $"_1" === $"row")          //indicesDS mit Zeilenwerten joinen
      .joinWith(colDS, $"_1._2" === $"col")       //indicesDS mit Spaltemwerten joinen
      .map { case (((row, col), rowInfo), colInfo) =>
        MatrixEntry(row, col, func(rowInfo.rowVal, colInfo.colVal))
      }
    resultDS
  }

  /*
  Vektor wird als Broadcastvaraible gespiechert -> jeder Worker hat den Vektor
  Zeilenweise multiplikation durch flatMap      -> Matrix wird nie vollständig gespeichert/berechnet
  !!!Es wird nicht nicht die get-Funktion verwendet, sondern !
   */
  def matrixVektorMult(vektor: Seq[Int]): Dataset[Int] = {
    import spark.implicits._

    val vektorBroadcast = spark.sparkContext.broadcast(vektor)                   //Vektor wird als Broadcastvariable gespeichert, da jeder Knoten den Vektor braucht

    val resultDS = rowDS
      .flatMap { rowInfo =>

        val rowIndex = rowInfo.row
        val rowVal = rowInfo.rowVal

        val rowSum = colElems.zipWithIndex
          .map { case (colVal, colIndex) =>                                     //Die Multiplikation für jede Spalte
            func(rowVal, colVal) * vektorBroadcast.value(colIndex)
          }.sum                                                                 //Die Multiplikationen summieren

        Some(rowSum)
      }
    resultDS
  }
}




      /*
      MatrixVektorMult mit "mapPartitions"
      -> Gibt ne Fehlermeldung "NullPointerExecption" Kp wieso
       */
  //  def matrixVektorMult(vektor: Seq[Int]): Dataset[(Int, Int)] = {
//    import spark.implicits._
//
//    val vektorDS: Dataset[(Int, Int)] = vektor.zipWithIndex.toDS().map { case (value, index) => (index, value) } //vektor als DS
//
//    val resultDS: Dataset[(Int, Int)] = rowElems.zipWithIndex.toDS() //[7,8,7] -> [(7,1),(8,2),(7,3)]
//      .mapPartitions { rowPartition => //Partitionen werden separat bearbeitet (Speicherplatz sparen) Sinnvoll?????
//        rowPartition.map { case (rowVal, rowIndex) => //Über Zeilen der aktuellen Partiton iterrieren
//          val indices: Seq[(Int, Int)] = colElems.zipWithIndex.map { case (_, colIndex) => //(rowIndex, colIndex) Paare für aktuelle Zeile erstellen
//            (rowIndex, colIndex)
//          }
//
//          val matrixValuesDS: Dataset[(Int, Int, Int)] = get(indices).as[(Int, Int, Int)] //Matrixwerte (dynamisch) aufrufen
//
//          val joinedDS: Dataset[(Int, Int)] = matrixValuesDS
//            .joinWith(vektorDS, matrixValuesDS("col") === vektorDS("_1")) //Matrixwerte mit Vektorwerten joinen
//            .map { case ((row, col, matrixVal), (_, vecVal)) => //Produkt von Vektor und Matrixwert bestimmen => (Zeilenindex, Produkt)
//              (row, matrixVal * vecVal)
//            }
//
//          val sum: Int = joinedDS.map(_._2).collect().sum //Produkte summieren
//
//          (rowIndex, sum) //Ergebnis
//        }
//      }
//
//    resultDS
//  }



    /*
      Get-Funktion mit DataFrames
    */
//  def getDF(indices: Seq[(Int, Int)]): DataFrame = {
//    val indicesDF = indices.toDF("row", "col")
//
//    //uneffizient?
//    val joinedDF = indicesDF
//      .join(rowDF, Seq("row"))
//      .join(colDF, Seq("col"))
//
//    val funcAsUDF = udf((rowVal: Int, colVal: Int) => func(rowVal, colVal))
//
//    val resultDF = joinedDF
//      //.withColumn("val", func(col("rowVal"), col("colVal")))
//      .withColumn("val", funcAsUDF(col("rowVal"), col("colVal")))
//
//    resultDF
//  }



  //DataSets scheinbar sinnvoller für eine dynamische Berechnung als DataFrames
//  def matrixVektorMult2(vektor: Seq[Int]): Dataset[(Int, Int)] = {
//
//    val resultDS = rowElems.zipWithIndex.toDS()                      //[7,8,7] -> DataSet: [(7,0), (8,1), (7,2)]
//      .flatMap { case (rowVal, rowIndex) =>                         //Wird auf alle Paare angewendet und dann zusammengefasst   !!!Der Schritt ist vermutlich zu "teuer" Es werden mxn Elemete erzeugt
//        colElems.zipWithIndex.map { case (colVal, colIndex) =>      // Gleiche wie das mit rowElems passiert nur mit colElems
//          val matrixVal = func(rowVal, colVal)                      //Matrix-Wert berechnen (ohne get) ändern?
//          val vecVal = vektor(colIndex)                             //Vektor-Wert an dieser Stelle
//          (rowIndex, matrixVal * vecVal)                            //Matrixwert mit Vektorwert multiplizieren (erster Schritt)
//        }
//      }
//      .groupByKey(_._1)                                             //Nach Zeilenindex gruppieren
//      .mapGroups {case (rowIndex, values) =>                        //Werte summieren
//        val sum = values.map(_._2).sum
//        (rowIndex, sum)
//    }
//    resultDS
//  }





//Interaktionsmatrix in Spark. Werte werden nicht explizit abgespeichert und erst berechnet wenn sie mit "get" bestimmt werden.
//class SparkInteraktionsmatrix(rowElems: Seq[Int], colElems:Seq[Int], func: (Int, Int) => Int) {
//
//  val spark: SparkSession = SparkSession.builder()
//    .appName("SparkInteraktionsmatrix")
//    .master("local[*]")
//    .getOrCreate()
//
//  import spark.implicits._
//
//  def get(indices: Seq[(Int, Int)]): DataFrame = {    //Eingabe z.B.:  [(0,1),(1,3),(1,4)]
//
//    val indicesDF = indices.toDF("row", "col")
//
//    //Bestimmen der "tatsächlichen" Indieces Werte. Unsicher ob das der best/effizienteste Weg ist
//    val getRowVal = udf((row: Int) => rowElems(row))
//    val getColVal = udf((col: Int) => colElems(col))
//    val withRealIndicesDF = indicesDF
//      .withColumn("rowVal", getRowVal(col("row")))
//      .withColumn("colVal", getColVal(col("col")))
//
//    //func als UDF. Spark kann scheinbar nicht mit der func arbeiten (zumindest klappt das mit "withColumn("val", func(col("rowVal"), col("colVal")))" nicht)
//    val funcAsUDF = udf((rowVal: Int, colVal: Int) => func(rowVal, colVal))
//
//    val resultDF = withRealIndicesDF
//      //.withColumn("val", func(col("rowVal"), col("colVal")))
//      .withColumn("val", funcAsUDF(col("rowVal"), col("colVal")))
//
//    resultDF
//  }
//}


