"""
Title: Maximum Stable Shelf Span After One Reorder

Problem Description:
A warehouse stores products on a long shelf, where each position contains one product
category represented by an integer. A shelf segment is called stable if all products
in that contiguous segment belong to the same category.

You are allowed to perform at most one reorder operation:
- choose a single product from any index
- move it to any other position in the array
- all elements between those positions shift by one to make room

After this optional operation, return the maximum possible length of a stable shelf
segment.

The goal is to create the longest contiguous block of equal values after at most one
such move.

Constraints:
- 1 <= nums.length <= 200000
- 1 <= nums[i] <= 1000000000
- The answer must be computed in O(n) or O(n log n) time
- Extra space should be reasonable for interview settings

Examples:
1) nums = [2, 2, 3, 2, 2]
   Output: 4

2) nums = [1, 4, 1, 1, 4, 1]
   Output: 3
"""

from typing import Dict, List, Tuple
from collections import defaultdict


class Solution:
    def max_stable_shelf_span(self, nums: List[int]) -> int:
        """
        Compute the maximum possible length of a contiguous block of equal values
        after performing at most one move operation.

        The key idea:
        - Compress the array into runs of equal values.
        - For each value, analyze how one move can help:
          1) Extend a single run by importing one more same-valued element from elsewhere.
          2) Merge two runs of the same value separated by exactly one element,
             by moving that separating element away.

        Args:
            nums: List of product categories.

        Returns:
            The maximum achievable stable segment length.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        # ------------------------------------------------------------
        # Step 1: Count how many times each value appears in the array.
        #
        # Why do we need total counts?
        # Because even if we have a run of length L, we can only extend it by
        # one moved element if there exists at least one more occurrence of the
        # same value somewhere else outside that run.
        #
        # Example:
        # nums = [5, 5, 5]
        # The run length is 3, but total count is also 3, so we cannot make it 4.
        #
        # Example:
        # nums = [5, 5, 3, 5]
        # A run [5, 5] can be extended to length 3 by moving the last 5 next to it.
        # ------------------------------------------------------------
        total_count: Dict[int, int] = defaultdict(int)
        for value in nums:
            total_count[value] += 1

        # ------------------------------------------------------------
        # Step 2: Run-length encode the array.
        #
        # We convert the array into a list of runs:
        # each run is (value, length)
        #
        # Example:
        # [2, 2, 3, 2, 2] -> [(2, 2), (3, 1), (2, 2)]
        #
        # This is extremely helpful because the move operation only matters
        # relative to contiguous equal blocks and the small gaps between them.
        # ------------------------------------------------------------
        runs: List[Tuple[int, int]] = []
        n: int = len(nums)

        i: int = 0
        while i < n:
            j: int = i
            while j < n and nums[j] == nums[i]:
                j += 1
            runs.append((nums[i], j - i))
            i = j

        # ------------------------------------------------------------
        # Step 3: Initialize the answer.
        #
        # At minimum, without any move, the answer is the maximum run length
        # already present in the array.
        # ------------------------------------------------------------
        best: int = 0
        for value, length in runs:
            if length > best:
                best = length

        # ------------------------------------------------------------
        # Step 4: Consider extending any single run by one.
        #
        # If a value appears more times in the array than the size of this run,
        # then there exists at least one extra copy elsewhere.
        #
        # With one move, we can place that extra copy adjacent to this run,
        # increasing the run length by exactly 1.
        #
        # Why only +1?
        # Because we are allowed to move only one element.
        #
        # Candidate:
        # min(total_count[value], run_length + 1)
        #
        # The min is important because we cannot exceed the total number of
        # occurrences of that value in the entire array.
        # ------------------------------------------------------------
        for value, length in runs:
            candidate: int = min(total_count[value], length + 1)
            if candidate > best:
                best = candidate

        # ------------------------------------------------------------
        # Step 5: Consider merging two runs of the same value separated by
        # exactly one element.
        #
        # Pattern:
        #   [value x a times], [different value x 1 time], [value x b times]
        #
        # Example:
        #   [2, 2], [3], [2, 2]
        #
        # By moving the middle single different element somewhere else, the two
        # runs of 'value' become adjacent and merge into a + b.
        #
        # Additionally, if there is yet another occurrence of 'value' elsewhere
        # outside these two runs, we may use the one move in a way that still
        # results in a merged block of size a + b (because the move is used to
        # remove the blocker). We cannot also add another extra same-valued
        # element because only one move is allowed.
        #
        # Therefore the merged size is:
        #   a + b
        #
        # But we must also respect the total count of that value:
        #   min(total_count[value], a + b)
        #
        # Actually, since a + b is already using only existing visible runs,
        # it will never exceed total_count[value]. So min is not strictly needed
        # here, but keeping it makes the logic explicit and safe.
        #
        # Important correctness note:
        # We do NOT allow merging across a gap larger than 1 element with one move.
        # If the gap has length 2 or more, moving one element cannot eliminate the
        # entire separation.
        #
        # This is exactly why Example 2 returns 3, not 4:
        # nums = [1, 4, 1, 1, 4, 1]
        # Runs: [(1,1), (4,1), (1,2), (4,1), (1,1)]
        #
        # The two largest useful 1-runs are separated by a single 4 only in the
        # pattern (1,1), (4,1), (1,2), which can merge to 3.
        # The total four 1s cannot all be made contiguous with one move because
        # that would require eliminating more than one separating obstacle.
        # ------------------------------------------------------------
        for idx in range(1, len(runs) - 1):
            middle_value, middle_length = runs[idx]
            left_value, left_length = runs[idx - 1]
            right_value, right_length = runs[idx + 1]

            # We only care about a single-element gap.
            if middle_length == 1 and left_value == right_value:
                merged_value: int = left_value
                candidate = min(total_count[merged_value], left_length + right_length)
                if candidate > best:
                    best = candidate

        return best

    def maxStableShelfSpan(self, nums: List[int]) -> int:
        """
        CamelCase wrapper for compatibility with common interview platform naming.

        Args:
            nums: List of product categories.

        Returns:
            The maximum achievable stable segment length.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        return self.max_stable_shelf_span(nums)


if __name__ == "__main__":
    solution = Solution()

    sample_inputs: List[List[int]] = [
        [2, 2, 3, 2, 2],      # Expected: 4
        [1, 4, 1, 1, 4, 1],   # Expected: 3
        [5],                  # Expected: 1
        [7, 7, 7],            # Expected: 3
        [1, 2, 1],            # Expected: 2
        [1, 2, 2, 1],         # Expected: 2
        [3, 3, 1, 3],         # Expected: 3
    ]

    for nums in sample_inputs:
        result = solution.maxStableShelfSpan(nums)
        print(f"nums = {nums} -> {result}")