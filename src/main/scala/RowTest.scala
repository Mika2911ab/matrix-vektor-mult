import org.apache.spark.SparkConf
import org.apache.spark.sql.SparkSession
import scala.io.Source

object RowTest {

  def readCsvAsSeq(
                    path: String
                  ): Seq[Double] = {
    import org.apache.spark.sql.SparkSession

    val spark = SparkSession.builder()
      .appName("readCsvAsSeq")
      .master("local[*]")
      .getOrCreate()

    val df = spark.read
      .option("header", "false")
      .csv(path)

    df.rdd
      .map(row => row.getString(0).toDouble)
      .collect()
      .toSeq
  }

  def main(args: Array[String]): Unit = {

    val conf = new SparkConf().setAppName("RowTest").setMaster("local[*]")
    val spark = SparkSession.builder().config(conf).getOrCreate()



    //2lzx Runs/Tests
    val model2lzx = new Model(
      elements = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\2lzx\\2lzx-5k.stl"),
      charges = PqrReader.readPqr("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\2lzx\\2lzx-macro.pqr")
//      params = Standardwert
    )

//    val Amatrix = Local.matrixA(model2lzx)
//
//    val x = readCsvAsSeq("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\x\\x_2lzx5k_i200_l4,9e-324.csv")
//    val outputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\Ax\\Ax_2lzx5k_i200_l4,9e-324"
//
//    rowMult.rowMatrixVectorMult(Amatrix, x, outputPath)

    val Amatrix = new RowMatrix(model2lzx.elements, model2lzx.elements, Vfun.Vfun)

    val q = readCsvAsSeq("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\q\\q_2lzx5k_i200_l1e-100.csv")

    val outputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\Aq\\Aq_2lzx5k_i200_l4,9e-324"

    rowMult.rowMatrixVectorMult(Amatrix, q, outputPath)





    //val bvector = Local.vectorb(model2lzx)

    //A*ones
//    val AtimesOnesOutputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\2lzxOutputs\\DELETEME"
//    val onesVektor = Seq.fill(model2lzx.elements.size)(1.0)
//    rowMult.rowMatrixVectorMult(Amatrix, onesVektor, AtimesOnesOutputPath)

    //B-Vektor
    //SeqCSVConverter.writeSeqToCsv(bvector, "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\2lzxOutputs\\bvector2lzx5k")



    // Dreiecke erstellen
    //val triPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.ascii.stl"
    //val triangles = ASCIISTLParser.readASCIISTL(triPath)

//    val triPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"
//    //val triPath = "D:\\Users\\Mika\\Downloads\\1c4k-15k.stl"
//
//    val triangles = BinarySTLParser.readBinarySTL(triPath)
//    //println("erstes Tri: " + triangles.take(1))
//
//    //val vektor = Seq.fill(15208)(1.0)
//    val vektor = Seq.fill(15208)(1.0)
//    val outputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\DELETEME"
//    //val outputPath = "D:\\Users\\Mika\\Desktop\\Output\\DELETEME"
//
//
//    //extrem einfache Funktion zum testen
//    val func: (Triangle, Triangle) => Double =
//      (T1, T2) => 1.0
//
//    //val rowMatrix = new RowMatrix(triangles, triangles, func)
//    //val rowMatrix = new RowMatrix(triangles, triangles, Kfun.Kfun)
//    val rowMatrix = new RowMatrix(triangles, triangles, func)
//
//    println("---------------------------------------------------------")
//    println("")
//    println("")
//    println("START")
//    println("")
//    println("")
//    println("---------------------------------------------------------")
//    rowMult.rowMatrixVectorMult(rowMatrix, vektor, outputPath)



//    //Test with easy function
//    val func: (Triangle, Triangle) => Double =
//      (T1, T2) => T1.nVector.get._1 + T2.nVector.get._1
//    val simpleMatrix = new RowMatrix(triangles, triangles, func)
//    val outputPath3 = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\TriangleTestSimpleFun"
//    //rowMult.rowMatrixVectorMult(simpleMatrix, vektor, outputPath3)

  }
}


object TFOCSRMSEStuff {
  def main(args: Array[String]): Unit = {

    val conf = new SparkConf().setAppName("RowTest").setMaster("local[*]")
    val spark = SparkSession.builder().config(conf).getOrCreate()


    //2lzx Runs/Tests
    val model2lzx = new Model(
      elements = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\2lzx\\2lzx-5k.stl"),
      charges = PqrReader.readPqr("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\2lzx\\2lzx-macro.pqr")
      //      params = Standardwert
    )

    val Amatrix = Local.matrixA(model2lzx)
    val x = useTFOCSFirstLGS.readCsvFile("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\x\\x_2lzx5k_i200_l1e-1")
    val outputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\Ax\\Ax_2lzx5k_i200_l1e-1"

    rowMult.rowMatrixVectorMult(Amatrix, x, outputPath)

  }

  import scala.io.Source
  import java.io.File
  def readCsvFile(path: String): Seq[Double] = {
    val file = new File(path)

    val lines = Source.fromFile(file).getLines().toSeq
    val numbers = lines.map(_.toDouble)

    numbers
  }
}

object SecondLGSVectorbCalc {
  def main(args: Array[String]): Unit = {
    val conf = new SparkConf().setAppName("RowTest").setMaster("local[*]")
    val spark = SparkSession.builder().config(conf).getOrCreate()

    val u = SeqCSVConverter.readCSVAsVectorSimple("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\TFOCS2lzx\\x\\x_2lzx5k_i200_l1e-10.csv")
    println("Test")
    println(u.size)
    println(u.take(10))
    println("Test")
    val elems = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\2lzx\\2lzx-5k.stl")

    val sndb = Local.secondVectorb(u, elems)

    val sndbPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\2lzxOutputs\\2ndLHS_bvector2lzx5k\\2b_2lzx5k_i200_l1e-10.csv"
    SeqCSVConverter.writeSeqToCsv(sndb, sndbPath)
  }
}
