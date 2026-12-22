"""
Title: Minimum Cost to Encode a Headline Banner with Reusable Phrases

Problem Description:
A news platform needs to generate a long banner text `target` for a live homepage.
To reduce transmission cost, the banner is assembled from a library of reusable phrases.
Each phrase can be used any number of times, and using phrase `phrases[i]` adds
`costs[i]` to the total cost. You may place a phrase only if it exactly matches the
next characters of `target` at the current position. Your task is to compute the
minimum total cost required to form the entire `target`, or return `-1` if it is
impossible.

Unlike a simple word break problem, the phrase library may contain overlapping phrases,
duplicate strings with different costs, and very large total input size. A correct
solution must efficiently handle many phrase matches against the target and choose the
globally optimal combination.

Return the minimum cost to build the full banner.

Constraints:
- 1 <= target.length <= 10^5
- 1 <= phrases.length <= 10^5
- 1 <= sum(phrases[i].length) <= 2 * 10^5
- target and all `phrases[i]` consist of lowercase English letters
- 1 <= costs[i] <= 10^9
- Each phrase may be reused unlimited times
"""

from collections import deque
from typing import Deque, Dict, List, Optional


class AhoNode:
    """
    Node used in the Aho-Corasick automaton.

    Each node represents one prefix of some phrase(s).
    """

    def __init__(self) -> None:
        """
        Initialize an empty trie node.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.next: Dict[str, int] = {}
        self.fail: int = 0
        self.outputs: List[int] = []


class Solution:
    def _build_automaton(self, phrase_cost: Dict[str, int]) -> tuple[List[AhoNode], List[int], List[int]]:
        """
        Build an Aho-Corasick automaton from unique phrases with minimum cost.

        We first compress duplicate phrases by keeping only the cheapest cost for each
        exact phrase. Then we insert those phrases into a trie and compute failure links.
        Each terminal node stores the index of the phrase that ends there.

        Args:
            phrase_cost: Mapping from phrase string to its minimum cost.

        Returns:
            A tuple containing:
            - nodes: List of automaton nodes
            - lengths: lengths[i] is the length of phrase i
            - costs: costs[i] is the minimum cost of phrase i

        Time complexity:
            O(total_phrase_length * alphabet_factor) in practice O(total_phrase_length)
            because each trie edge and failure transition is processed a constant number
            of times.

        Space complexity:
            O(total_phrase_length)
        """
        nodes: List[AhoNode] = [AhoNode()]
        lengths: List[int] = []
        costs: List[int] = []

        # Insert each unique phrase into the trie.
        # We assign each phrase an integer id so that terminal nodes can store compact
        # references to phrase metadata (length and cost).
        for phrase, cost in phrase_cost.items():
            current: int = 0
            for ch in phrase:
                if ch not in nodes[current].next:
                    nodes[current].next[ch] = len(nodes)
                    nodes.append(AhoNode())
                current = nodes[current].next[ch]

            phrase_id: int = len(lengths)
            lengths.append(len(phrase))
            costs.append(cost)
            nodes[current].outputs.append(phrase_id)

        # Build failure links using BFS.
        # The failure link of a node points to the longest proper suffix of the current
        # trie path that is also a trie prefix.
        queue: Deque[int] = deque()

        # Root's direct children fail back to root.
        for child in nodes[0].next.values():
            nodes[child].fail = 0
            queue.append(child)

        while queue:
            current = queue.popleft()

            for ch, nxt in nodes[current].next.items():
                # Follow failure links from current.fail until we find a node that has
                # the same outgoing character, or we fall back to root.
                fail_state: int = nodes[current].fail
                while fail_state != 0 and ch not in nodes[fail_state].next:
                    fail_state = nodes[fail_state].fail

                if ch in nodes[fail_state].next:
                    nodes[nxt].fail = nodes[fail_state].next[ch]
                else:
                    nodes[nxt].fail = 0

                # Important Aho-Corasick detail:
                # If the failure state is terminal for some phrases, then those phrases
                # also end at this node. We merge outputs so that while scanning target,
                # every match ending at a position is available immediately.
                nodes[nxt].outputs.extend(nodes[nodes[nxt].fail].outputs)
                queue.append(nxt)

        return nodes, lengths, costs

    def minimum_cost(self, target: str, phrases: List[str], costs: List[int]) -> int:
        """
        Compute the minimum total cost to build the target string exactly.

        The algorithm combines:
        1. Duplicate phrase compression: keep only the cheapest cost per exact phrase.
        2. Aho-Corasick automaton: efficiently find every phrase occurrence in target.
        3. Dynamic programming:
           - dp[i] = minimum cost to build target[:i]
           - If a phrase of length L and cost C ends at position i, then:
             dp[i] = min(dp[i], dp[i - L] + C)

        This is correct because every valid construction of target can be viewed as a
        sequence of phrase placements that partition the string into exact matching
        segments. The DP checks all such segment endings, and Aho-Corasick provides all
        matching phrases ending at each position efficiently.

        Args:
            target: The banner text to build.
            phrases: Available reusable phrases.
            costs: Cost of using each phrase once.

        Returns:
            The minimum total cost to build the full target, or -1 if impossible.

        Time complexity:
            O(sum(len(phrases)) + len(target) + total_number_of_matches)

        Space complexity:
            O(sum(len(phrases)) + len(target))
        """
        # Step 1: Compress duplicates.
        # If the same phrase appears multiple times with different costs, only the
        # smallest cost matters because phrases can be reused unlimited times.
        phrase_cost: Dict[str, int] = {}
        for phrase, cost in zip(phrases, costs):
            if phrase not in phrase_cost or cost < phrase_cost[phrase]:
                phrase_cost[phrase] = cost

        # Step 2: Build the Aho-Corasick automaton from the unique phrases.
        nodes, lengths, phrase_costs = self._build_automaton(phrase_cost)

        n: int = len(target)
        inf: int = 10**30

        # Step 3: Dynamic programming array.
        # dp[i] means:
        #   minimum cost to build the prefix target[0:i]
        # So:
        #   dp[0] = 0  (empty string costs nothing)
        #   dp[n] is the final answer if reachable
        dp: List[int] = [inf] * (n + 1)
        dp[0] = 0

        # Step 4: Scan the target from left to right through the automaton.
        # The automaton state represents all suffixes of the processed prefix that are
        # also prefixes of phrases.
        state: int = 0

        for i, ch in enumerate(target, start=1):
            # Follow failure links until we can transition using ch, or return to root.
            while state != 0 and ch not in nodes[state].next:
                state = nodes[state].fail

            # If a transition exists, take it; otherwise stay at root.
            if ch in nodes[state].next:
                state = nodes[state].next[ch]
            else:
                state = 0

            # Every phrase id in nodes[state].outputs ends exactly at position i.
            # For each such phrase:
            #   start = i - phrase_length
            # If target[start:i] is that phrase, and dp[start] is reachable, then we can
            # extend the optimal construction of target[:start] by paying phrase_cost.
            for phrase_id in nodes[state].outputs:
                length: int = lengths[phrase_id]
                cost: int = phrase_costs[phrase_id]
                start_index: int = i - length

                if dp[start_index] != inf:
                    candidate: int = dp[start_index] + cost
                    if candidate < dp[i]:
                        dp[i] = candidate

        return dp[n] if dp[n] != inf else -1


if __name__ == "__main__":
    solution = Solution()

    target1 = "dailyupdate"
    phrases1 = ["day", "daily", "up", "update", "lyup"]
    costs1 = [4, 5, 2, 6, 3]
    result1 = solution.minimum_cost(target1, phrases1, costs1)
    print(result1)  # Expected: 11

    target2 = "marketflash"
    phrases2 = ["mark", "market", "flash", "ketf", "lash"]
    costs2 = [3, 8, 4, 10, 2]
    result2 = solution.minimum_cost(target2, phrases2, costs2)
    print(result2)  # Expected: 12