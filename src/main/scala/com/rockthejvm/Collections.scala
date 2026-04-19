package com.rockthejvm

object Collections extends App {

  // --- List ---
  val aList = List(1, 2, 3, 4, 5)
  println(aList.head)
  println(aList.tail)
  println(aList.map(_ * 2))
  println(aList.filter(_ % 2 == 0))
  println(aList.flatMap(x => List(x, -x)))
  println(aList.foldLeft(0)(_ + _))
  println(aList.zip(List("a", "b", "c", "d", "e")))
  println(aList.take(3))
  println(aList.drop(3))
  println(aList.grouped(2).toList)

  // --- Range ---
  val r = (1 to 10).toList
  println(r)
  val stepped = (1 to 10 by 2).toList
  println(stepped)

  // --- Vector: fast indexed access, immutable ---
  val v = Vector(1, 2, 3, 4, 5)
  println(v(2))
  println(v.updated(2, 99))

  // --- Set ---
  val aSet = Set(1, 2, 3, 2, 1)
  println(aSet)              // no duplicates
  println(aSet.contains(3))
  println(aSet + 4)
  println(aSet - 2)

  // --- Map ---
  val aMap = Map("Alice" -> 30, "Bob" -> 25, "Charlie" -> 35)
  println(aMap("Alice"))
  println(aMap.get("Dave"))       // Option[Int]
  println(aMap.getOrElse("Dave", 0))
  println(aMap + ("Dave" -> 28))
  println(aMap - "Bob")
  println(aMap.keys.toList)
  println(aMap.values.toList)
  println(aMap.map { case (k, v) => k -> (v + 1) })

  // --- Option: safe null replacement ---
  val someValue: Option[Int] = Some(42)
  val noValue: Option[Int] = None

  println(someValue.map(_ * 2))
  println(noValue.map(_ * 2))
  println(someValue.getOrElse(0))
  println(noValue.getOrElse(0))
  println(someValue.filter(_ > 50))
  println(someValue.flatMap(x => if (x > 10) Some(x) else None))

  def riskyDiv(a: Int, b: Int): Option[Int] =
    if (b == 0) None else Some(a / b)

  println(riskyDiv(10, 2))
  println(riskyDiv(10, 0))

  // --- Either: error handling with context ---
  def safeDivide(a: Int, b: Int): Either[String, Int] =
    if (b == 0) Left("Division by zero") else Right(a / b)

  val result1 = safeDivide(10, 2)
  val result2 = safeDivide(10, 0)

  println(result1)
  println(result2)

  result1 match {
    case Right(v) => println(s"Got: $v")
    case Left(e)  => println(s"Error: $e")
  }

  println(result1.map(_ * 3))
  println(result2.map(_ * 3))

  // --- Chaining Options and Eithers in for-comprehensions ---
  val combined: Option[Int] = for {
    a <- Some(10)
    b <- Some(5)
    c <- riskyDiv(a, b)
  } yield c * 2

  println(combined)

  val combinedEither: Either[String, Int] = for {
    a <- safeDivide(10, 2)
    b <- safeDivide(a, 1)
  } yield b + 1

  println(combinedEither)
}
