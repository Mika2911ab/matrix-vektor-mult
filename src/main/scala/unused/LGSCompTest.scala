//package unused
//
//import org.apache.spark.SparkConf
//import org.apache.spark.sql.SparkSession
//
//object LGSCompTest {
//  def main(args: Array[String]): Unit = {
//
//    val conf = new SparkConf().setAppName("RowTest").setMaster("local[*]")
//    val spark = SparkSession.builder().config(conf).getOrCreate()
//
//
//    val model = Model(
//      elements = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"),
//      charges = PqrReader.readPqr("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-macro.pqr"),
//      //Standardwerte für params: Seq(2.0, 78.0, 1.8, 20.0)
//    )
//
//    val umol = Potentials.Umol(model)
//    //val umolOuputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\umol.csv"
//    //SeqCSVConverter.writeSeqToCsv(umol, umolOuputPath)
//
//    val qmol = Potentials.Qmol(model)
//    //val qmolOuputPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\qmol.csv"
//    //SeqCSVConverter.writeSeqToCsv(qmol, qmolOuputPath)
//
//    //Kumol
//    val K = new RowMatrix(model.elements, model.elements, Kfun.Kfun)
//    //val KumolPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\Kumol"
//    //rowMult.rowMatrixVectorMult(K, umol, KumolPath)
//    val Kumol = SeqCSVConverter.readCsvAsSeq("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\MergedKumol\\part-00000-98348e36-361f-4845-86d9-4d272bc51916-c000.csv")
//
//    val V = new RowMatrix(model.elements, model.elements, Vfun.Vfun)
//    //val VqmolPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\Vqmol"
//    //rowMult.rowMatrixVectorMult(V, qmol, VqmolPath)
//    val Vqmol = SeqCSVConverter.readCsvAsSeq("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\MergedVqmol\\part-00000-e2092abb-1263-4b0e-8860-83489d847778-c000.csv")
//
//    //Kumol
//    val leftPart = Kumol
//    //1/2 * umol
//    val midPart = umol.map(x => 0.5 * x)
//    //εΩ/εΣ * Vqmol
//    val rightPart = Vqmol.map(x => (model.params.εΩ / model.params.εΣ) * x)
//    //Kumol - 1/2 * umol
//    val leftSubMid = Math.subVector(leftPart, midPart)
//    //Kumol - 1/2 * umol - εΩ/εΣ * Vqmol
//    val b = Math.subVector(leftSubMid, rightPart)
//
//    val vecbOutput = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Outputs\\vectorb.csv"
//    SeqCSVConverter.writeSeqToCsv(b, vecbOutput)
//  }
//
//}
