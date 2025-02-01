import org.apache.spark.{SparkConf, SparkContext}
import org.apache.spark.mllib.linalg.{BLAS, DenseVector, Vectors}
import org.apache.spark.mllib.optimization.tfocs.fs.dvector.double._
import org.apache.spark.mllib.optimization.tfocs.fs.vector.double._
import org.apache.spark.mllib.optimization.tfocs.TFOCS
import org.apache.spark.mllib.optimization.tfocs.vs.dvector._
import org.apache.spark.mllib.optimization.tfocs.vs.vector._
import org.apache.spark.mllib.optimization.tfocs.LinearOperator
import org.apache.spark.mllib.optimization.tfocs.VectorSpace._
import org.apache.spark.mllib.optimization.tfocs.fs.vector.dvector.LinopMatrix
import org.apache.spark.rdd.RDD
import org.apache.spark.sql.{Dataset, SparkSession}



//Test aus der ReadMe
object TFOCSExample {
  def main(args: Array[String]): Unit = {
    val conf = new SparkConf().setAppName("TFOCS Test").setMaster("local[*]")
    val sc = new SparkContext(conf)

    // Design matrix
    val A = sc.parallelize(Array(
      Vectors.dense(0.61, 0.98, 0.32),
      Vectors.dense(0.10, 0.22, 0.92),
      Vectors.dense(0.79, 0.02, 0.20)), 8)

    // Observations
    val b = sc.parallelize(Array(3.69, 3.36, 1.59), 8).glom.map(new DenseVector(_)) //<-- Das ist nötig damits zu RDD wird und aufgeteilt wird

    // Initial x vector
    val x0 = Vectors.zeros(3).toDense

    // Regularization term
    val lambda = 0.1

    val solution = TFOCS.optimize(new SmoothQuad(b), new LinopMatrix(A), new ProxL1(lambda), x0)

    println("---------------------------------------------------------")
    println("")
    println("")
    println(solution)
    println("")
    println("")
    println("---------------------------------------------------------")
  }
}


//Test mit einer sehr simplen impliciten Matrix Vektor mult die immer 1 ausgibt | Funktioniert für 2 Partitionen
class LinopMatrix2(
                    sc: org.apache.spark.SparkContext
                  ) extends LinearOperator[DenseVector, DVector] {


  override def apply(
                      x: DenseVector
                    ): RDD[DenseVector] = {

    val resultRDD = sc.parallelize(Seq(
      new DenseVector(Array.fill(x.size)(1.0)),
      new DenseVector(Array.fill(x.size)(1.0))
    ), 2)
    resultRDD
  }

  override def t: LinearOperator[RDD[DenseVector], DenseVector] = {
    new LinearOperator[RDD[DenseVector], DenseVector] {

      override def apply(
                          y: RDD[DenseVector]
                        ): DenseVector = {
        val firstVector = y.first()
        new DenseVector(Array.fill(firstVector.size)(1.0))
      }
      override def t: LinearOperator[DenseVector, RDD[DenseVector]] = LinopMatrix2.this
    }
  }
}

object TFOCSTestImpliSimple {
  def main(args: Array[String]): Unit = {
    val conf = new SparkConf().setAppName("TFOCS Test").setMaster("local[*]")
    val sc = new SparkContext(conf)

    val x0 = Vectors.zeros(8).toDense

    val bArray = Array(3.69, 3.36, 1.59, 1.0, 2.0, 4.2, 1.87, 7.87)
    val b = sc.parallelize(Seq(
      new DenseVector(bArray),
      new DenseVector(bArray)
    ), 2)

    val lambda = 0.1
    val solution = TFOCS.optimize(new SmoothQuad(b), new LinopMatrix2(sc), new ProxL1(lambda), x0)
    println("---------------------------------------------------------")
    println(solution)
    println("---------------------------------------------------------")

    sc.stop()
  }
}




object TFOCSTest {
  def main(args: Array[String]): Unit = {

    val triangles = BinarySTLParser.readBinarySTL("C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl")
    val func: (Triangle, Triangle) => Double = (T1, T2) => 1.0
    val vektor = Seq.fill(15208)(1.0)

    Solve.SolveWithTFOCS(triangles, Kfun.Kfun, vektor, MaxIterations = 20)

  }
}


//ToDo:
// 1. Runtimes testen
// 2. x in CSV schreiben lassen und RMSE berechnen