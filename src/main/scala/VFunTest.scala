object VfunTest {
  def main(args: Array[String]): Unit = {

    val t1 = Triangle(
      x = (82.845695, 56.159374, 1.1007462),
      y = (84.22926, 55.762936, 0.09900761),
      z = (82.768, 54.485695, 0.0),
      nVector = Some((-0.4001412, 0.5164783, -0.75705826))
    )
    val t1xi = t1.xi

    val t2 = Triangle(
      x = (75.10198, 45.2437, 1.64608),
      y = (81.18765, 42.409313, 3.9690223),
      z = (76.11993, 40.698143, 4.041552),
      nVector = Some((0.13519919, -0.4380697, -0.888716))
    )

    val t3 = Triangle(
      x = (81.406494, 49.65352, 0.34297228),
      y = (79.59504, 46.702824, 1.1856399),
      z = (78.63774, 49.740646, 0.30750465),
      nVector = Some((0.0036043175, -0.27664766, -0.9609647))
    )



    val t2xi = t2.xi

    println("----------------VFun-Tests----------------")

    //t1 t1
    val result1 = Vfun.Vfun(t1, t1)
    println("result1: " + result1)

    //t2 t2
    val result2 = Vfun.Vfun(t2, t2)
    println("result2: " + result2)

    //t1 t2
    val result3 = Vfun.Vfun(t1, t2)
    println("result3: " + result3)

    //t2 t1
    val result4 = Vfun.Vfun(t2, t1)
    println("result4: " + result4)

    //t3 t3
    val result5 = Vfun.Vfun(t3, t3)
    println("result5: " + result5)

    //t3 t1
    val result6 = Vfun.Vfun(t3, t1)
    println("result6: " + result6)

    //t2 t3
    val result7 = Vfun.Vfun(t2, t3)
    println("result7: " + result7)

    println("----------------KFun-Tests----------------")

    //t1 t1
    val result1k = Kfun.Kfun(t1, t1)
    println("result1: " + result1k)

    //t2 t2
    val result2k = Kfun.Kfun(t2, t2)
    println("result2: " + result2k)

    //t1 t2
    val result3k = Kfun.Kfun(t1, t2)
    println("result3: " + result3k)

    //t2 t1
    val result4k = Kfun.Kfun(t2, t1)
    println("result4: " + result4k)

    //t3 t3
    val result5k = Kfun.Kfun(t3, t3)
    println("result5: " + result5k)

    //t3 t1
    val result6k = Kfun.Kfun(t3, t1)
    println("result6: " + result6k)

    //t2 t3
    val result7k = Kfun.Kfun(t2, t3)
    println("result7: " + result7k)

    val tSTL1 = Triangle(
      x = (82.84569549560547, 43.35820007324219, -2.5625336170196533),
      y = (84.22926330566406, 42.961761474609375, -3.564272165298462),
      z = (82.76799774169922, 41.68452072143555, -3.6632797718048096),
      nVector = Some((-0.40014121682804027, 0.5164782790935794, -0.7570582499516865))
    )

    val tSTL2 = Triangle(
      x = (75.10198211669922, 32.44252395629883, -2.017199754714966),
      y = (81.18765258789062, 29.608139038085938, 0.305742472410202),
      z = (76.11992645263672, 27.896970748901367, 0.3782724440097809),
      nVector = Some((0.13519918774563489, -0.43806971368063063, -0.8887159870221143))
    )

    val tSTL3 = Triangle(
      x = (81.406494140625, 36.85234451293945, -3.320307493209839),
      y = (79.59503936767578, 33.901649475097656, -2.47763991355896),
      z = (78.63774108886719, 36.93947219848633, -3.3557751178741455),
      nVector = Some((0.003604317561357852, -0.27664764318189144, -0.9609646665808382))
    )


    println("----------------STL-Tests----------------")
    val m11 = Kfun.Kfun(tSTL1, tSTL1)
    val m12 = Kfun.Kfun(tSTL1, tSTL2)
    val m13 = Kfun.Kfun(tSTL1, tSTL3)
    val m21 = Kfun.Kfun(tSTL2, tSTL1)
    val m22 = Kfun.Kfun(tSTL2, tSTL2)
    val m23 = Kfun.Kfun(tSTL2, tSTL3)
    val m31 = Kfun.Kfun(tSTL3, tSTL1)
    val m32 = Kfun.Kfun(tSTL3, tSTL2)
    val m33 = Kfun.Kfun(tSTL3, tSTL3)

    print(m11 + " ")
    print(m12 + " ")
    println(m13 + " ")

    print(m21 + " ")
    print(m22 + " ")
    println(m23 + " ")

    print(m31 + " ")
    print(m32 + " ")
    println(m33 + " ")

    println("----------------WASISTDERFEHLER???----------------")

    //Dashier ist das Dreieck, dass eingelesen wird bei Spark.
    val idktri = Triangle( //Hab ich mir printen lassen
      x = (82.84569549560547,43.35820007324219,-2.5625336170196533),
      y = (84.22926330566406,42.961761474609375,-3.564272165298462),
      z = (82.76799774169922,41.68452072143555,-3.6632797718048096),
      Some((-0.4001418948173523,0.5164786577224731,-0.7570575475692749))) //Der NormalenVektor ist leicht anders

    val uff = Triangle( //Dieses Dreiecke wird bei Julia eingelesen
      x = (82.84569549560547, 43.35820007324219, -2.5625336170196533),
      y = (84.22926330566406, 42.961761474609375, -3.564272165298462),
      z = (82.76799774169922, 41.68452072143555, -3.6632797718048096),
      nVector = Some((-0.40014121682804027, 0.5164782790935794, -0.7570582499516865))
    )

    val eignichtNEG6 = Kfun.Kfun(idktri, idktri)
    val eigdasgleiche = Kfun.Kfun(uff, uff)

    println("Eig. nicht -6: " + eignichtNEG6)
    val same = idktri==tSTL1
    println("gleich??? " + same)
    println("Eig. das gleiche? " + eigdasgleiche)

    val triPath = "C:\\Users\\mikae\\OneDrive\\Desktop\\Bachelorarbeit\\Data\\1c4k-15k.stl"
    val triangles = BinarySTLParser.readBinarySTL(triPath)
    println("erstes Tri: " + triangles.take(1))

    println("----------------Gleichheitstest???----------------")

    val s1 = Triangle(
      x = (82.84569549560547, 43.35820007324219, -2.5625336170196533),
      y = (84.22926330566406, 42.961761474609375, -3.564272165298462),
      z = (82.76799774169922, 41.68452072143555, -3.6632797718048096),
      nVector = Some((-0.40014121682804027, 0.5164782790935794, -0.7570582499516865))
    )

    val s2 = Triangle(
      x = (82.84569549560547, 43.35820007324219, -2.5625336170196533),
      y = (84.22926330566406, 42.961761474609375, -3.564272165298462),
      z = (82.76799774169922, 41.68452072143555, -3.6632797718048096),
      nVector = Some((-0.40014121682804027, 0.5164782790935794, -0.7570582499516865))
    )

    println("Gleich? " + (s1==s2))



  }
}
