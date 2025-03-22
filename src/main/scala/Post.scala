import scala.math._

case class BEM(
              model: Model,
              u: Array[Double],
              q: Array[Double],
              umol: Array[Double],
              qmol: Array[Double]
              )

//NESSie: bem/post.jl Zeile 65
object Post {

  val etol = 1.45e-8

  def φΩ(
          Ξ: Array[Array[Double]], //Beobachtungspunkte/Center/xi/ξ
          bem: BEM
        ): Array[Double] = {

    //result vector
    var φ = Array.fill(Ξ.size)(0.0)

    //φ  = -[W ⋅ u](ξ)
    φ = laplacecoll("DoubleLayer", φ, bem.model.elements, Ξ, bem.u).toArray
    φ.indices.foreach(i => φ(i) *= -1)

    //φ += [Vtilde ⋅ q](ξ)
    φ = laplacecoll("SingleLayer", φ, bem.model.elements, Ξ, bem.q).toArray
    //φ *= 1/4π
    φ.indices.foreach(i => φ(i) *= (1.0 / (4.0 * Pi)))

    //φ += 1/εΩ ⋅ φ*mol(ξ)
    val x = Potentials.φmol(Ξ, bem.model.charges)
    φ.indices.foreach(i => φ(i) += 1.0 / bem.model.params.εΩ * x(i))

    //Apply remaining prefactors:
    val factor = potprefactor()
    φ.indices.foreach(i => φ(i) *= factor)

    φ
  }


  def φΣ(
          Ξ: Array[Array[Double]],
          bem: BEM
        ): Array[Double] = {

    //result vector
    var φ = Array.fill(Ξ.size)(0.0)

    //φ  = -εΩ/εΣ ⋅ [Vtilde ⋅ (q + qmol)](ξ)
    var buf = bem.q.toArray
    buf.indices.foreach(i => buf(i) += 1.0 * bem.qmol(i))
    φ = laplacecoll("SingleLayer", φ, bem.model.elements, Ξ, buf).toArray
    φ.indices.foreach(i => φ(i) *= -bem.model.params.εΩ/bem.model.params.εΣ)

    //φ += [W ⋅ (u + umol)](ξ)
    buf = bem.u.toArray
    buf.indices.foreach(i => buf(i) += 1.0 * bem.umol(i))
    φ = laplacecoll("DoubleLayer", φ, bem.model.elements, Ξ, buf).toArray

    //Apply remaining prefactors:
    val factor = potprefactor()/ (4 * Pi)
    φ.indices.foreach(i => φ(i) *= factor)

    φ
  }






  //NESSie base/constants Zeile 29/55
  def potprefactor(): Double = {
    //Berechnung stimmt nicht, aber sollte sowieso 14.399... rauskommen
//    val ε0 = 1 / (4* Pi * 1e-7 * (299792458 * 299792458))
//    val ec = 1.602176e-9
//    ec / (4 * Pi) / ε0
    14.399639772478396
  }

  def laplacecoll(
                   ptype: String,
                   dest: Array[Double],
                   elements: Array[Triangle],
                   Ξ: Array[Array[Double]],
                   fvals: Array[Double]
                 ): Array[Double] = {
    var result = dest.toArray
    var ξ = Array(0.0, 0.0, 0.0)      //Wird überschrieben

    for ((elem, eidx) <- elements.zipWithIndex) {
      for ((obs, oidx) <- Ξ.zipWithIndex) {
        val dist =  Math.distance(obs.toArray, elem)    //Distance arbeitet mit Arrays

        //ξ = obs.toArray
        Array.copy(obs.toArray, 0, ξ, 0, obs.length) //Damit kein neues Array erstellt wird

        if (math.abs(dist) >= etol) {
          //ξ = Math.projectXi(ξ, elem, dist)
          val newXi = Math.projectXi(ξ, elem, dist)
          Array.copy(newXi, 0, ξ, 0, newXi.length)
        }

        if (ptype == "DoubleLayer") {
          result(oidx) += Kfun.laplacepot_double(ξ, elem, dist) * fvals(eidx)
        }
        else if (ptype == "SingleLayer") {
          result(oidx) += Vfun.laplacepot(ξ, elem, dist) * fvals(eidx)
        }
      }
    }

    result
  }
}

