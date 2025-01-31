import org.apache.spark.{SparkConf, SparkContext}
import org.apache.spark.mllib.linalg.{BLAS, DenseVector, Vectors}
import org.apache.spark.mllib.optimization.tfocs.fs.dvector.double._
import org.apache.spark.mllib.optimization.tfocs.fs.vector.double._
import org.apache.spark.mllib.optimization.tfocs.{TFOCS}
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





//case class für Double (nur als Test)
case class RowDataDouble(rowIndex: Int, rowValue: Double)

class LinopMatrixImplicit(
                           elems: Seq[Double],
                           func: (Double, Double) => Double
                         ) extends LinearOperator[DenseVector, DVector] with Serializable {

  //Matrix-Vektor-Mult aus RowInteraktion
  //--------------------------------------------------------------------------------------------------------------------
  override def apply(
                      vector: DenseVector
                    ): RDD[DenseVector] = {

    val sc = SparkContext.getOrCreate()
    val spark = SparkSession.builder().getOrCreate()
    import spark.implicits._

    val vectorBroadcast = sc.broadcast(vector.values)

    val rowDS = sc.parallelize(elems.zipWithIndex).map { case (rowValue, rowIndex) =>
      RowDataDouble(rowIndex, rowValue)
    }.toDS()

    val resultVector: Dataset[Double] = rowDS.mapPartitions { partition =>
      val colValues = elems
      val vecValues = vectorBroadcast.value
      partition.map { row =>
        val rowValue = row.rowValue
        colValues.zip(vecValues).map { case (colValue, vecValue) =>
          func(rowValue, colValue) * vecValue
        }.sum
      }
    }

    //Dataset[Double] -> RDD[DenseVector]
    val resultRDD = resultVector
      .rdd
      .mapPartitions(iter => Iterator(new DenseVector(iter.toArray)))

    //vectorBroadcast.destroy()
    resultRDD
  }
  //--------------------------------------------------------------------------------------------------------------------

  //Transponierte Matrix mit Matrix-Vektor-Mult
  //--------------------------------------------------------------------------------------------------------------------
  override def t: LinearOperator[RDD[DenseVector], DenseVector] = {
    new LinearOperator[RDD[DenseVector], DenseVector] with Serializable {

      //Matrix-Vektor-Mult für t
      override def apply(y: RDD[DenseVector]): DenseVector = {
        val sc = SparkContext.getOrCreate()
        val spark = SparkSession.builder().getOrCreate()
        import spark.implicits._

        val yValuesArray = y.flatMap(_.values).collect()
        val vectorBroadcast = sc.broadcast(yValuesArray)

        val rowDS = sc.parallelize(elems.zipWithIndex).map { case (rowValue, rowIndex) =>
          RowDataDouble(rowIndex, rowValue)
        }.toDS()

        val resultVector: Dataset[Double] = rowDS.mapPartitions { partition =>
          val colValues = elems
          val vecValues = vectorBroadcast.value
          partition.map { row =>
            val rowValue = row.rowValue
            colValues.zip(vecValues).map { case (colValue, vecValue) =>
              func(colValue, rowValue) * vecValue
            }.sum
          }
        }

        //Dataset[Double] => DenseVector
        val resultDenseVector = new DenseVector(resultVector.collect())

        resultDenseVector
      }

      override def t: LinearOperator[DenseVector, RDD[DenseVector]] = LinopMatrixImplicit.this
    }
  }
}


//Test (Bisher noch mit einfachen Werte)
object TFOCSTestImplicit {
  def main(args: Array[String]): Unit = {
    val conf = new SparkConf().setAppName("TFOCS Test").setMaster("local[*]")
    val sc = new SparkContext(conf)

    val testSize = 100

    val x0 = Vectors.zeros(testSize).toDense
    val b = sc.parallelize(Array.fill(testSize)(1.0), 8).glom.map(new DenseVector(_))

    val simpleElems = Seq.fill(testSize)(1.0)
    val simpleFunc: (Double, Double) => Double = (x ,y) => 1.0
    val matrix = new LinopMatrixImplicit(simpleElems, simpleFunc)

    val lambda = 0.1

//    val solution = TFOCS.optimize(new SmoothQuad(b), matrix, new ProxL1(lambda), x0)
//    println("---------------------------------------------------------")
//    println(solution)
//    println("---------------------------------------------------------")

    TFOCS.optimize(new SmoothQuad(b), matrix, new ProxL1(lambda), x0, numIterations = 200)  //Standardwert für numIterations = 200 | MAXIMALE ANZAHL AN ITERATIONEN

    println("---------------------------------------------------------")
    println("")
    println("WORKED!")
    println("")
    println("---------------------------------------------------------")

    sc.stop()
  }
}


//ToDo:
// 1. FÜr Dreiecke umschreiben
// 2. Für richtige Funktionen (K, V) testen
// 3. x in CSV schreiben lassen und RMSE berechnen