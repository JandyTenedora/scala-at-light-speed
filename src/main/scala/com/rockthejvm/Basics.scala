package com.rockthejvm  // defines namespace

object Basics extends App { 
  /* 
   Object defines singleton, one instance of Basics
   App is a trait from Scala standard library, makes Basics an executable program
   */

  val meaningOfLife: Int = 42 //define a value, const
  val aBoolean = false // compiler can figure out the type

  val aString = "Scala writing"
  val aComposedString = "a" + "2"
  val anInterpolatedString = s"The meaning of life is $meaningOfLife"


  // expressions are structures that can be reduced to a value
  val anExpression = 2 + 3

  // if-expression 
  val ifExpression = if (meaningOfLife > 43) 56 else 999
  // in other langauges, meaningOfLife > 43 ? 56 : 999

  val chainedExpression = //unique scala thing
    if (meaningOfLife > 43) 56
    else if (meaningOfLife < 0) -2
    else 0

  val aCodeBlock = {
    val aLocalValue = 67
    aLocalValue + 3
  }

  println(aCodeBlock)
}
