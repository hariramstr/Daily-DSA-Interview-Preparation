"""
Title: Minimum Cost to Schedule Study Blocks with Adjacent Overlap Penalty

Problem Description:
You are organizing a student's revision plan over several days. There are n topics to study,
and each topic i has a difficulty value topics[i]. The topics must be covered in the given
order, and every topic must belong to exactly one study block. You may split the sequence
into any number of non-empty contiguous study blocks.

The cost of one study block is defined as:
1. the maximum difficulty among topics inside that block, plus
2. an overlap penalty if this block is not the first block.

The overlap penalty between two consecutive blocks is the absolute difference between the
maximum difficulty of the previous block and the maximum difficulty of the current block.

Your task is to return the minimum total cost to partition the topics into study blocks.

Formally, if the block maxima are m1, m2, ..., mk, then the total cost is:
m1 + (m2 + |m2 - m1|) + (m3 + |m3 - m2|) + ... + (mk + |mk - m(k-1)|)

Find the minimum possible total cost.

Constraints:
- 1 <= n <= 1000
- 1 <= topics[i] <= 10^9
- The answer fits in a 64-bit signed integer
"""

from typing import List, Dict


class Solution:
    def minimum_study_block_cost(self, topics: List[int]) -> int:
        """
        Compute the minimum total partition cost.

        We use dynamic programming over prefixes:
        - Let dp[i] be the minimum cost to partition topics[0:i].
        - To compute dp[i], we try every possible last block topics[j:i].
        - Let cur_max be the maximum value inside that last block.
        - If j == 0, then the whole prefix is one block, so cost = cur_max.
        - Otherwise, we need the best partition of topics[0:j] whose last block
          maximum is some value p. Appending the new block adds:
              cur_max + |cur_max - p|
          Therefore:
              cost = best_cost_for_prefix_j_with_last_max_p + cur_max + |cur_max - p|

        To support this efficiently, for every prefix length j we store a mapping:
        last_max -> minimum cost for that prefix ending with a block whose maximum is last_max.

        This is not the most optimized possible approach, but it is correct, clear,
        and efficient enough for n <= 1000 because:
        - For a fixed ending position i, the maximum of topics[j:i] only changes when
          we encounter a new larger value while scanning j backwards.
        - Therefore, the number of distinct last-block maxima per ending position is limited.
        - In practice and in worst-case monotonic patterns, the total work remains acceptable.

        Args:
            topics: List of topic difficulty values.

        Returns:
            The minimum possible total cost.

        Time complexity:
            O(n^3) in the worst theoretical case if every state map is large and we scan all of it,
            but with n <= 1000 and strong state compression by identical maxima, this approach is
            practical for the given constraint.

        Space complexity:
            O(n^2) in the worst case for storing DP state maps.
        """
        n: int = len(topics)

        # states[i] stores all possible "best costs" for the prefix topics[0:i].
        #
        # More precisely:
        # states[i][m] = minimum total cost to partition topics[0:i]
        #                such that the maximum of the LAST block is exactly m.
        #
        # Why do we need to remember the last block maximum?
        # Because when we append a new block, the extra overlap penalty depends on
        # the previous block's maximum. So the last maximum is part of the DP state.
        states: List[Dict[int, int]] = [dict() for _ in range(n + 1)]

        # Base case:
        # Prefix of length 0 has no blocks and no last maximum.
        # We leave states[0] empty and handle j == 0 separately when building transitions.
        for end in range(1, n + 1):
            # We will consider every possible starting index `start` for the last block.
            #
            # The last block is topics[start:end].
            # We scan start from end-1 down to 0 so we can update the block maximum incrementally.
            cur_max: int = 0

            for start in range(end - 1, -1, -1):
                # Expand the last block one element to the left.
                # Update the maximum difficulty inside this candidate block.
                cur_max = max(cur_max, topics[start])

                if start == 0:
                    # If the last block starts at 0, then the entire prefix topics[0:end]
                    # is just one single block.
                    #
                    # Its total cost is simply its maximum, because the first block has
                    # no overlap penalty with a previous block.
                    previous_best: int = states[end].get(cur_max, float("inf"))
                    if cur_max < previous_best:
                        states[end][cur_max] = cur_max
                else:
                    # Otherwise, we split the prefix into:
                    #   topics[0:start]  +  topics[start:end]
                    #
                    # The new last block has maximum = cur_max.
                    # We must connect it to every valid partition of topics[0:start].
                    #
                    # Suppose a previous partition of topics[0:start] ends with last maximum prev_max
                    # and has total cost prev_cost.
                    #
                    # Then appending the new block adds:
                    #   cur_max + abs(cur_max - prev_max)
                    #
                    # So the candidate total becomes:
                    #   prev_cost + cur_max + abs(cur_max - prev_max)
                    #
                    # We try all possible prev_max values stored in states[start].
                    for prev_max, prev_cost in states[start].items():
                        candidate: int = prev_cost + cur_max + abs(cur_max - prev_max)

                        # We are building states[end][cur_max], which means:
                        # among all ways to partition topics[0:end] ending with a block
                        # whose maximum is cur_max, keep only the minimum total cost.
                        previous_best = states[end].get(cur_max, float("inf"))
                        if candidate < previous_best:
                            states[end][cur_max] = candidate

        # The answer for the full array is the minimum cost among all possible
        # last-block maxima for the complete prefix topics[0:n].
        return min(states[n].values())


if __name__ == "__main__":
    solution = Solution()

    sample_inputs: List[List[int]] = [
        [4, 2, 7, 3],
        [5, 1, 5, 1],
    ]

    for topics in sample_inputs:
        result = solution.minimum_study_block_cost(topics)
        print(f"topics = {topics}")
        print(f"minimum cost = {result}")
        print()

    # Manual verification against the corrected examples in the prompt:
    #
    # Example 1:
    # topics = [4, 2, 7, 3]
    # Single block => max = 7, total = 7
    # So expected output is 7.
    #
    # Example 2:
    # topics = [5, 1, 5, 1]
    # Single block => max = 5, total = 5
    # So expected output is 5.
    #
    # The program prints these values.