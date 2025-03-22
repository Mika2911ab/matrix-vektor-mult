import scala.math._
import org.apache.spark.sql.SparkSession

object Local {

  def matrixA(
               model: Model
             ): RowMatrix = {

    val elements = model.elements
    val params = model.params

    //Funktion für die Matrix A
    //0.5 * (1 + εΩ/εΣ)*I + (εΩ/εΣ - 1)*K
    def Afunc(
               t1: Triangle,
               t2: Triangle
             ): Double = {
      2 * Pi * LHSfunc(t1, t2) + RHSfunc(t1,t2)
      //0.5 * LHSfunc(t1, t2) + RHSfunc(t1,t2)
    }

    //Wichtig:  Für mein I nehme ich an, dass kein Dreieck doppelt vorliegt, da ich durch (t1 == t2) teste ob der Wert 1
    //          oder 0 sein muss. Sollte es exakt das gleiche Dreieck mehrmals geben (sinnlos) ist es keine
    //          Identitätsmatrix.
    //ToDo: Identitätsmatrix als eigene Klasse (mit fester Funktion)

    //(1 + εΩ/εΣ) * I
    def LHSfunc(
               t1: Triangle,
               t2: Triangle
               ): Double = {
      //if (t1 == t2){
      if (t1.x.sameElements(t2.x) && t1.y.sameElements(t2.y) && t1.z.sameElements(t2.z)) {
        1.0 + (params.εΩ/params.εΣ)
      } else {
        0.0
      }
    }

    //(εΩ/εΣ - 1) * K
    def RHSfunc(
               t1: Triangle,
               t2: Triangle
               ): Double = {
      ((params.εΩ/params.εΣ) - 1) * Kfun.Kfun(t1, t2)
    }

    new RowMatrix(elements, elements, Afunc)
  }


  def vectorb(
             model: Model
             ): Array[Double] = {
    //Matrizen K und V
    val K = new RowMatrix(model.elements, model.elements, Kfun.Kfun)
    val V = new RowMatrix(model.elements, model.elements, Vfun.Vfun)

    //Vektoren umol und qmol
    val umol = Potentials.Umol(model)
    val qmol = Potentials.Qmol(model)

    //K * umol
    val Kumol = rowMult.rowMatrixVectorMult(K, umol)

    //V * qmol
    val Vqmol = rowMult.rowMatrixVectorMult(V, qmol)

    //Kumol
    val leftPart = Kumol
    //2Pi * umol
    val midPart = umol.map(x => 2 * Pi * x)
    //εΩ/εΣ * Vqmol
    val rightPart = Vqmol.map(x => (model.params.εΩ/model.params.εΣ) * x)
    //Kumol - 2Pi * umol
    val leftSubMid = Math.subVector(leftPart, midPart)
    //Kumol - 2Pi * umol - εΩ/εΣ * Vqmol
    Math.subVector(leftSubMid, rightPart)
  }

  def secondVectorb(
                   u: Array[Double],
                   elems: Array[Triangle],
                   ): Array[Double] = {

    val lhs = u.map(x => 2 * Pi * x)

    val rhs = rowMult.rowMatrixVectorMult(new RowMatrix(elems, elems, Kfun.Kfun), u)

    val result = lhs.zip(rhs).map{ case (x,y) => x+y }

    result
  }
}
