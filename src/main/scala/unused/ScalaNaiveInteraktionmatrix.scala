package unused

object ScalaNaiveInteraktionmatrix {
  def main(args: Array[String]): Unit = {


    def Interaktionmatrix(rowelems: Array[Int], colelems: Array[Int], func: (Int, Int) => Int): Array[Array[Int]] = {
      val matrix = Array.ofDim[Int](rowelems.length, colelems.length)

      for (i <- rowelems.indices) {
        for (j <- colelems.indices) {
          matrix(i)(j) = func(rowelems(i), colelems(j))
        }
      }

      matrix.foreach(row => println(row.mkString(", ")))
      matrix
    }

    val rowelems = Array(5)
    val colelems = Array(42, 40)

    def add(a: Int, b: Int): Int = a+b
    def const(a: Int, b: Int): Int = 0

    Interaktionmatrix(rowelems, colelems, add)
  }
}