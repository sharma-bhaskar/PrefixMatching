package com.prefix.core

object Trie {
  /** Immutable Node */
  final case class Node(child: Map[Char, Node], terminal: Boolean)

  /** trie from prefixes */
  def build(prefixes: Iterable[String]): Node = {
    final class MNode {
      val child = scala.collection.mutable.HashMap.empty[Char, MNode]
      var terminal = false
    }

    def insert(root: MNode, p: String): Unit = {
      var n = root
      var i = 0
      while (i < p.length) {
        val c = p.charAt(i)
        n = n.child.getOrElseUpdate(c, new MNode)
        i += 1
      }
      n.terminal = true
    }

    val root = new MNode
    val visit = new java.util.HashSet[String]()

    prefixes.iterator.filter(_.exists(!_.isWhitespace)).foreach { p =>
      if (!visit.contains(p)) {
        insert(root, p)
        visit.add(p)
      }
    }

    def freeze(m: MNode): Node =
      Node(m.child.iterator.map { case (ch, child) => ch -> freeze(child) }.toMap, m.terminal)

    freeze(root)
  }

  def longestPrefix(root: Node, s: String): Option[String] = {
    if (s == null || s.isEmpty) return None
    var i = 0
    var n = root
    var last = -1
    while (i < s.length) {
      val c = s.charAt(i)
      n.child.get(c) match {
        case None => i = s.length
        case Some(next) =>
          n = next
          if (n.terminal) last = i
          i += 1
      }
    }
    if (last >= 0) Some(s.substring(0, last + 1)) else None
  }

}
