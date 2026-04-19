package com.rockthejvm

object FunctionalProgramming extends App {

  // --- Functions are values: FunctionN traits under the hood ---
  val adder: Function2[Int, Int, Int] = new Function2[Int, Int, Int] {
    override def apply(a: Int, b: Int): Int = a + b
  }
  println(adder(2, 3))

  // Syntactic sugar for the above
  val adderLambda: (Int, Int) => Int = (a, b) => a + b
  println(adderLambda(2, 3))

  // --- Higher-order functions (HOFs) ---
  val aMappedList = List(1, 2, 3).map(x => x * 2)
  println(aMappedList)

  val aFlatMappedList = List(1, 2, 3).flatMap(x => List(x, x * 2))
  println(aFlatMappedList)

  val aFilteredList = List(1, 2, 3, 4, 5).filter(_ % 2 == 0)
  println(aFilteredList)

  // --- Chaining HOFs ---
  val pairs = List(1, 2, 3).flatMap(n => List('a', 'b').map(c => s"$n-$c"))
  println(pairs)

  // --- reduce and fold ---
  val sum = List(1, 2, 3, 4, 5).reduce(_ + _)
  println(sum)

  val sumWithFold = List(1, 2, 3, 4, 5).foldLeft(0)(_ + _)
  println(sumWithFold)

  val product = List(1, 2, 3, 4).foldRight(1)(_ * _)
  println(product)

  // --- Currying ---
  val curriedAdder: Int => Int => Int = a => b => a + b
  val add5 = curriedAdder(5)
  println(add5(3))

  def curriedMul(a: Int)(b: Int): Int = a * b
  val triple = curriedMul(3) _
  println(triple(7))

  // --- Partial application ---
  def multiply(a: Int, b: Int): Int = a * b
  val double = multiply(2, _: Int)
  println(double(10))

  // --- Function composition ---
  val addOne: Int => Int = _ + 1
  val doubleIt: Int => Int = _ * 2
  val addOneThenDouble = addOne andThen doubleIt
  val doubleFirst = addOne compose doubleIt
  println(addOneThenDouble(3)) // (3+1)*2 = 8
  println(doubleFirst(3))      // (3*2)+1 = 7

  // --- By-name parameters (lazy evaluation) ---
  def byNameParam(x: => Int): Int = {
    println("Evaluating...")
    x + x
  }
  println(byNameParam({ println("Computing x"); 5 }))

  // --- Lazy vals ---
  lazy val lazyVal: Int = {
    println("Lazy evaluated")
    42
  }
  println("Before lazy access")
  println(lazyVal)
  println(lazyVal) // not re-evaluated
}
