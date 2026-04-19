package com.rockthejvm

object ForComprehensions extends App {

  // --- For-comprehensions are syntactic sugar over flatMap/map/filter ---

  // This:
  val pairs = for {
    n <- List(1, 2, 3)
    c <- List('a', 'b')
  } yield s"$n-$c"
  println(pairs)

  // Desugars to:
  val pairsDesugared = List(1, 2, 3).flatMap(n => List('a', 'b').map(c => s"$n-$c"))
  println(pairsDesugared)

  // --- Guards (if filters) ---
  val evens = for {
    n <- List(1, 2, 3, 4, 5, 6)
    if n % 2 == 0
  } yield n
  println(evens)

  // Desugars to:
  val evensDesugared = List(1, 2, 3, 4, 5, 6).withFilter(_ % 2 == 0).map(identity)
  println(evensDesugared)

  // --- For-comprehensions over Option ---
  def findUser(id: Int): Option[String] = if (id == 1) Some("Alice") else None
  def findEmail(name: String): Option[String] = if (name == "Alice") Some("alice@example.com") else None

  val email: Option[String] = for {
    name  <- findUser(1)
    email <- findEmail(name)
  } yield email
  println(email)

  val noEmail: Option[String] = for {
    name  <- findUser(99) // None short-circuits
    email <- findEmail(name)
  } yield email
  println(noEmail)

  // --- For-comprehensions over Either ---
  def parseAge(s: String): Either[String, Int] =
    s.toIntOption.toRight(s"'$s' is not a valid age")

  def validateAge(age: Int): Either[String, Int] =
    if (age >= 0 && age < 150) Right(age) else Left(s"Age $age is out of range")

  val validAge: Either[String, Int] = for {
    parsed    <- parseAge("30")
    validated <- validateAge(parsed)
  } yield validated
  println(validAge)

  val invalidAge: Either[String, Int] = for {
    parsed    <- parseAge("abc")
    validated <- validateAge(parsed)
  } yield validated
  println(invalidAge)

  // --- For without yield (side effects only) ---
  for {
    n <- List(1, 2, 3)
    if n % 2 != 0
  } println(s"Odd: $n")

  // --- Nested value binding ---
  case class Config(host: String, port: Int)

  def getHost: Option[String] = Some("localhost")
  def getPort: Option[Int] = Some(8080)

  val config: Option[Config] = for {
    host <- getHost
    port <- getPort
  } yield Config(host, port)
  println(config)
}
