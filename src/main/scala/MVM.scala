import org.apache.spark.mllib.linalg.{DenseVector}
import org.apache.spark.mllib.optimization.tfocs.TFOCS
import org.apache.spark.mllib.optimization.tfocs.VectorSpace._



object MVM {

  //Beispiel Workflow. Alle Standardwerte wie params, Partitions etc. unverändert
  def exampleWorkflow(
                     elementsPath: String, //Pfad zur .stl Datei mit Dreiecken
                     chargesPath: String,  //Pfad zur .pqr Datei mit Charges
                     Ξ: Array[Array[Double]]   //Beobachtungspunkte. Nur für das Postprocessing

                     ): Unit = {

    //1. Model erstellen
    val model = CreateModel(elementsPath, chargesPath)

    //2. Rechte Seite für das erste LGS bestimmen
    val firstLGSRHS = RHS_firstLGS(model)

    //3. erstes LGS mit TFOCS berechnen (Einmal ohne extra Berechnung der RHS, einmal mit)
    val FirstLGSresult = SolveFirstLGS(model, firstLGSRHS)
    val u = FirstLGSresult._1.values //Erster Werte des Ergebnisses ist der Vektor bzw. das u (als DenseVector).

    //4. Rechte Seite für das zweite LGS bestimmen
    val secondLGSRHS = RHS_secondLGS(model, u)

    //5. zweites LGS mit TFOCS berechnen
    val SecondLGSresult = SolveSecondLGS(model, secondLGSRHS)
    val q = SecondLGSresult._1.values //Erster Werte des Ergebnisses ist der Vektor bzw. das q (als DenseVector).

    //6. BEM erstellen
    val bem = CreateBEM(model, u, q)

    //7. Postprocessing
    val post = Postprocessing(Ξ, bem)
  }



//----------------------------------------------------------------------------------------------------------------------
  //1.
  //Model erstellen
  def CreateModel(
                   elemsPath: String,
                   chargesPath: String,
                   params: Option[Params] = None
                 ): Model = {
    new Model(
      elements = BinarySTLParser.readBinarySTL(elemsPath),
      charges = PqrReader.readPqr(chargesPath),
      params = params.getOrElse(Params())
    )
  }



//----------------------------------------------------------------------------------------------------------------------
  //2.
  //Rechte Seite für das erste LGS bestimmen
  def RHS_firstLGS(
                    model: Model
                  ): Array[Double] = {
    Local.vectorb(model)
  }



//----------------------------------------------------------------------------------------------------------------------
  //3.
  //erstes LGS mit TFOCS berechnen (Einmal ohne extra Berechnung der RHS, einmal mit)
  def SolveFirstLGS(
                   model: Model,
                   rhs: Array[Double], //(b)

                   lambda: Double = 1e-10,
                   maxIter: Int = 200,
                   partitions: Int = 8

                   ): (DenseVector, TFOCS.OptimizationData[DVector]) = {

    Solve.SolveFirstLGSWithTFOCS(model, rhs, lambda = lambda, MaxIterations = maxIter, Partitions = partitions)
  }
  def SolveFirstLGSwithoutRHS(
                     model: Model,
                     //rhs: Array[Double], //(b)

                     lambda: Double = 1e-10,
                     maxIter: Int = 200,
                     partitions: Int = 8

                   ): (DenseVector, TFOCS.OptimizationData[DVector]) = {

    val rhs = RHS_firstLGS(model)
    Solve.SolveFirstLGSWithTFOCS(model, rhs, lambda = lambda, MaxIterations = maxIter, Partitions = partitions)
  }



//----------------------------------------------------------------------------------------------------------------------
  //4.
  //Rechte Seite für das zweite LGS bestimmen
  def RHS_secondLGS(
                     model: Model,
                     u: Array[Double]
                   ): Array[Double] = {
    Local.secondVectorb(u, model.elements)
  }

  def RHS_secondLGS(
                     elems: Array[Triangle],
                     u: Array[Double]
                   ): Array[Double] = {
    Local.secondVectorb(u, elems)
  }



//----------------------------------------------------------------------------------------------------------------------
  //5.
  //zweites LGS mit TFOCS berechnen
  def SolveSecondLGS(
                     model: Model,
                     rhs: Array[Double],

                     lambda: Double = 1e-10,
                     maxIter: Int = 200,
                     partitions: Int = 8

                   ): (DenseVector, TFOCS.OptimizationData[DVector]) = {

    Solve.SolveWithTFOCS(model.elements, Vfun.Vfun, rhs, lambda = lambda, MaxIterations = maxIter, Partitions = partitions)
  }



//----------------------------------------------------------------------------------------------------------------------
  //6.
  //BEM erstellen
  def CreateBEM(
                 model: Model,
                 u: Array[Double],
                 q: Array[Double],
                 umol: Array[Double],
                 qmol: Array[Double]
               ): BEM = {
    new BEM(model = model, u = u, q = q, umol = umol, qmol = qmol)
  }

  def CreateBEM(
                 model: Model,
                 u: Array[Double],
                 q: Array[Double],
               ): BEM = {
    new BEM(model = model, u = u, q = q, umol = Potentials.Umol(model), qmol = Potentials.Qmol(model))
  }



//----------------------------------------------------------------------------------------------------------------------
  //7.
  //postprocessing
  def Postprocessing(
            Ξ: Array[Array[Double]], //Beobachtungspunkte/Center/xi/ξ
            bem: BEM
          ): (Array[Double], Array[Double]) = {
    (CalcφΩ(Ξ, bem), CalcφΣ(Ξ, bem))
  }
  //postprocessing: φΩ
  def CalcφΩ(
            Ξ: Array[Array[Double]], //Beobachtungspunkte/Center/xi/ξ
            bem: BEM
          ): Array[Double] = {
    Post.φΩ(Ξ, bem)
  }
  //postprocessing: φΣ
  def CalcφΣ(
              Ξ: Array[Array[Double]], //Beobachtungspunkte/Center/xi/ξ
              bem: BEM
            ): Array[Double] = {
    Post.φΣ(Ξ, bem)
  }



//----------------------------------------------------------------------------------------------------------------------
  //RMSE-Berechnen
  def RMSE(
          APath: String,
          BPath: String
          ): Double = {
    CalcRMSE.RMSEwithPaths(APath, BPath)
  }
  def RMSE(
          ASeq: Array[Double],
          BSeq: Array[Double]
          ): Double = {
    CalcRMSE.RMSEwithSequences(ASeq, BSeq)
  }
}
