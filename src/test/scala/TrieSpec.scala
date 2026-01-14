import com.prefix.core.Trie
import org.scalacheck.Prop.forAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.prop.TableDrivenPropertyChecks.whenever
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks

class TrieSpec extends AnyFlatSpec with Matchers with ScalaCheckPropertyChecks {
  "Trie.build" should "build a trie from empty list" in {
    val trie = Trie.build(Nil)
    Trie.longestPrefix(trie, "anything") shouldBe None
  }

  it should "build a trie from single prefix" in {
    val trie = Trie.build(List("hello"))
    Trie.longestPrefix(trie, "hello") shouldBe Some("hello")
    Trie.longestPrefix(trie, "hell") shouldBe None
    Trie.longestPrefix(trie, "hello world") shouldBe Some("hello")
  }

  it should "build a trie from multiple prefixes" in {
    val trie = Trie.build(List("foo", "bar", "baz"))
    Trie.longestPrefix(trie, "foobar") shouldBe Some("foo")
    Trie.longestPrefix(trie, "bazooka") shouldBe Some("baz")
    Trie.longestPrefix(trie, "bartender") shouldBe Some("bar")
  }

  it should "handle duplicate prefixes gracefully" in {
    val trie = Trie.build(List("test", "test", "test"))
    Trie.longestPrefix(trie, "testing") shouldBe Some("test")
  }

  it should "handle prefixes with special characters" in {
    val trie = Trie.build(List("a-b", "c_d", "e.f"))
    Trie.longestPrefix(trie, "a-bc") shouldBe Some("a-b")
    Trie.longestPrefix(trie, "c_de") shouldBe Some("c_d")
    Trie.longestPrefix(trie, "e.fg") shouldBe Some("e.f")
  }

  it should "handle unicode characters" in {
    val trie = Trie.build(List("café", "naïve", "😀"))
    Trie.longestPrefix(trie, "café latte") shouldBe Some("café")
    Trie.longestPrefix(trie, "naïve approach") shouldBe Some("naïve")
    Trie.longestPrefix(trie, "😀 smile") shouldBe Some("😀")
  }

  it should "handle very long prefixes" in {
    val longPrefix = "a" * 1000
    val trie = Trie.build(List(longPrefix))
    Trie.longestPrefix(trie, longPrefix + "extra") shouldBe Some(longPrefix)
  }

  "Trie.longestPrefix" should "return None for empty string input" in {
    val trie = Trie.build(List("test"))
    Trie.longestPrefix(trie, "") shouldBe None
  }

  it should "return None for null input" in {
    val trie = Trie.build(List("test"))
    Trie.longestPrefix(trie, null) shouldBe None
  }

  it should "find the longest prefix among nested prefixes" in {
    val trie = Trie.build(List("a", "aa", "aaa", "aaaa"))
    Trie.longestPrefix(trie, "aaaaa") shouldBe Some("aaaa")
    Trie.longestPrefix(trie, "aaa") shouldBe Some("aaa")
    Trie.longestPrefix(trie, "aa") shouldBe Some("aa")
    Trie.longestPrefix(trie, "a") shouldBe Some("a")
  }

  it should "handle partial matches correctly" in {
    val trie = Trie.build(List("abc", "abd", "abe"))
    Trie.longestPrefix(trie, "abc") shouldBe Some("abc")
    Trie.longestPrefix(trie, "abd") shouldBe Some("abd")
    Trie.longestPrefix(trie, "ab") shouldBe None
    Trie.longestPrefix(trie, "abx") shouldBe None
  }

  it should "handle case sensitivity" in {
    val trie = Trie.build(List("Test", "TEST", "test"))
    Trie.longestPrefix(trie, "Test") shouldBe Some("Test")
    Trie.longestPrefix(trie, "TEST") shouldBe Some("TEST")
    Trie.longestPrefix(trie, "test") shouldBe Some("test")
    Trie.longestPrefix(trie, "Tes") shouldBe None
  }

  it should "handle whitespace in prefixes" in {
    val trie = Trie.build(List(" hello", "world ", " both "))
    Trie.longestPrefix(trie, " hello world") shouldBe Some(" hello")
    Trie.longestPrefix(trie, "world test") shouldBe Some("world ")
    Trie.longestPrefix(trie, " both sides") shouldBe Some(" both ")
  }

  it should "handle numeric prefixes" in {
    val trie = Trie.build(List("123", "456", "7890"))
    Trie.longestPrefix(trie, "12345") shouldBe Some("123")
    Trie.longestPrefix(trie, "4567") shouldBe Some("456")
    Trie.longestPrefix(trie, "789012") shouldBe Some("7890")
  }

  it should "handle mixed alphanumeric prefixes" in {
    val trie = Trie.build(List("a1", "b2c", "d3e4"))
    Trie.longestPrefix(trie, "a1b") shouldBe Some("a1")
    Trie.longestPrefix(trie, "b2c3") shouldBe Some("b2c")
    Trie.longestPrefix(trie, "d3e4f") shouldBe Some("d3e4")
  }

  // Property-based tests
  "Trie" should "always find exact prefix matches" in {
    forAll { (prefix: String, suffix: String) =>
      whenever(prefix.nonEmpty && suffix.nonEmpty) {
        val trie = Trie.build(List(prefix))
        Trie.longestPrefix(trie, prefix + suffix) shouldBe Some(prefix)
      }
    }
  }

  it should "never find matches for completely different strings" in {
    forAll { (prefix: String, input: String) =>
      whenever(prefix.nonEmpty && input.nonEmpty && !input.startsWith(prefix)) {
        val trie = Trie.build(List(prefix))
        Trie.longestPrefix(trie, input) should not be Some(prefix)
      }
    }
  }
}
