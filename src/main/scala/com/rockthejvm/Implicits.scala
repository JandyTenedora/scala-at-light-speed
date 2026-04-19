package com.rockthejvm

object Implicits extends App {

  // --- Implicit parameters ---
  def greet(name: String)(implicit greeting: String): String = s"$greeting, $name!"

  implicit val defaultGreeting: String = "Hello"
  println(greet("Alice"))         // compiler injects defaultGreeting
  println(greet("Bob")("Hi"))     // explicit override

  // --- Implicit conversions (use sparingly) ---
  implicit def intToString(n: Int): String = s"number-$n"
  val s: String = 42              // auto-converted
  println(s)

  // --- Type classes: the idiomatic Scala pattern ---
  // A type class defines behaviour without modifying existing types.

  trait Serializer[A] {
    def serialize(value: A): String
  }

  // Instances for specific types
  implicit val intSerializer: Serializer[Int] = (value: Int) => value.toString
  implicit val stringSerializer: Serializer[String] = (value: String) => s""""$value""""

  case class Person(name: String, age: Int)
  implicit val personSerializer: Serializer[Person] =
    (p: Person) => s"""{"name":"${p.name}","age":${p.age}}"""

  // Type class interface
  def serialize[A](value: A)(implicit s: Serializer[A]): String = s.serialize(value)

  println(serialize(42))
  println(serialize("hello"))
  println(serialize(Person("Alice", 30)))

  // --- Context bounds (syntactic sugar for implicit parameter) ---
  def serializeList[A: Serializer](list: List[A]): String = {
    val s = implicitly[Serializer[A]]
    list.map(s.serialize).mkString("[", ",", "]")
  }

  println(serializeList(List(1, 2, 3)))
  println(serializeList(List("a", "b")))

  // --- Implicit classes (extension methods) ---
  implicit class RichString(s: String) {
    def shout: String = s.toUpperCase + "!!!"
    def isPalindrome: Boolean = s == s.reverse
  }

  println("hello".shout)
  println("racecar".isPalindrome)
  println("hello".isPalindrome)

  implicit class RichInt(n: Int) {
    def times(f: => Unit): Unit = (1 to n).foreach(_ => f)
  }

  3.times(println("knock"))

  // --- Ordering via implicits (used heavily in collections) ---
  case class Employee(name: String, salary: Int)

  implicit val bySalary: Ordering[Employee] = Ordering.by(_.salary)

  val employees = List(
    Employee("Charlie", 70000),
    Employee("Alice", 90000),
    Employee("Bob", 80000)
  )

  println(employees.sorted)
  println(employees.max)
  println(employees.min)
}
