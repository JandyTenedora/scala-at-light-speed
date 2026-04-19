package com.rockthejvm

object ObjectOrientation extends App {

  class Animal {
    val age: Int = 0
    def eat() = println("I'm eating")
  }

  val anAnimal = new Animal

  class Dog(val name: String) extends Animal
  val aDog = new Dog("Lassie")

  aDog.name

  val aDecalredAnimal: Animal = new Dog("Hachi")
}
