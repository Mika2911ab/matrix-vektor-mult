import org.apache.spark.SparkConf
import org.apache.spark.sql.SparkSession

object RowTest {
  def main(args: Array[String]): Unit = {

    val conf = new SparkConf().setAppName("RowTest").setMaster("local[*]")
    val spark = SparkSession.builder().config(conf).getOrCreate()



    // Dreiecke erstellen
    //val triPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.ascii.stl"
    //val triangles = ASCIISTLParser.readASCIISTL(triPath)

    //val triPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"
    val triPath = "D:\\Users\\Mika\\Downloads\\1c4k-15k.stl"

    val triangles = BinarySTLParser.readBinarySTL(triPath)
    //println("erstes Tri: " + triangles.take(1))

    //val vektor = Seq.fill(15208)(1.0)
    val vektor = Seq.fill(15208)(1.0)
    //val outputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\NormalManuel15kVfun"
    val outputPath = "D:\\Users\\Mika\\Desktop\\Output\\DELETEME"


//    val tri3 = triangles.take(3)
//    println("Dreiecke: " + tri3)
//    val vec3 = Seq.fill(3)(1.0)
//    println("Vector: " +vec3)

    //extrem einfache Funktion zum testen
    val func: (Triangle, Triangle) => Double =
      (T1, T2) => 1.0

    //val rowMatrix = new RowMatrix(triangles, triangles, func)
    val rowMatrix = new RowMatrix(triangles, triangles, Kfun.Kfun)
    //val rowMatrix = new RowMatrix(triangles, triangles, Kfun.Kfun)
    //val rowMatrix = new RowMatrix(tri3, tri3, Kfun.Kfun)

    println("---------------------------------------------------------")
    println("")
    println("")
    println("START")
    println("")
    println("")
    println("---------------------------------------------------------")
    rowMult.rowMatrixVectorMult(rowMatrix, vektor, outputPath)



//    //Test with easy function
//    val func: (Triangle, Triangle) => Double =
//      (T1, T2) => T1.nVector.get._1 + T2.nVector.get._1
//    val simpleMatrix = new RowMatrix(triangles, triangles, func)
//    val outputPath3 = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\TriangleTestSimpleFun"
//    //rowMult.rowMatrixVectorMult(simpleMatrix, vektor, outputPath3)

  }
}
