package com.rockthejvm

import scala.concurrent.{Future, Promise, Await}
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration._
import scala.util.{Success, Failure, Try}

object Concurrency extends App {

  // --- Future: a value that will be available eventually ---
  val aFuture: Future[Int] = Future {
    Thread.sleep(100)
    42
  }

  // --- Transforming futures with map/flatMap ---
  val doubled: Future[Int] = aFuture.map(_ * 2)
  val chained: Future[String] = aFuture.flatMap(n => Future(s"Result: $n"))

  // --- Handling completion with callbacks ---
  aFuture.onComplete {
    case Success(v) => println(s"Got: $v")
    case Failure(e) => println(s"Failed: ${e.getMessage}")
  }

  // --- for-comprehension over futures ---
  val f1 = Future { Thread.sleep(50); 10 }
  val f2 = Future { Thread.sleep(50); 20 }

  val combined: Future[Int] = for {
    a <- f1
    b <- f2
  } yield a + b

  combined.onComplete {
    case Success(v) => println(s"Combined: $v")
    case Failure(e) => println(s"Error: ${e.getMessage}")
  }

  // --- Running futures in parallel (start before sequencing) ---
  val pf1 = Future { Thread.sleep(100); 100 }
  val pf2 = Future { Thread.sleep(100); 200 }

  val parallelResult: Future[Int] = for {
    a <- pf1
    b <- pf2
  } yield a + b

  // --- Future.sequence: List[Future[A]] => Future[List[A]] ---
  val futures = List(
    Future(1),
    Future(2),
    Future(3)
  )

  val sequenced: Future[List[Int]] = Future.sequence(futures)
  sequenced.onComplete {
    case Success(list) => println(s"All results: $list")
    case Failure(e)    => println(s"One failed: ${e.getMessage}")
  }

  // --- Try: synchronous error handling (no Future needed) ---
  def riskyParse(s: String): Try[Int] = Try(s.toInt)

  println(riskyParse("42"))
  println(riskyParse("abc"))

  val tryResult: Try[Int] = for {
    a <- riskyParse("10")
    b <- riskyParse("5")
  } yield a + b
  println(tryResult)

  // --- Promise: manually completing a Future ---
  val promise = Promise[Int]()
  val futureFromPromise: Future[Int] = promise.future

  Future {
    Thread.sleep(50)
    promise.success(99)
  }

  futureFromPromise.onComplete {
    case Success(v) => println(s"Promise delivered: $v")
    case Failure(e) => println(s"Promise failed: ${e.getMessage}")
  }

  // Block so the app doesn't exit before futures complete
  Await.result(parallelResult, 2.seconds)
  Await.result(sequenced, 2.seconds)
  Await.result(futureFromPromise, 2.seconds)
  Thread.sleep(200)
}
