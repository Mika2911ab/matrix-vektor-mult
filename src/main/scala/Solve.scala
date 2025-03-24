import org.apache.spark.broadcast.Broadcast
import org.apache.spark.{SparkConf, SparkContext}
import org.apache.spark.mllib.linalg.{BLAS, DenseVector, Vectors}
import org.apache.spark.mllib.optimization.tfocs.fs.dvector.double._
import org.apache.spark.mllib.optimization.tfocs.fs.vector.double._
import org.apache.spark.mllib.optimization.tfocs.TFOCS
import org.apache.spark.mllib.optimization.tfocs.vs.dvector._
import org.apache.spark.mllib.optimization.tfocs.vs.vector._
import org.apache.spark.mllib.optimization.tfocs.LinearOperator
import org.apache.spark.mllib.optimization.tfocs.VectorSpace._
import org.apache.spark.rdd.RDD
import org.apache.spark.sql.{Dataset, SparkSession}
import org.slf4j.LoggerFactory

object Solve {

  val logger = LoggerFactory.getLogger(getClass)

  var numMult = 0
  var applyTimes: Seq[Double] = Seq()

  var nTimes: Seq[Double] = Seq()
  var tTimes: Seq[Double] = Seq()

  var tTimesWithoutCollect: Seq[Double] = Seq()

  //Nicht kompatibel für das erste LGS
  def SolveWithTFOCS(
                      Aelems: Array[Triangle],
                      Afunc: (Triangle, Triangle) => Double,
                      Bvector: Array[Double],
                      Initialx: Option[DenseVector] = None,
                      lambda: Double = 0.1,
                      MaxIterations: Int = 200,  //maximale Anzahl an Iterationen
                      Partitions: Int = 8
                    ): (DenseVector, TFOCS.OptimizationData[DVector]) = {

    if (Aelems.size != Bvector.size) {
      throw new Exception("[ERROR]: Aelems.size != Bvector.size")
    }

    val conf = new SparkConf().setAppName("TFOCS Test").setMaster("local[*]")
    val sc = new SparkContext(conf)

    //Startvektor für x. Falls nicht definiert, Vektor aus Nullen
    val x0 = Initialx.getOrElse(Vectors.zeros(Bvector.size).toDense)

    //Vector b, aufgeteilt in 8 Partitionen
    val b = sc.parallelize(Bvector, numSlices = Partitions).glom.map(new DenseVector(_))

    //Matrix A als TFOCSRowMatrix (implizit)
    val A = new TFOCSRowMatrix(Aelems, Afunc)

    //TFOCS
    val (x, optimizationData) = TFOCS.optimize(new SmoothQuad(b), A, new ProxZero(), x0, numIterations = MaxIterations)  //Standardwert für numIterations = 200 | MAXIMALE ANZAHL AN ITERATIONEN
    logger.info(s"[INFO] [NUMMULT] (1.LGS-Solver): $numMult")
    val numNMult = nTimes.size
    logger.info(s"[INFO] [NUMMULT - Normal Mults] (1.LGS-Solver): $numNMult")
    val numTMult = tTimes.size
    logger.info(s"[INFO] [NUMMULT - Transpo Mults] (1.LGS-Solver): $numTMult")

    val numIter = optimizationData.lossHistory.size
    logger.info(s"[INFO] Anzahl Iterationen (1.LGS-Solver): $numIter")

    val totalMultTimes = applyTimes.sum
    logger.info(s"[INFO] Total Time for Mults: $totalMultTimes")

    val ntotalMultTimes = nTimes.sum
    logger.info(s"[INFO] Total Time for Normal-Mults: $ntotalMultTimes")

    val ttotalMultTimes = tTimes.sum
    logger.info(s"[INFO] Total Time for Transpo-Mults: $ttotalMultTimes")

    (x, optimizationData)
  }

  class TFOCSRowMatrix(
                        elems: Array[Triangle],
                        func: (Triangle, Triangle) => Double
                      ) extends LinearOperator[DenseVector, DVector] with Serializable {

    //Matrix-Vektor-Mult aus RowInteraktion
    //--------------------------------------------------------------------------------------------------------------------
    override def apply(
                        vector: DenseVector
                      ): RDD[DenseVector] = {

      //Laufzeit von apply testen
      val startTime = System.nanoTime()

      val sc = SparkContext.getOrCreate()
      val spark = SparkSession.builder().getOrCreate()
      import spark.implicits._

      val vectorBroadcast = sc.broadcast(vector.values)
      val colBroadcast = sc.broadcast(elems)

      val rowDS: Dataset[Triangle] = elems.toSeq.toDS()

      val resultVector: Dataset[Double] = rowDS
        .mapPartitions { partition =>
          partition.map { row =>
            var sum = 0.0
            for (i <- colBroadcast.value.indices) {
              sum += func(row, colBroadcast.value(i)) *
                vectorBroadcast.value(i)
            }
            sum
          }
        }

      //Dataset[Double] -> RDD[DenseVector]
      val resultRDD = resultVector
        .rdd
        .mapPartitions(iter => Iterator(new DenseVector(iter.toArray)))

      //vectorBroadcast.destroy()
      numMult += 1

      //Laufzeit
      val endTime = System.nanoTime()
      val duration = (endTime - startTime) / 1e9
      logger.info(f"[INFO] Apply-Dauer: $duration%.2f sec")
      applyTimes = applyTimes :+ duration
      nTimes = nTimes :+ duration

      resultRDD
    }
    //--------------------------------------------------------------------------------------------------------------------

    //Transponierte Matrix mit Matrix-Vektor-Mult
    //--------------------------------------------------------------------------------------------------------------------
    override def t: LinearOperator[RDD[DenseVector], DenseVector] = {
      new LinearOperator[RDD[DenseVector], DenseVector] with Serializable {

        //Matrix-Vektor-Mult für t
        override def apply(
                            y: RDD[DenseVector]
                          ): DenseVector = {

          val startTime = System.nanoTime()

          val sc = SparkContext.getOrCreate()
          val spark = SparkSession.builder().getOrCreate()
          import spark.implicits._

          val yValuesArray = y.flatMap(_.values).collect()

          val vectorBroadcast = sc.broadcast(yValuesArray)
          val colBroadcast = sc.broadcast(elems)

          val rowDS: Dataset[Triangle] = elems.toSeq.toDS()

          val resultVector: Dataset[Double] = rowDS
            .mapPartitions { partition =>
              partition.map { row =>
                var sum = 0.0
                for (i <- colBroadcast.value.indices) {
                  sum += func(row, colBroadcast.value(i)) *
                    vectorBroadcast.value(i)
                }
                sum
              }
            }

          //Dataset[Double] => DenseVector
          val resultDenseVector = new DenseVector(resultVector.collect())

          numMult += 1

          val endTime = System.nanoTime()
          val duration = (endTime - startTime) / 1e9
          logger.info(f"[INFO] T.Apply-Dauer: $duration%.2f sec")
          applyTimes = applyTimes :+ duration
          tTimes = tTimes :+ duration

          resultDenseVector
        }

        override def t: LinearOperator[DenseVector, RDD[DenseVector]] = TFOCSRowMatrix.this
      }
    }
  }

  class TFOCSRowMatrixA(
                         model: Model
                       ) extends LinearOperator[DenseVector, DVector] with Serializable {

    val Amatrix = Local.matrixA(model)
    val elems = model.elements
    val func = Amatrix.func
    //val func: (Triangle, Triangle) => Double = (T1, T2) => T1.xi(1) + T2.xi(2)

    //Matrix-Vektor-Mult aus RowInteraktion
    //--------------------------------------------------------------------------------------------------------------------
    override def apply(
                        vector: DenseVector
                      ): RDD[DenseVector] = {

      //Laufzeit von apply testen
      val startTime = System.nanoTime()

      val sc = SparkContext.getOrCreate()
      val spark = SparkSession.builder().getOrCreate()
      import spark.implicits._

      val vectorBroadcast = sc.broadcast(vector.values)
      val colBroadcast = sc.broadcast(elems)

      //case class RowData(rowIndex: Int, rowValue: Triangle)
      val rowDS: Dataset[Triangle] = elems.toSeq.toDS()

      val resultVector: Dataset[Double] = rowDS
        .mapPartitions { partition =>
          partition.map { row =>
            var sum = 0.0
            for (i <- colBroadcast.value.indices) {
              sum += func(row, colBroadcast.value(i)) *
                vectorBroadcast.value(i)
            }
            sum
          }
      }

      //Dataset[Double] -> RDD[DenseVector]
      val resultRDD = resultVector
        .rdd
        .mapPartitions(iter => Iterator(new DenseVector(iter.toArray)))

      //vectorBroadcast.destroy()
      numMult += 1

      //Laufzeit
      val endTime = System.nanoTime()
      val duration = (endTime - startTime) / 1e9
      logger.info(f"[INFO] Apply-Dauer: $duration%.2f sec")
      applyTimes = applyTimes :+ duration
      nTimes = nTimes :+ duration

      resultRDD
    }

    //--------------------------------------------------------------------------------------------------------------------

    //Transponierte Matrix mit Matrix-Vektor-Mult
    //--------------------------------------------------------------------------------------------------------------------
    override def t: LinearOperator[RDD[DenseVector], DenseVector] = {
      new LinearOperator[RDD[DenseVector], DenseVector] with Serializable {

        //Matrix-Vektor-Mult für t
        override def apply(
                            y: RDD[DenseVector]
                          ): DenseVector = {

          val startTime = System.nanoTime()

          val sc = SparkContext.getOrCreate()
          val spark = SparkSession.builder().getOrCreate()
          import spark.implicits._

          val yValuesArray = y.flatMap(_.values).collect()

          val vectorBroadcast = sc.broadcast(yValuesArray)
          val colBroadcast = sc.broadcast(elems)

          val rowDS: Dataset[Triangle] = elems.toSeq.toDS()

          val resultVector: Dataset[Double] = rowDS
            .mapPartitions { partition =>
              partition.map { row =>
                var sum = 0.0
                for (i <- colBroadcast.value.indices) {
                  sum += func(row, colBroadcast.value(i)) *
                    vectorBroadcast.value(i)
                }
                sum
              }
            }

//          val count = resultVector.count()
//          println(count)
          val withOutCollectTime = System.nanoTime()

          //Dataset[Double] => DenseVector
          val resultDenseVector = new DenseVector(resultVector.collect())

          numMult += 1

          val endTime = System.nanoTime()
          val duration = (endTime - startTime) / 1e9
          logger.info(f"[INFO] T.Apply-Dauer: $duration%.2f sec")
          applyTimes = applyTimes :+ duration
          tTimes = tTimes :+ duration


          val withOutCollectDuration = (withOutCollectTime - startTime) / 1e9
          tTimesWithoutCollect = tTimesWithoutCollect :+ withOutCollectDuration


          resultDenseVector
        }

        override def t: LinearOperator[DenseVector, RDD[DenseVector]] = TFOCSRowMatrixA.this
      }
    }
  }

  def SolveFirstLGSWithTFOCS(
                      model: Model,
                      Bvector: Array[Double],
                      Initialx: Option[DenseVector] = None,
                      lambda: Double = 0.1,
                      MaxIterations: Int = 200, //maximale Anzahl an Iterationen
                      Partitions: Int = 8
                    ): (DenseVector, TFOCS.OptimizationData[DVector]) = {

    val conf = new SparkConf().setAppName("TFOCS Test").setMaster("local[*]")
    val sc = new SparkContext(conf)

    //Startvektor für x. Falls nicht definiert, Vektor aus Nullen
    val x0 = Initialx.getOrElse(Vectors.zeros(Bvector.size).toDense)

    //Vector b, aufgeteilt in 8 Partitionen
    val b = sc.parallelize(Bvector, numSlices = Partitions).glom.map(new DenseVector(_))

    //Matrix A als TFOCSRowMatrix (implizit)
    val A = new TFOCSRowMatrixA(model)

    //TFOCS
    val (x, optimizationData) = TFOCS.optimize(new SmoothQuad(b), A, new ProxZero() , x0, numIterations = MaxIterations) //Standardwert für numIterations = 200 | MAXIMALE ANZAHL AN ITERATIONEN
    logger.info(s"[INFO] [NUMMULT] (1.LGS-Solver): $numMult")
    val numNMult = nTimes.size
    logger.info(s"[INFO] [NUMMULT - Normal Mults] (1.LGS-Solver): $numNMult")
    val numTMult = tTimes.size
    logger.info(s"[INFO] [NUMMULT - Transpo Mults] (1.LGS-Solver): $numTMult")


    val numIter = optimizationData.lossHistory.size
    logger.info(s"[INFO] Anzahl Iterationen (1.LGS-Solver): $numIter")
    logger.info(s"[INFO] MultRunTimes: $applyTimes")
    val totalMultTimes = applyTimes.sum
    logger.info(s"[INFO] Total Time for Mults: $totalMultTimes")

    logger.info(s"[INFO] Normal-MultRunTimes: $nTimes")
    val ntotalMultTimes = nTimes.sum
    logger.info(s"[INFO] Total Time for Normal-Mults: $ntotalMultTimes")

    logger.info(s"[INFO] Transpo-MultRunTimes: $tTimes")
    val ttotalMultTimes = tTimes.sum
    logger.info(s"[INFO] Total Time for Transpo-Mults: $ttotalMultTimes")

    val twithoutCollectMultTimes = tTimesWithoutCollect.sum
    logger.info(s"[INFO] Time for Transpo-Mults without Collect: $twithoutCollectMultTimes")



    (x, optimizationData)
  }
}