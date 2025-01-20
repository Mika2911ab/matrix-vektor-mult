import scala.math._

object Vfun {
  val Vfun: (Triangle, Triangle) => Double = {
    (T1, T2) =>
      val dist = Math.distance(T1.xi, T2)
      //val etol = 1e-10
      val etol = 1.45e-8

      //laplacepot(T1.xi, T2, dist)

      var xi_p = T1.xi.copy()

      if (abs(dist) >= etol) {
        xi_p = Math.projectXi(T1.xi, T2, dist)
      }

      laplacepot(xi_p, T2, dist)
  }

  //NESSIE Zeile 50.
  //CuNESSIE Zeile 22
  //Erstmal ohne dat. might add later
  def laplacepot(
                  xi: (Double, Double, Double),
                  elem: Triangle,
                  dist: Double
                ): Double = {
    val nVec = elem.nVector.getOrElse(
      throw new IllegalArgumentException("nVector is not defined")
    )

      val a = laplacepot(xi, elem.x, elem.y, nVec, dist)
      val b = laplacepot(xi, elem.y, elem.z, nVec, dist)
      val c = laplacepot(xi, elem.z, elem.x, nVec, dist)
      a+b+c
  }

  //NESSIE Zeile 92
  //CuNESSIE Zeile 33
  def laplacepot(
                  xi: (Double, Double, Double),
                  x1: (Double, Double, Double),
                  x2: (Double, Double, Double),
                  normal: (Double, Double, Double),
                  dist: Double
                ): Double = {
    //triangle sides
    val u1 = Math.sub(x1, xi)
    val u2 = Math.sub(x2, xi)
    val v = Math.sub(x2, x1)

    //Side lengths
    val u1norm = Math.norm(u1)
    val u2norm = Math.norm(u2)
    val vnorm = Math.norm(v)

    val sinφ1 = Math.clamp(Math.cos(u1, u1norm, v, vnorm), -1.0, 1.0)
    val sinφ2 = Math.clamp(Math.cos(u2, u2norm, v, vnorm), -1.0, 1.0)

    val h = Math.cathethus(u1norm, sinφ1)

    //val etol = 1e-10
    val etol = 1.45e-8
    if (Math.degenerate(h, sinφ1, sinφ2)) {
      0.0
    } else {
      val pot = if (abs(dist) < etol) {
        laplacepotInPlane(sinφ1, sinφ2, h, dist)
      } else {
        laplacepotInSpace(sinφ1, sinφ2, h, dist)
      }
      val temp = Math.sign(u1, u2, normal) * pot
      temp
    }
  }

  //NESSIE Zeile 175
  def laplacepotInPlane(
                         sinφ1: Double,
                         sinφ2: Double,
                         h: Double,
                         dist: Double
                       ): Double = {
    //println("PLANE")
    h * log((1+sinφ2) * (1-sinφ1) / ((1-sinφ2) * (1+sinφ1))) / 2
  }

  //NESSIE 394
  def logterm(
               χ2: Double,
               sinφ: Double
             ): Double = {
    val term1 = sqrt(1 - χ2 * sinφ*sinφ)
    val term2 = sqrt(1 - χ2) * sinφ
    (term1 + term2) / (term1 - term2)
  }

  //NESSIE Zeile 193
  def laplacepotInSpace(
                         sinφ1: Double,
                         sinφ2: Double,
                         h: Double,
                         dist: Double
                       ): Double = {
    //println("SPACE")
    val d = abs(dist)
    val χ2 = d*d / (d*d + h*h)
    val χ  = sqrt(χ2)

    val result = h * log(logterm(χ2, sinφ2) / logterm(χ2, sinφ1)) / 2

    val finalResult = result + d * (asin(χ * sinφ2) - asin(sinφ2) - asin(χ * sinφ1) + asin(sinφ1))

    finalResult
  }
}
