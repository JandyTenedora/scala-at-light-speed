package com.rockthejvm

object ObjectOrientation extends App {

  // --- Classes and instances ---
  class Animal {
    val age: Int = 0
    def eat(): Unit = println("I'm eating")
  }

  val anAnimal = new Animal
  anAnimal.eat()

  // --- Constructor params and inheritance ---
  class Dog(val name: String) extends Animal {
    override def eat(): Unit = println(s"$name is eating")
  }

  val aDog = new Dog("Lassie")
  aDog.eat()

  // --- Subtype polymorphism ---
  val aDeclaredAnimal: Animal = new Dog("Hachi")
  aDeclaredAnimal.eat() // calls Dog's eat() at runtime

  // --- Abstract classes ---
  abstract class WalkingAnimal {
    val hasLegs: Boolean = true
    def walk(): Unit
  }

  // --- Traits (interfaces with optional implementation) ---
  trait Carnivore {
    def eat(animal: Animal): Unit
    val preferredMeal: String = "anything"
  }

  trait Philosopher {
    def ?!(thought: String): Unit
  }

  class Crocodile extends WalkingAnimal with Carnivore with Philosopher {
    override def walk(): Unit = println("Croc is walking")
    override def eat(animal: Animal): Unit = println(s"I'm a croc and I eat ${animal.getClass.getSimpleName}")
    override def ?!(thought: String): Unit = println(s"I was thinking: $thought")
  }

  val aCroc = new Crocodile
  aCroc.walk()
  aCroc.eat(aDog)
  aCroc ?! "What if I could fly?"

  // --- Singleton objects ---
  object MySingleton {
    val myVal = 42
    def myMethod(): String = "I'm a singleton"
    def apply(x: Int): Int = x + 1
  }

  println(MySingleton.myMethod())
  println(MySingleton(5)) // calls apply

  // --- Companions: object paired with a class of the same name ---
  class Counter(val count: Int)
  object Counter {
    def apply(start: Int = 0): Counter = new Counter(start)
  }

  val c = Counter(10)
  println(c.count)

  // --- Case classes: immutable data containers, pattern-match friendly ---
  case class Person(name: String, age: Int)

  val p1 = Person("Alice", 30)
  val p2 = p1.copy(age = 31)
  println(p1)
  println(p2)
  println(p1 == Person("Alice", 30)) // structural equality

  // --- Exceptions ---
  def riskyMethod(): String = throw new RuntimeException("Boom")

  val result: String = try {
    riskyMethod()
  } catch {
    case e: RuntimeException => s"Caught: ${e.getMessage}"
  } finally {
    println("Always runs")
  }
  println(result)

  // --- Generics ---
  abstract class MyList[+A]
  case object Empty extends MyList[Nothing]
  case class Cons[+A](head: A, tail: MyList[A]) extends MyList[A]

  val myList: MyList[Int] = Cons(1, Cons(2, Cons(3, Empty)))
  println(myList)
}
