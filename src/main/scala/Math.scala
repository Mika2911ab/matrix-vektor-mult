import scala.math._
//import org.apache.spark.sql.functions._
import org.apache.spark.sql.functions.{col, monotonically_increasing_id}
import org.apache.spark.sql.SparkSession
import org.apache.commons.math3.util.FastMath



object Math {
  def dot(
           u: Array[Double],
           v: Array[Double]
         ): Double = {
    u(0) * v(0) +
    u(1) * v(1) +
    u(2) * v(2)
  }

  def distance(
                q: Array[Double],
                elem: Triangle
              ): Double = {
    dot(q, elem.nVector) - elem.distorig
  }

  def sub(
           u: Array[Double],
           v: Array[Double]
         ): Array[Double] = {
    Array((u(0) - v(0)), (u(1) - v(1)), (u(2) - v(2)))
  }

  def norm(
          u: Array[Double]
          ): Double = {

    FastMath.sqrt(u(0) * u(0) + u(1) * u(1) + u(2) * u(2))
  }

  def cos(
           u: Array[Double],
           unorm: Double,
           v: Array[Double],
           vnorm: Double
         ): Double = {
    dot(u,v) / (unorm * vnorm)
  }

  def clamp(
           x: Double,
           lo: Double,
           hi: Double
           ): Double = {
    FastMath.max(lo, FastMath.min(hi, x))
  }

  def cathethus(
               hyp: Double,
               cos_theta: Double
               ): Double = {
    FastMath.sqrt(hyp*hyp * (1.0 - cos_theta*cos_theta))
  }

  def degenerate(
                  h: Double,
                  sinφ1: Double,
                  sinφ2: Double
                ): Boolean = {

    val etol = 1.45e-8
    FastMath.max(0.0, h) < etol ||
      1.0 - FastMath.abs(sinφ1) < etol ||
      1.0 - FastMath.abs(sinφ2) < etol ||
      FastMath.abs(sinφ1 - sinφ2) < etol
  }

  //sign aus NESSIE. In CuNESSIE ist das anders
  def sign(
            u: Array[Double],
            v: Array[Double],
            n: Array[Double]
          ): Double = {
    val result =
      ((u(1)*v(2) - u(2)*v(1)) * n(0)) +
      ((u(2)*v(0) - u(0)*v(2)) * n(1)) +
      ((u(0)*v(1) - u(1)*v(0)) * n(2))

    FastMath.signum(result)
  }

  def smul(
          v: Array[Double],
          s: Double
          ): Array[Double] = {
    Array(
      s * v(0),
      s * v(1),
      s * v(2)
    )
  }

  def cross(
           u: Array[Double],
           v: Array[Double]
           ): Array[Double] = {
    Array(
      u(1) * v(2) - u(2) * v(1),
      u(2) * v(0) - u(0) * v(2),
      u(0) * v(1) - u(1) * v(0)
    )
  }

  def projectXi(
                 xi: Array[Double],
                 elem: Triangle,
                 dist: Double
               ): Array[Double] = {
    val m = Array(
      elem.nVector(0) * dist,
      elem.nVector(1) * dist,
      elem.nVector(2) * dist
    )
    Math.sub(xi, m)
  }

  def euclidean(
                 v1: Array[Double],
                v2: Array[Double]
               ): Double = {
    FastMath.sqrt(  (v1(0) - v2(0))*(v1(0) - v2(0)) +
                    (v1(1) - v2(1))*(v1(1) - v2(1)) +
                    (v1(2) - v2(2))*(v1(2) - v2(2)) )
  }

  def ddot(
          u: Array[Double],
          v: Array[Double],
          n: Array[Double]
          ): Double = {
    (u(0)-v(0)) * n(0) + (u(1)-v(1)) * n(1) + (u(2)-v(2)) * n(2)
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
