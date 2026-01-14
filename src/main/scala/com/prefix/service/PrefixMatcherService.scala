package com.prefix.service

import com.prefix.core.Trie
import com.prefix.core.Trie.Node
import com.prefix.io.PrefixSource

import java.util.concurrent.atomic.AtomicReference


/**
 * Thread safe service pattern for prefix matching
 *  - Read are wait free
 *  - write are copy on write; build new trie then atomic set
 *  - Normalization is a func param
 * */
final class PrefixMatcherService private(
                                          private val normalize: String => String,
                                          private val ref: AtomicReference[Node]
                                        ) {

  /**
   * Longest matching prefix for an input string
   * */
  def find(input: String): Option[String] = {
    if (input == null) None
    else Trie.longestPrefix(ref.get(), normalize(input))
  }

  /**
   * rebuild trie from the soruce and swap it
   * */
  def reload(source: PrefixSource): Unit = {
    val raw = source.load()
    val norm = raw.iterator.map(normalize).toList
    val root = Trie.build(norm)
    ref.set(root)
  }
}

object PrefixMatcherService {
  def apply(source: PrefixSource, normalize: String => String = identity): PrefixMatcherService = {
    val ref = new AtomicReference[Node](Trie.build(Nil))
    val svc = new PrefixMatcherService(normalize, ref)
    svc.reload(source)
    svc
  }
}
