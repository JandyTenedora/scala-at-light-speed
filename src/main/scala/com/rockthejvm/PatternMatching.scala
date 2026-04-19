package com.rockthejvm

object PatternMatching extends App {

  // --- Basic match on value ---
  val x = 3
  val description = x match {
    case 1 => "one"
    case 2 => "two"
    case 3 => "three"
    case _ => "something else"
  }
  println(description)

  // --- Match on case class ---
  case class Person(name: String, age: Int)

  val alice = Person("Alice", 30)
  val greeting = alice match {
    case Person(n, a) if a >= 18 => s"$n is an adult"
    case Person(n, _)            => s"$n is a minor"
  }
  println(greeting)

  // --- Match on sealed hierarchy ---
  sealed trait Shape
  case class Circle(radius: Double) extends Shape
  case class Rectangle(w: Double, h: Double) extends Shape
  case object Unknown extends Shape

  def area(shape: Shape): Double = shape match {
    case Circle(r)        => Math.PI * r * r
    case Rectangle(w, h)  => w * h
    case Unknown          => 0.0
  }

  println(area(Circle(3)))
  println(area(Rectangle(4, 5)))
  println(area(Unknown))

  // --- Match on type ---
  def whatIs(x: Any): String = x match {
    case i: Int    => s"Int: $i"
    case s: String => s"String: $s"
    case _         => "unknown"
  }

  println(whatIs(42))
  println(whatIs("hello"))
  println(whatIs(3.14))

  // --- Match on list structure ---
  val aList = List(1, 2, 3)
  val listDesc = aList match {
    case Nil          => "empty"
    case head :: Nil  => s"one element: $head"
    case head :: tail => s"head=$head, tail=$tail"
  }
  println(listDesc)

  // --- Tuple destructuring ---
  val pair = (1, "one")
  val (num, word) = pair
  println(s"$num = $word")

  val tupleDesc = pair match {
    case (1, w) => s"one maps to $w"
    case (n, w) => s"$n maps to $w"
  }
  println(tupleDesc)

  // --- Pattern matching in for-comprehensions ---
  val pairs = List((1, "a"), (2, "b"), (3, "c"))
  for ((n, s) <- pairs) println(s"$n -> $s")

  // --- Name binding in patterns ---
  val anotherList = List(1, 2, 3, 4)
  val bound = anotherList match {
    case head :: (second :: rest) => s"first=$head, second=$second, rest=$rest"
    case _ => "other"
  }
  println(bound)
}
