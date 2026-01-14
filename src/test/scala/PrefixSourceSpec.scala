
import com.prefix.io.{FilePrefixSource, InMemoryPrefixSource}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import java.nio.file.{Files, Paths}
import scala.jdk.CollectionConverters._

class PrefixSourceSpec extends AnyFlatSpec with Matchers {

  "InMemoryPrefixSource" should "load provided lines" in {
    val source = InMemoryPrefixSource(List("line1", "line2", "line3"))
    source.load().toList shouldBe List("line1", "line2", "line3")
  }

  it should "handle empty list" in {
    val source = InMemoryPrefixSource(Nil)
    source.load().toList shouldBe Nil
  }

  it should "preserve order" in {
    val lines = List("z", "a", "m")
    val source = InMemoryPrefixSource(lines)
    source.load().toList shouldBe lines
  }

  "FilePrefixSource" should "load prefixes from file" in {
    val tempFile = Files.createTempFile("test", ".txt")
    try {
      Files.write(tempFile, List("foo", "bar", "baz").asJava)
      val source = FilePrefixSource(tempFile.toString)
      source.load().toList shouldBe List("foo", "bar", "baz")
    } finally {
      Files.deleteIfExists(tempFile)
    }
  }

  it should "handle empty file" in {
    val tempFile = Files.createTempFile("empty", ".txt")
    try {
      val source = FilePrefixSource(tempFile.toString)
      source.load().toList shouldBe Nil
    } finally {
      Files.deleteIfExists(tempFile)
    }
  }

  it should "trim lines and filter empty ones" in {
    val tempFile = Files.createTempFile("test", ".txt")
    try {
      Files.write(tempFile, List("  foo  ", "", "  bar  ", "   ").asJava)
      val source = FilePrefixSource(tempFile.toString)
      source.load().toList shouldBe List("foo", "bar")
    } finally {
      Files.deleteIfExists(tempFile)
    }
  }

  it should "use specified charset" in {
    val tempFile = Files.createTempFile("charset", ".txt")
    try {
      Files.write(tempFile, "café".getBytes("UTF-8"))
      val source = FilePrefixSource(tempFile.toString, "UTF-8")
      source.load().toList shouldBe List("café")
    } finally {
      Files.deleteIfExists(tempFile)
    }
  }

  it should "throw exception for non-existent file" in {
    val source = FilePrefixSource("/nonexistent/path/that/does/not/exist.txt")
    assertThrows[RuntimeException] {
      source.load()
    }
  }
}