import scala.math._
//import org.apache.spark.sql.functions._
import org.apache.spark.sql.functions.{col, monotonically_increasing_id}
import org.apache.spark.sql.SparkSession



object Math {
  def dot(
           u: (Double, Double, Double),
           v: (Double, Double, Double)
         ): Double = {
    u._1 * v._1 +
    u._2 * v._2 +
    u._3 * v._3
  }

  def distance(
                q: (Double, Double, Double),
                elem: Triangle
              ): Double = {
    //nVector ist als Option geschrieben. Vllt ändern
    val nVec = elem.nVector.getOrElse(
      throw new IllegalArgumentException("nVector is not defined")
    )
    dot(q, nVec) - elem.distorig  //Annahme: Origin ist (0,0,0)
  }

  def sub(
           u: (Double, Double, Double),
           v: (Double, Double, Double)
         ): (Double, Double, Double) = {
    ((u._1 - v._1), (u._2 - v._2), (u._3 - v._3))
  }

  def norm(
          u: (Double, Double, Double)
          ): Double = {
    sqrt(dot(u,u))
  }

  def cos(
           u: (Double, Double, Double),
           unorm: Double,
           v: (Double, Double, Double),
           vnorm: Double
         ): Double = {
    dot(u,v) / (unorm * vnorm)
  }

  def clamp(
           x: Double,
           lo: Double,
           hi: Double
           ): Double = {
    max(lo, min(hi, x))
  }

  def cathethus(
               hyp: Double,
               cos_theta: Double
               ): Double = {
    sqrt(hyp*hyp * (1.0 - cos_theta*cos_theta))
  }

  def degenerate(
                  h: Double,
                  sinφ1: Double,
                  sinφ2: Double
                ): Boolean = {
    //val etol = 1e-10 //Unsicher ob richtig?
    val etol = 1.45e-8
    //val etol = 3.45f-4
    max(0.0, h) < etol ||
      1.0 - abs(sinφ1) < etol ||
      1.0 - abs(sinφ2) < etol ||
      abs(sinφ1 - sinφ2) < etol
  }

  //sign aus NESSIE. In CuNESSIE ist das anders
  def sign(
            u: (Double, Double, Double),
            v: (Double, Double, Double),
            n: (Double, Double, Double)
          ): Double = {
    val result =
      ((u._2*v._3 - u._3*v._2) * n._1) +
      ((u._3*v._1 - u._1*v._3) * n._2) +
      ((u._1*v._2 - u._2*v._1) * n._3)

    result match {
      case res if res > 0.0 => 1.0
      case res if res < 0.0 => -1.0
      case res if res == 0.0 => 0.0
    }
  }

  def smul(
          v: (Double, Double, Double),
          s: Double
          ): (Double, Double, Double) = {
    (
      s * v._1,
      s * v._2,
      s * v._3
    )
  }

  def cross(
           u: (Double, Double, Double),
           v: (Double, Double, Double)
           ): (Double, Double, Double) = {
    (
      u._2 * v._3 - u._3 * v._2,
      u._3 * v._1 - u._1 * v._3,
      u._1 * v._2 - u._2 * v._1
    )
  }

  def projectXi(
                 xi: (Double, Double, Double),
                 elem: Triangle,
                 dist: Double
               ): (Double, Double, Double) = {
    val nVec = elem.nVector.getOrElse(
      throw new IllegalArgumentException("nVector is not defined")
    )
    val m = (
      nVec._1 * dist,
      nVec._2 * dist,
      nVec._3 * dist
    )
    Math.sub(xi, m)
  }

  def euclidean(
                 v1: (Double, Double, Double),
                v2: (Double, Double, Double)
               ): Double = {
    sqrt( (v1._1 - v2._1)*(v1._1 - v2._1) +
          (v1._2 - v2._2)*(v1._2 - v2._2) +
          (v1._3 - v2._3)*(v1._3 - v2._3) )
  }

  def ddot(
          u: (Double, Double, Double),
          v: (Double, Double, Double),
          n: (Double, Double, Double)
          ): Double = {
    (u._1-v._1) * n._1 + (u._2-v._2) * n._2 + (u._3-v._3) * n._3
  }

  //2 Vektoren subtrahieren
  def subVector(
               v1: Seq[Double],
               v2: Seq[Double]
               ): Seq[Double] = {
    import org.apache.spark.sql.SparkSession
    import org.apache.hadoop.fs.{FileSystem, Path}

    val spark = SparkSession.builder()
      .appName("readCsvAsSeq")
      .master("local[*]")
      .getOrCreate()
    import spark.implicits._

    val dfv1 = v1.toDF("v1")
    val dfv2 = v2.toDF("v2")

    //Vektoren mit Index zu joinen
    val dfv1wI = dfv1.withColumn("index1", monotonically_increasing_id())
    val dfv2wI = dfv2.withColumn("index2", monotonically_increasing_id())

    val result = dfv1wI
      .join(dfv2wI, dfv1wI("index1") === dfv2wI("index2"))
      .withColumn("sub", col("v1") - col("v2"))
      .select("sub")

    result
      .collect()
      .map(row => row.getDouble(0))   //Row zu Double
      .toSeq
  }
}
