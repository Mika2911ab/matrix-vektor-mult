//import org.apache.spark.sql.SparkSession
//import org.apache.spark.SparkConf
//
//object SparkInteraktionsmatrixTest {
//  def main(args: Array[String]): Unit = {
//
//    val conf = new SparkConf().setAppName("InteraktionExample").setMaster("local[*]")
//    val spark = SparkSession.builder().config(conf).getOrCreate()
//
//    import spark.implicits._
//
//    val rowElems = Seq(10, 20, 30, 40)
//    val colElems = Seq(1, 2, 3, 4, 5)
//    val func: (Int, Int) => Int = (rowVal, colVal) => rowVal * colVal
//    val indices = Seq((0, 1), (1, 3), (3, 4))
//    //val Matrix = new SparkInteraktionsmatrix(rowElems, colElems, func)
//    val Matrix = new SparkInteraktionsmatrix(rowElems, colElems, func)
//    val resultDF = Matrix.get(indices)
//    resultDF.show()
//
//
//
//    val vektor = Seq(1,2,3,4,5)
//    val resultVektorDF = Matrix.matrixVektorMult(vektor)
//    resultVektorDF.show()
//
//  }
//}
//
////Erwartete Ausgabe:
////Get:
////|row|col|value|
////+---+---+-----+
////+---+---+-----+
////|  0|  1|   20|
////|  1|  3|   80|
////|  3|  4|  200|
////+---+---+-----+
////
////MVM:
////+-----+
////|value|
////+-----+
////|  550|
////| 1100|
////| 1650|
////| 2200|
////+-----+
//
//
