package com.rockthejvm

object AdvancedTypes extends App {

  // --- Type aliases ---
  type StringMap[V] = Map[String, V]
  val scores: StringMap[Int] = Map("Alice" -> 95, "Bob" -> 82)
  println(scores)

  // --- Variance ---
  // Covariant: if Dog <: Animal then List[Dog] <: List[Animal]
  class Container[+A](val value: A)
  val animalContainer: Container[Any] = new Container[Int](42)
  println(animalContainer.value)

  // Contravariant: if Dog <: Animal then Printer[Animal] <: Printer[Dog]
  class Printer[-A] {
    def print(value: A): Unit = println(value)
  }
  val printer: Printer[String] = new Printer[Any]
  printer.print("hello")

  // --- Upper type bounds: A must be a subtype of B ---
  class Cage[A <: Animal](val animal: A)

  abstract class Animal { def name: String }
  class Cat(val name: String) extends Animal
  class Dog(val name: String) extends Animal

  val catCage = new Cage(new Cat("Whiskers"))
  println(catCage.animal.name)

  // --- Lower type bounds: A must be a supertype of B ---
  def widen[A >: Cat](list: List[A]): List[A] = list
  val widened = widen(List(new Cat("Tom")))
  println(widened)

  // --- Self types: requires another trait to be mixed in ---
  trait Logging {
    def log(msg: String): Unit = println(s"[LOG] $msg")
  }

  trait Service { self: Logging =>
    def start(): Unit = {
      log("Service starting")
      println("Service started")
    }
  }

  object MyService extends Service with Logging
  MyService.start()

  // --- Structural types (duck typing) ---
  type Closeable = { def close(): Unit }

  def cleanup(resource: Closeable): Unit = resource.close()

  val fakeResource = new { def close(): Unit = println("Resource closed") }
  cleanup(fakeResource)

  // --- Type projections ---
  class Outer {
    class Inner
    def newInner: Inner = new Inner
  }

  val o1 = new Outer
  val o2 = new Outer
  val inner1: o1.Inner = o1.newInner
  // val inner2: o1.Inner = o2.newInner // would not compile — path-dependent types

  // --- Higher-kinded types ---
  trait Functor[F[_]] {
    def map[A, B](fa: F[A])(f: A => B): F[B]
  }

  implicit val listFunctor: Functor[List] = new Functor[List] {
    override def map[A, B](fa: List[A])(f: A => B): List[B] = fa.map(f)
  }

  implicit val optionFunctor: Functor[Option] = new Functor[Option] {
    override def map[A, B](fa: Option[A])(f: A => B): Option[B] = fa.map(f)
  }

  def double[F[_]](container: F[Int])(implicit functor: Functor[F]): F[Int] =
    functor.map(container)(_ * 2)

  println(double(List(1, 2, 3)))
  println(double(Option(5)))

  // --- Partial functions ---
  val isEven: PartialFunction[Int, String] = {
    case n if n % 2 == 0 => s"$n is even"
  }

  println(isEven.isDefinedAt(4))
  println(isEven.isDefinedAt(3))
  println(isEven.lift(4))
  println(isEven.lift(3))

  val isOdd: PartialFunction[Int, String] = {
    case n if n % 2 != 0 => s"$n is odd"
  }

  val combined = isEven orElse isOdd
  println(List(1, 2, 3, 4).map(combined))
}
