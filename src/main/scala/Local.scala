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


  //ToDo: vllt effizienter spark zu übergeben, anstatt immer neu zu erstellen
  def vectorb(
             model: Model
             ): Seq[Double] = {
    //Matrizen K und V
    val K = new RowMatrix(model.elements, model.elements, Kfun.Kfun)
    val V = new RowMatrix(model.elements, model.elements, Vfun.Vfun)

    //Vektoren umol und qmol
    val umol = Potentials.Umol(model)
    val qmol = Potentials.Qmol(model)

    //K * umol
    val KumolOutput = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\2lzxOutputs\\Kumol2lzx5k"
    //rowMult.rowMatrixVectorMult(K, umol, KumolOutput) //Ergebnis wird in KumolOutput geschrieben
    val Kumol = SeqCSVConverter.readCsvAsSeq(KumolOutput)

    //V * qmol
    val VqmolOutput = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\2lzxOutputs\\Vqmul2lzx5k"
    //rowMult.rowMatrixVectorMult(V, qmol, VqmolOutput) //Ergebnis wird in VqmolOutput geschrieben
    val Vqmol = SeqCSVConverter.readCsvAsSeq(VqmolOutput)

    //Kumol
    val leftPart = Kumol
    //1/2 * umol
    //val midPart = umol.map(x => 0.5 * x)
    val midPart = umol.map(x => 2 * Pi * x)
    //εΩ/εΣ * Vqmol
    val rightPart = Vqmol.map(x => (model.params.εΩ/model.params.εΣ) * x)
    //Kumol - 1/2 * umol
    val leftSubMid = Math.subVector(leftPart, midPart)
    //Kumol - 1/2 * umol - εΩ/εΣ * Vqmol
    Math.subVector(leftSubMid, rightPart)

//    val temp = Math.subVector(Kumol, (0.5*umol))
//    Math.subVector(temp, ((model.params.εΩ/model.params.εΣ) * Vqmol))
  }


  def secondVectorb(
                   u: Seq[Double],
                   elems: Seq[Triangle],
                   ): Seq[Double] = {

    val lhs = u.map(x => 2 * Pi * x)

    val rhs = rowMult.rowMatrixVectorMult(new RowMatrix(elems, elems, Kfun.Kfun), u) //Speichere den ab, brauche das aber eigentlich nicht

    val result = lhs.zip(rhs).map{ case (x,y) => x+y }

    result
  }
}
