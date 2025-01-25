import org.apache.commons.math3.util.FastMath

object Kfun {
  val Kfun: (Triangle, Triangle) => Double = {
    (T1, T2) =>
      laplacecoll(T1.xi, T2)
  }

  val etol = 1.45e-8

  //distance Funktion die 3 Werte nimmt
  def project(
               xi: Array[Double],
               n: Array[Double],
               dist: Double
             ): Array[Double] = {
    Math.sub(xi, Math.smul(n, dist))

  }

  //NESSie Zeile 368
  def laplacecoll(
                   xi: Array[Double],
                   elem: Triangle
                 ): Double = {
    val dist = Math.distance(xi, elem)

    val xi_p = if(FastMath.abs(dist) >= etol) Math.projectXi(xi, elem, dist) else xi

    laplacepot_double(xi_p, elem, dist)
  }

  def laplacepot_double(
                         xi: Array[Double],
                         elem: Triangle,
                         dist: Double
                       ): Double = {

        laplacepot_double2(xi, elem.x, elem.y, elem.nVector, dist) +
        laplacepot_double2(xi, elem.y, elem.z, elem.nVector, dist) +
        laplacepot_double2(xi, elem.z, elem.x, elem.nVector, dist)
  }

  def laplacepot_double2(
                          xi: Array[Double],
                          x1: Array[Double],
                          x2: Array[Double],
                          normal: Array[Double],
                          dist: Double
                        ): Double = {

//19/18/18
    val u1 = Math.sub(x1, xi)
    val u2 = Math.sub(x2, xi)
    val v = Math.sub(x2, x1)      //Unterschiedlich bei NESSie und CuNESSie
//22/22/22

    val u1norm = Math.norm(u1)
    val u2norm = Math.norm(u2)
    val vnorm = Math.norm(v)
//22/24/22/23

    val sinφ1 = Math.clamp(Math.cos(u1, u1norm, v, vnorm), -1.0, 1.0)
    val sinφ2 = Math.clamp(Math.cos(u2, u2norm, v, vnorm), -1.0, 1.0)
//22/22/21

    val h = Math.cathethus(u1norm, sinφ1)
//23/22/21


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
//23/23/23/23
        val χ = FastMath.abs(d) / FastMath.sqrt(d*d + h*h)
//23/23/25/22
        FastMath.signum(d) * (
          FastMath.asin(χ * sinφ1) -
          FastMath.asin(sinφ1) -
          FastMath.asin(χ * sinφ2) +
          FastMath.asin(sinφ2))
//58/57/57
  }

  //Etwa 5sec schneller
  //Macht nur kleine Fälle schneller
//  def fastAsin(x: Double): Double = {
//    if (x.abs < 0.1) {
//      x + (x * x * x) / 6 + (x * x * x * x * x) / 120
//    } else {
//      FastMath.asin(x)
//    }
//  }





}