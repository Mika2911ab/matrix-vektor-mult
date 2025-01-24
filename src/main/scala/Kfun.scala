import scala.math._
import org.apache.commons.math3.util.FastMath

object Kfun {
  val Kfun: (Triangle, Triangle) => Double = {
    (T1, T2) =>
      laplacecoll(T1.xi, T2)
  }

  val etol = 1.45e-8

  //distance Funktion die 3 Werte nimmt
  def project(
               xi: (Double, Double, Double),
               n: (Double, Double, Double),
               dist: Double
             ): (Double, Double, Double) = {
    Math.sub(xi, Math.smul(n, dist))

  }

  //NESSie Zeile 368
  def laplacecoll(
                   xi: (Double, Double, Double),
                   elem: Triangle
                 ): Double = {
    val dist = Math.distance(xi, elem)

    var xi_p = xi.copy()

    if (FastMath.abs(dist) >= etol) {
      xi_p = Math.projectXi(xi, elem, dist)
    }

    laplacepot_double(xi_p, elem, dist)
  }

  def laplacepot_double(
                         xi: (Double, Double, Double),
                         elem: Triangle,
                         dist: Double
                       ): Double = {

        laplacepot_double2(xi, elem.x, elem.y, elem.nVector, dist) +
        laplacepot_double2(xi, elem.y, elem.z, elem.nVector, dist) +
        laplacepot_double2(xi, elem.z, elem.x, elem.nVector, dist)
  }

  def laplacepot_double2(
                          xi: (Double, Double, Double),
                          x1: (Double, Double, Double),
                          x2: (Double, Double, Double),
                          normal: (Double, Double, Double),
                          dist: Double
                        ): Double = {

        val u1 = Math.sub(x1, xi)
        val u2 = Math.sub(x2, xi)
        val v = Math.sub(x2, x1)      //Unterschiedlich bei NESSie und CuNESSie

        //Side lengths
        val u1norm = Math.norm(u1)
        val u2norm = Math.norm(u2)
        val vnorm = Math.norm(v)

        val sinφ1 = Math.clamp(Math.cos(u1, u1norm, v, vnorm), -1.0, 1.0)
        val sinφ2 = Math.clamp(Math.cos(u2, u2norm, v, vnorm), -1.0, 1.0)

        val h = Math.cathethus(u1norm, sinφ1)

        if (Math.degenerate(h, sinφ1, sinφ2)) {
          0.0
        } else {


          if (FastMath.abs(dist) < etol) {
            0.0 //laplacepot_inPlane gibt einfach 0.0 zurück. xs * 0.0 = 0.0
          } else {
            val pot = laplacepot_inSpace(sinφ1, sinφ2, h, dist)

            val x = Math.dot(Math.cross(u1, u2), normal)
            FastMath.signum(x) * pot
          }
        }
  }

  def laplacepot_inSpace(
                          sinφ1: Double,
                          sinφ2: Double,
                          h: Double,
                          d: Double
                        ): Double = {

        val χ = FastMath.abs(d) / FastMath.sqrt(d*d + h*h)
        //Test: asin Berechnung mit FastMath
        FastMath.signum(d) * (FastMath.asin(χ * sinφ1) - FastMath.asin(sinφ1) - FastMath.asin(χ * sinφ2) + FastMath.asin(sinφ2))
        //signum(d) * (asin(χ * sinφ1) - asin(sinφ1) - asin(χ * sinφ2) + asin(sinφ2))
  }
}