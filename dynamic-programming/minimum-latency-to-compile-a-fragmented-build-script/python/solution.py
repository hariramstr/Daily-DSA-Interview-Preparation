"""
Title: Minimum Latency to Compile a Fragmented Build Script

Problem Description:
A build system receives a target script string `target` of length `n` that must be
assembled exactly from left to right. You are also given `m` reusable code fragments.
Fragment `i` is a string `parts[i]` with an associated compile latency `cost[i]`.
You may use any fragment any number of times.

To assemble the final script, repeatedly choose a fragment and append it to the
already-built prefix, but only if the fragment matches the next characters of
`target` exactly. Your goal is to build the entire `target` string with minimum
total latency. If it is impossible, return `-1`.

This is not a simple shortest-string problem because fragments may overlap in
usefulness, may have repeated prefixes, and many fragments can match at the same
position. An efficient solution is expected for large inputs.

Return the minimum total compile latency needed to form `target`.
"""

from collections import deque
from typing import Deque, Dict, List, Optional, Tuple


class AhoCorasickNode:
    """
    Node used in the Aho-Corasick automaton.

    Each node represents a prefix of one or more fragment strings.
    """

    def __init__(self) -> None:
        """
        Initialize an empty trie/automaton node.

        Time complexity: O(1)
        Space complexity: O(1)
        """
        self.next: Dict[str, int] = {}
        self.fail: int = 0
        self.output_link: int = -1
        self.depth: int = 0
        self.word_cost: Optional[int] = None


class Solution:
    def __init__(self) -> None:
        """
        Prepare the solution object.

        Time complexity: O(1)
        Space complexity: O(1)
        """
        self.nodes: List[AhoCorasickNode] = [AhoCorasickNode()]

    def _add_word(self, word: str, word_cost: int) -> None:
        """
        Insert one fragment into the trie and keep only the minimum cost for
        identical fragment strings.

        Args:
            word: Fragment string to insert.
            word_cost: Cost associated with this fragment.

        Returns:
            None

        Time complexity: O(len(word))
        Space complexity: O(len(word)) in the worst case for new nodes
        """
        current: int = 0

        # Walk character by character through the trie.
        # If the edge does not exist, create a new node.
        for ch in word:
            if ch not in self.nodes[current].next:
                new_index: int = len(self.nodes)
                self.nodes[current].next[ch] = new_index
                new_node = AhoCorasickNode()
                new_node.depth = self.nodes[current].depth + 1
                self.nodes.append(new_node)
            current = self.nodes[current].next[ch]

        # Multiple identical fragments may appear with different costs.
        # Since using the same exact string with a higher cost is never helpful,
        # we store only the minimum cost for that terminal node.
        if self.nodes[current].word_cost is None:
            self.nodes[current].word_cost = word_cost
        else:
            self.nodes[current].word_cost = min(self.nodes[current].word_cost, word_cost)

    def _build_automaton(self) -> None:
        """
        Build failure links and output links for the Aho-Corasick automaton.

        Failure link:
            If we cannot continue matching from a node using a character,
            we jump to the longest proper suffix that is also a trie prefix.

        Output link:
            Points to the next node on the failure chain that corresponds to
            a complete fragment. This lets us enumerate all matched fragments
            ending at a position efficiently.

        Returns:
            None

        Time complexity: O(total number of trie edges)
        Space complexity: O(number of trie nodes)
        """
        queue: Deque[int] = deque()

        # Initialize BFS from the root's direct children.
        # Their failure link is always the root.
        for ch, child in self.nodes[0].next.items():
            self.nodes[child].fail = 0
            if self.nodes[child].word_cost is not None:
                self.nodes[child].output_link = child
            else:
                self.nodes[child].output_link = -1
            queue.append(child)

        # Standard BFS over trie nodes to compute failure links.
        while queue:
            node_index = queue.popleft()

            for ch, child_index in self.nodes[node_index].next.items():
                # Start from the failure link of the current node and try to
                # follow character ch until we find a valid transition or reach root.
                fail_state = self.nodes[node_index].fail
                while fail_state != 0 and ch not in self.nodes[fail_state].next:
                    fail_state = self.nodes[fail_state].fail

                if ch in self.nodes[fail_state].next:
                    self.nodes[child_index].fail = self.nodes[fail_state].next[ch]
                else:
                    self.nodes[child_index].fail = 0

                # Build output link:
                # If the failure node itself is terminal, point to it.
                # Otherwise inherit its output link.
                fail_target = self.nodes[child_index].fail
                if self.nodes[fail_target].word_cost is not None:
                    self.nodes[child_index].output_link = fail_target
                else:
                    self.nodes[child_index].output_link = self.nodes[fail_target].output_link

                queue.append(child_index)

        # Root is a special case.
        self.nodes[0].output_link = -1

    def minimum_cost(self, target: str, parts: List[str], cost: List[int]) -> int:
        """
        Compute the minimum total latency needed to build `target` exactly.

        The algorithm combines:
        1. Aho-Corasick automaton to find all fragment matches ending at each position.
        2. Dynamic programming where:
           dp[i] = minimum cost to build target[:i]

        Transition:
            If a fragment of length L and cost C ends at position i - 1,
            then it can build the last L characters of target[:i], so:
                dp[i] = min(dp[i], dp[i - L] + C)

        Args:
            target: The final string we must assemble.
            parts: Available reusable fragments.
            cost: Cost of each fragment.

        Returns:
            Minimum total cost, or -1 if impossible.

        Time complexity:
            O(sum(len(parts)) + len(target) + total_number_of_matches)
            In the worst case, the number of matches can be large, but this is
            the standard efficient interview-grade approach for multi-pattern matching.

        Space complexity:
            O(sum(len(parts)) + len(target))
        """
        # Defensive check: if input lists are inconsistent, the problem statement
        # guarantees they are valid, but this keeps the method robust.
        if len(parts) != len(cost):
            return -1

        # Reset automaton in case the same Solution object is reused.
        self.nodes = [AhoCorasickNode()]

        # Insert every fragment into the trie.
        # Important optimization:
        # If the same fragment appears multiple times, we keep only the minimum cost.
        for fragment, fragment_cost in zip(parts, cost):
            self._add_word(fragment, fragment_cost)

        # Build failure and output links after all words are inserted.
        self._build_automaton()

        n: int = len(target)
        inf: int = 10**30

        # dp[i] = minimum cost to build the first i characters of target.
        # dp[0] = 0 because building an empty prefix costs nothing.
        dp: List[int] = [inf] * (n + 1)
        dp[0] = 0

        # Current automaton state while scanning target from left to right.
        state: int = 0

        # Process each character of target exactly once.
        for i, ch in enumerate(target):
            # Move through failure links until we can consume ch or reach root.
            while state != 0 and ch not in self.nodes[state].next:
                state = self.nodes[state].fail

            # If there is a valid transition, take it.
            # Otherwise remain at root.
            if ch in self.nodes[state].next:
                state = self.nodes[state].next[ch]
            else:
                state = 0

            # We are now at the automaton state representing the longest suffix
            # of target[:i+1] that is also a trie prefix.
            #
            # Any terminal node on this state's output chain corresponds to a
            # fragment that ends exactly at position i.
            #
            # We must consider:
            # 1. The current state itself if it is terminal.
            # 2. All terminal nodes reachable through output links.
            #
            # For each matching fragment of length L and cost C:
            #   start_index = (i + 1) - L
            #   dp[i + 1] = min(dp[i + 1], dp[start_index] + C)
            #
            # This is exactly the "append a matching fragment to the already-built
            # prefix" rule from the problem statement.
            check_state: int = state

            if self.nodes[check_state].word_cost is not None:
                length = self.nodes[check_state].depth
                previous_prefix_length = (i + 1) - length
                if dp[previous_prefix_length] != inf:
                    dp[i + 1] = min(
                        dp[i + 1],
                        dp[previous_prefix_length] + self.nodes[check_state].word_cost
                    )

            output_state: int = self.nodes[check_state].output_link
            while output_state != -1:
                length = self.nodes[output_state].depth
                previous_prefix_length = (i + 1) - length
                if dp[previous_prefix_length] != inf and self.nodes[output_state].word_cost is not None:
                    dp[i + 1] = min(
                        dp[i + 1],
                        dp[previous_prefix_length] + self.nodes[output_state].word_cost
                    )
                output_state = self.nodes[output_state].output_link

        return dp[n] if dp[n] != inf else -1


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt:
    # target = "ababa"
    # parts = ["ab", "aba", "ba", "a"]
    # cost = [4, 5, 2, 10]
    # Best: "aba" + "ba" = 5 + 2 = 7
    target1 = "ababa"
    parts1 = ["ab", "aba", "ba", "a"]
    cost1 = [4, 5, 2, 10]
    print(solution.minimum_cost(target1, parts1, cost1))  # Expected: 7

    # Example 2 as described in the explanation:
    # target = "codecode"
    # parts = ["co", "de", "code", "odec"]
    # cost = [3, 3, 10, 4]
    # Valid minimum is 16: "code" + "co" + "de" or "co" + "de" + "code"
    target2 = "codecode"
    parts2 = ["co", "de", "code", "odec"]
    cost2 = [3, 3, 10, 4]
    print(solution.minimum_cost(target2, parts2, cost2))  # Expected: 16

    # Variant mentioned in the prompt:
    # target = "codecode"
    # parts = ["co", "de", "code"]
    # cost = [3, 3, 7]
    # Best: "code" + "code" = 14, or "co" + "de" + "code" = 13
    target3 = "codecode"
    parts3 = ["co", "de", "code"]
    cost3 = [3, 3, 7]
    print(solution.minimum_cost(target3, parts3, cost3))  # Expected: 13

    # Impossible case
    target4 = "abc"
    parts4 = ["a", "bcx"]
    cost4 = [1, 2]
    print(solution.minimum_cost(target4, parts4, cost4))  # Expected: -1