// class MasterCalculator (
//     private val addCalculator: AddCalculator,
//     private val subtractCalculator: SubtractCalculator,
//     private val multiplyCalculator: MultiplyCalculator,
//     private val divideCalculator: DivideCalculator
// ) {
//     fun calculate(a: Double, b: Double, operation: String): Double {
//         return when (operation) {
//             "add" -> addCalculator.add(a, b)
//             "subtract" -> subtractCalculator.subtract(a, b)
//             "multiply" -> multiplyCalculator.multiply(a, b)
//             "divide" -> divideCalculator.divide(a, b)
//             else -> throw IllegalArgumentException("Invalid operation")
//         }
//     }
// }

// your application interface
interface Calculator {
  fun calculateAverage(numbers: List<Double>): Double
}

// closed third-party library class that we cannot modify
class VendorCalculator {
    fun calculateAverage(numbers: List<Double>): Double {
        return numbers.average() 
    }
}

// Adapter Pattern to adapt the VendorCalculator to our Calculator interface
class VendorCalculatorAdapter(private val vendorCalculator: VendorCalculator) : Calculator {
    override fun calculateAverage(numbers: List<Double>): Double {
        return vendorCalculator.calculateAverage(numbers)
    }
}

// here we are injecting the Calculator dependency using the constructor of the SchoolOfficialApp class
class SchoolOfficialApp(private val calculator: Calculator) {

  // this function can not be test in isolation because it depends on the VendorCalculator
  // we fixed that by using the Adapter pattern and passing in a Calculator interface instead of the VendorCalculator directly
  fun calculateGrade(homeworks: List<Double>, midterm: Double, finalExam: Double): String {
    // val homeworkAverage = homeworks.average()
    // val averageCalculator = AverageCalculator() 
    val homeworkAverage = calculator.calculateAverage(homeworks)
    val finalScore = 0.4 * homeworkAverage + 0.3 * midterm + 0.3 * finalExam

    return when {
        finalScore >= 90 -> "A"
        finalScore >= 80 -> "B"
        finalScore >= 70 -> "C"
        finalScore >= 60 -> "D"
        else -> "F"
    }
  }
}

// To test specific cases, we can create a mock implementation of the Calculator interface that returns a fixed average value.
class MockAverageCalculatorForGradeB : Calculator {
    override fun calculateAverage(numbers: List<Double>): Double {
        // return a fixed value for testing
        return 85.0
    }
}

// write a test for the calculateGrade function
fun testCalculateGrade() {
  val app = SchoolOfficialApp(MockAverageCalculatorForGradeB())
  
  // testing that this list of homeworks [90.0, 80.0, 70.0] with midterm 85.0 and finalExam 95.0 returns a grade of B
  val grade1 = app.calculateGrade(listOf(90.0, 80.0, 70.0), 85.0, 95.0)
  println("Test 1: Expected B, got $grade1")
}

fun main() {

  // Main Code - Production
  // calculateGrade function depends on the third-party library class VendorCalculator, which we cannot modify.
  // We can use the Adapter pattern to adapt the VendorCalculator to our Calculator interface.
  println("Running main code...")
  val vendorCalculator = VendorCalculator()
  println("VendorCalculator average of [90.0, 80.0, 70.0]: ${vendorCalculator.calculateAverage(listOf(90.0, 80.0, 70.0))}") // Output: VendorCalculator average of [90.0, 80.0, 70.0]: 80.0
  val adapter = VendorCalculatorAdapter(vendorCalculator)
  println("Adapter average of [90.0, 80.0, 70.0]: ${adapter.calculateAverage(listOf(90.0, 80.0, 70.0))}") // Output: Adapter average of [90.0, 80.0, 70.0]: 80.0
  val app = SchoolOfficialApp(adapter)
  println("app: $app")
  val grade = app.calculateGrade(listOf(90.0, 80.0, 70.0), 85.0, 95.0)
  println("Final Grade: $grade") // Output: Final Grade: B

  println("secret code")

  // Test Code - Testing Harness
  testCalculateGrade()
}
