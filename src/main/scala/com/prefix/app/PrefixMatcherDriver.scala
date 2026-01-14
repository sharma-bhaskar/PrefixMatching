package com.prefix.app

import com.prefix.io.{FilePrefixSource, InMemoryPrefixSource}
import com.prefix.service.PrefixMatcherService

import java.util.Locale

object PrefixMatcherDriver extends App {

  private def lower(s: String): String = s.toLowerCase(Locale.ROOT)  //Normalization Function

  def runDemo(): Unit = {
    println("Scala Prefix matcher Demo")
    println("=" * 50)

    // Service for in memory prefixes  and case sensitivity we are using lower
    val simpleSvc = PrefixMatcherService(
      InMemoryPrefixSource(List("foo", "tru", "true", "bar", "baz")),
      normalize = lower // case-insensitive demo; use identity for exact-case
    )

    val testCases = List(
      "trueCaller" -> "true",
      "trumphet" -> "tru",
      "foobar" -> "foo",
      "bazooka" -> "baz",
      "nomatch" -> "No match"
    )

    println("Simple Prefix Matching:")

    testCases.foreach { case (input, expected) =>
      val result = simpleSvc.find(input).getOrElse("No match")
      println(f"Input: $input%-15s -> Result: $result%-10s (Expected: $expected)")
    }
    println("\n" + "=" * 50)

    try {
      val fileSvc = PrefixMatcherService(FilePrefixSource("sample_prefixes.txt"), normalize = lower)

      val fileTestCases = List(
        "2y3fKTS123",
        "KAWeqIextra",
        "XfhdWmoretext",
        "nonexistent123"
      )

      println("Sample Prefixes File Matching:")
      fileTestCases.foreach { input =>
        val result = fileSvc.find(input).getOrElse("No match")
        println(f"Input: $input%-20s -> Longest Prefix: $result")
      }

      // Hot reload example (copy-on-write swap  mechanism)
      fileSvc.reload(InMemoryPrefixSource(List("hello", "help", "helium")))
      println("\nAfter reload:")
      println(fileSvc.find("heliport").getOrElse("No match")) // -> "heli"

    } catch {
      case e: Exception => // handle missing file
        println(s"Error loading sample prefixes: ${e.getMessage}")
        println("Make sure sample_prefixes.txt is in the current directory")
    }
  }

  runDemo()

}
