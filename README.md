# Scala Notes

## `val` vs `def`

In Scala, `val` evaluates once at the point of definition and stores the result. `def` evaluates every time it is called.

```scala
val x = 2 + 3  // computed once, always 5
def x = 2 + 3  // recomputed on every use
```

Use `val` for constants and computed results. Use `def` for functions and anything that should be deferred or repeated.

`def` is the idiomatic default for methods. It is more general: it can be polymorphic, take multiple parameter lists, and use implicits. `val` functions are monomorphic and cannot take type parameters, which limits them:

```scala
def identity[A](x: A): A = x  // works

val identity = (x: A) => x     // does not compile in Scala 2
```

---

## Functions as First-Class Values

Scala treats functions as values. You can store them in `val`s, pass them as arguments, and return them from other functions. This is the foundation of functional programming in Scala.

```scala
val double = (x: Int) => x * 2

List(1, 2, 3).map(double)  // List(2, 4, 6)
```

Here `double` is passed to `map` just like any other value. You will use this constantly with `map`, `filter`, `flatMap`, and similar higher-order functions.

---

## Eta Expansion

Methods in Scala live on the JVM as methods, not as objects. `Function1`, `Function2`, etc. are actual objects with an `apply` method. When a context requires a function value but you provide a method reference, the compiler performs eta-expansion: it wraps the method in a lambda automatically.

```scala
def double(x: Int): Int = x * 2

// what the compiler generates under the hood:
val f: Int => Int = (x: Int) => double(x)

// you just write this, and the compiler handles it:
List(1, 2, 3).map(double)
```

Eta-expansion can fail when methods are overloaded, because the compiler cannot determine which overload to wrap:

```scala
def foo(x: Int): Int = x + 1
def foo(x: String): String = x + "!"

List(1, 2, 3).map(foo)  // error: ambiguous reference to overloaded definition
```

In this case, capturing the function upfront as a typed `val` makes the intent unambiguous:

```scala
val fooInt: Int => Int = foo
List(1, 2, 3).map(fooInt)
```

### Intent and readability

Beyond the technical distinction, `val` communicates that something is a pipeline stage or a value to be composed, rather than a method to be called. In transformation pipelines this distinction carries meaning:

```scala
val normalize: String => String       = _.trim.toLowerCase
val tokenize: String => List[String]  = _.split(" ").toList

val pipeline: String => List[String]  = normalize andThen tokenize
```

`andThen` composes two `Function1` values into one. `pipeline` is itself a `String => List[String]` — a single function that runs both steps in sequence. Using `val` here signals that these are composable stages, not imperative method calls.

---

## Abstract Classes vs Traits

Both define a type that other classes can extend, and both can contain abstract (unimplemented) and concrete (implemented) members.

**Traits** are the default choice. A class can mix in multiple traits simultaneously:

```scala
trait Flyable  { def fly(): Unit }
trait Swimmable { def swim(): Unit }

class Duck extends Flyable with Swimmable {
  def fly()  = println("flying")
  def swim() = println("swimming")
}
```

**Abstract classes** can only be extended once, but they can take constructor parameters — something traits cannot do in Scala 2:

```scala
abstract class Animal(val name: String) {
  def sound(): String
  def describe() = s"$name says ${sound()}"
}

class Dog(name: String) extends Animal(name) {
  def sound() = "woof"
}
```

Reach for an abstract class when you need constructor parameters, or when designing for Java interop (traits with concrete implementations produce messier JVM bytecode). Otherwise, default to traits.

Note: Scala 3 allows traits to take parameters, which makes abstract classes even rarer in modern code.

---

## Exceptions and Try Blocks

Scala uses the same exception hierarchy as Java (`Throwable` → `Exception` → specific exceptions). You can throw and catch them the same way:

```scala
throw new RuntimeException("something went wrong")
```

### Imperative style

```scala
try {
  val result = riskyOperation()
} catch {
  case e: RuntimeException => println(s"runtime error: ${e.getMessage}")
  case e: IOException      => println(s"io error: ${e.getMessage}")
} finally {
  // always runs — use for cleanup
}
```

The `catch` block uses pattern matching, which is why each branch starts with `case`.

### Functional style with `scala.util.Try`

The imperative style has a problem: exceptions are invisible in method signatures, and they unwind the stack silently. A caller has no way to know a method can fail without reading its implementation.

`scala.util.Try` solves this by capturing the result of a computation as either a `Success(value)` or a `Failure(exception)` — a plain value you can inspect, pass around, and compose:

```scala
import scala.util.{Try, Success, Failure}

val result: Try[Int] = Try(riskyOperation())

result match {
  case Success(value) => println(s"got $value")
  case Failure(e)     => println(s"failed: ${e.getMessage}")
}
```

Because `Try` is a value, you can chain operations on it without handling failure at every step:

```scala
Try(riskyOperation())
  .map(_ * 2)
  .getOrElse(0)
```

### Exception propagation

When a method does not catch an exception, it propagates up the call stack to the first caller with a matching `catch` block:

```scala
def readFile(path: String): String =
  Source.fromFile(path).mkString  // throws if file missing, propagates up

def loadConfig(): String =
  readFile("/etc/app/config.json")  // also propagates, no catch here

def main(): Unit =
  try {
    val config = loadConfig()
  } catch {
    case e: IOException => println("config missing")
  }
```

The exception thrown inside `readFile` skips `loadConfig` and lands in `main`. With `Try`, there is no invisible propagation — failure travels as a normal return value:

```scala
def readFile(path: String): Try[String]  = Try(Source.fromFile(path).mkString)
def loadConfig(): Try[String]            = readFile("/etc/app/config.json")

def main(): Unit =
  loadConfig() match {
    case Success(config) => // use it
    case Failure(e)      => println("config missing")
  }
```

---

## The IO Monad

Pure functions must return the same output for the same input. Side effects — reading files, calling APIs, printing output — violate this because they depend on or change the world outside the function.

`Try` handles failure as a value. The IO monad handles *effectful computation* as a value. Instead of performing a side effect, you describe it and return that description. The runtime executes it at a single point at the edge of your program.

```scala
// performs the effect immediately — not pure
def greet(): Unit = println("hello")

// describes the effect — pure, nothing runs yet
val greet: IO[Unit] = IO(println("hello"))
```

`greet` is now a value. You can pass it around, compose it, and test it without anything actually printing.

### Composing IO

The IO monad sequences effects using `flatMap`, expressed idiomatically via `for` comprehensions:

```scala
val program: IO[Unit] = for {
  _    <- IO(println("what's your name?"))
  name <- IO(scala.io.StdIn.readLine())
  _    <- IO(println(s"hello $name"))
} yield ()
```

Nothing runs until you call:

```scala
program.unsafeRunSync()  // Cats Effect
```

That single call at the edge of your program — effectively in `main` — is the only place effects happen. Everything else is pure description.

### Why this matters

Without IO, effectful calls fire the moment the line executes. With IO, effects are values you can compose, parallelise, and substitute in tests:

```scala
val readConfig: IO[Config] = IO(loadFromDisk())
val fetchUser: IO[User]    = IO(httpCall())

val program: IO[(Config, User)] = for {
  config <- readConfig
  user   <- fetchUser
} yield (config, user)
```

`program` is a pure value. You can run it, pass it to a test harness, or parallelise its steps with `parMapN` — none of which is possible if `loadFromDisk()` and `httpCall()` fire eagerly.

### Libraries

- **Cats Effect** — `IO[A]`, typeclass-driven ecosystem
- **ZIO** — `ZIO[R, E, A]`, environment and typed errors baked into the type

Both implement the same core idea.
