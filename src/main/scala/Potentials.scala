import scala.math._

object Potentials {
  //Definition von umol in NESSie:
  // bem.local.jl - Zeile 84: umol = model.params.εΩ .\   φmol(model)
  //Definition von φmol in NESSie:
  // base.potentials.jl - Zeilen 79-101
  def Umol(
            model: Model
          ): Seq[Double] = {
    //model.params.εΩ / φmol(model)
    val φmolVec = φmol(model)
    φmolVec.map(x => (x /model.params.εΩ))
  }

  //aufstellen des Vektors
  def φmol(
            model: Model
          ): Seq[Double] = {

    model.elements.map(ξ => φmol(ξ.xi, model.charges))
  }

  //Bestimmen der einzelnen Werte
  def φmol(
            ξ: (Double, Double, Double),
            charges: Seq[Charge]
          ): Double = {

    val tolerance = 1e-10
    if (charges.isEmpty) {
      0.0
    } else {
      charges.map(q => (q.value / max(Math.euclidean(ξ, q.pos), tolerance)))
        .sum
    }
  }

  //Definition von qmol in NESSie:
  // bem.local.jl - Zeile 85: umol = qmol = model.params.εΩ .\ ∂ₙφmol(model)
  //Definition von ∂ₙφmol in NESSie:
  // base.potentials.jl - Zeilen 128-140
  def Qmol(
            model: Model
          ): Seq[Double] = {
    val DelnφmolVec = Delnφmol(model)
    DelnφmolVec.map(x => (x / model.params.εΩ))
  }

  def Delnφmol( //Syntaxerror mit ∂ₙφmol
                model: Model
              ): Seq[Double] = {
    model.elements.map(ξ => Delnφmol(ξ, model.charges))
  }

  def Delnφmol(
                ξ: Triangle,
                charges: Seq[Charge]
              ): Double = {
    if (charges.isEmpty) {
      0.0
    } else {
      val nVec = ξ.nVector.getOrElse(
        throw new IllegalArgumentException("nVector is not defined")
      )
      -charges.map(q => q.value * Math.ddot(ξ.xi, q.pos, nVec) / pow(Math.euclidean(ξ.xi, q.pos), 3))
        .sum
    }
  }

}
