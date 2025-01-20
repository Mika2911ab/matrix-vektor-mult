//object ScalaLazyInteraktionmatrix {
//  def main(args: Array[String]): Unit = {
//
//    //Interaktionsmatrix (lazy)
//    class LazyInteraktionmatrix(rowelems: LazyList[Int], colelems: LazyList[Int], func: (Int, Int) => Int) {
//
//      def get(rowIndex: Int, colIndex:Int): Int = {
//        val rowElem = rowelems(rowIndex)
//        val colElem = colelems(colIndex)
//        func(rowElem, colElem)
//      }
//    }
//
//    val rowelems = LazyList(5)
//    val colelems = LazyList(42, 40)
//
//    def add(a: Int, b: Int): Int = a + b
//
//    val matrix = new LazyInteraktionmatrix(rowelems, colelems, add)
//    println(s"matrix(0,0): ${matrix.get(0, 0)}")
//
//  }
//}