import scala.math._
import org.apache.commons.math3.util.FastMath
import scala.util.Random

object AsinBenchmark {
  def main(args: Array[String]): Unit = {

    val iterations = 1000000
    val benchmarkRounds = 10

    val timesAsin = for (_ <- 1 to benchmarkRounds) yield runBenchmarkAsin(iterations)
    val avgTimeAsin = timesAsin.sum / benchmarkRounds

    println(s"\nDurchschnittliche Gesamtlaufzeit für $iterations Berechnungen: $avgTimeAsin ms")
    println(s"Durchschnittliche Zeit pro asin-Berechnung: ${avgTimeAsin / iterations} ms")

    println("---------------------------------------------------------------------------------------------------------")

    val timesFMAsin = for (_ <- 1 to benchmarkRounds) yield runBenchmarkFMAsin(iterations)
    val avgTimeFMAsin = timesFMAsin.sum / benchmarkRounds

    println(s"\nDurchschnittliche Gesamtlaufzeit für $iterations Berechnungen: $avgTimeFMAsin ms")
    println(s"Durchschnittliche Zeit pro asin-Berechnung: ${avgTimeFMAsin / iterations} ms")


    val rmse = calculateAsinRMSE(1000000)
    println("RMSE(scala.Math.asin, FastMath.asin: " + rmse)
  }

  def runBenchmarkAsin(numIter: Int): Double = {
    val random = new Random()
    val values = Array.fill(numIter)(random.nextDouble() * 2 - 1) // Zufallswerte in [-1, 1]

    val startTime = System.nanoTime()

    for (i <- 0 until numIter) {
      asin(values(i))
    }

    val endTime = System.nanoTime()
    val durationMs = (endTime - startTime) / 1e6 // Umrechnung in ms

    println(f"Laufzeit: $durationMs%.3f ms") // Ergebnis nutzen
    durationMs
  }



  def runBenchmarkFMAsin(numIter: Int): Double = {
    val random = new Random()
    val values = Array.fill(numIter)(random.nextDouble() * 2 - 1) // Zufallswerte in [-1, 1]

    val startTime = System.nanoTime()
    for (i <- 0 until numIter) {
      FastMath.asin(values(i))
    }
    val endTime = System.nanoTime()

    val durationMs = (endTime - startTime) / 1e6 // Umrechnung in ms

    println(f"Laufzeit: $durationMs%.3f ms") // Ergebnis nutzen
    durationMs
  }

  def calculateAsinRMSE(numSamples: Int): Double = {
    val random = new Random()
    val values = Array.fill(numSamples)(random.nextDouble() * 2 - 1)

    val mathAsinValues = values.map(asin)
    val fastMathAsinValues = values.map(FastMath.asin)

    val squaredErrors = mathAsinValues.zip(fastMathAsinValues).map { case (x, y) => pow(x - y, 2) }
    sqrt(squaredErrors.sum / numSamples)
  }
}
