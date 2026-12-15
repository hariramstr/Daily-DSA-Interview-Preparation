"""
Title: Maximum Profit From One Forward Inventory Transfer

Problem Description:
A retailer tracks the projected profit contribution of each warehouse for the next n days
in an integer array profits, where profits[i] may be positive, zero, or negative.

The company is allowed to perform at most one forward inventory transfer:
choose a single day i and move its value to a later position j (where i < j).
All elements between i+1 and j shift one position to the left.

If no transfer is helpful, the company may leave the array unchanged.

After this optional transfer, the company evaluates the best contiguous operating window
and records the maximum possible subarray sum of the resulting array.

Your task is to compute that maximum achievable value.

In other words, you may take one element and reinsert it somewhere strictly to its right
at most once, then choose any non-empty contiguous subarray in the modified array.
Return the largest possible sum.

Constraints:
- 1 <= profits.length <= 200000
- -10^9 <= profits[i] <= 10^9
- The answer fits in a signed 64-bit integer.
"""

from typing import List


class SegmentTreeMax:
    """Segment tree supporting point update and range maximum query."""

    def __init__(self, values: List[int]) -> None:
        """
        Build a max segment tree.

        Args:
            values: Initial array of values.

        Returns:
            None

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        self.n: int = len(values)
        size: int = 1
        while size < self.n:
            size <<= 1
        self.size: int = size
        self.data: List[int] = [-(10 ** 30)] * (2 * size)
        for i, value in enumerate(values):
            self.data[size + i] = value
        for i in range(size - 1, 0, -1):
            self.data[i] = max(self.data[i << 1], self.data[i << 1 | 1])

    def update(self, index: int, value: int) -> None:
        """
        Set one position to a new value.

        Args:
            index: Position to update.
            value: New value.

        Returns:
            None

        Time complexity:
            O(log n)

        Space complexity:
            O(1) extra
        """
        pos: int = self.size + index
        self.data[pos] = value
        pos >>= 1
        while pos:
            self.data[pos] = max(self.data[pos << 1], self.data[pos << 1 | 1])
            pos >>= 1

    def query(self, left: int, right: int) -> int:
        """
        Query maximum on inclusive range [left, right].

        Args:
            left: Left boundary.
            right: Right boundary.

        Returns:
            Maximum value in the range.

        Time complexity:
            O(log n)

        Space complexity:
            O(1) extra
        """
        if left > right:
            return -(10 ** 30)

        left += self.size
        right += self.size
        result: int = -(10 ** 30)

        while left <= right:
            if left & 1:
                result = max(result, self.data[left])
                left += 1
            if not (right & 1):
                result = max(result, self.data[right])
                right -= 1
            left >>= 1
            right >>= 1

        return result


class Solution:
    def max_profit_after_one_forward_transfer(self, profits: List[int]) -> int:
        """
        Compute the maximum possible subarray sum after at most one forward move.

        Args:
            profits: Integer array representing daily profit contributions.

        Returns:
            The largest achievable non-empty contiguous subarray sum after performing
            at most one operation that moves one element to a later position.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        n: int = len(profits)

        # ------------------------------------------------------------
        # Step 1: Prefix sums.
        #
        # prefix[k] = sum of profits[0:k]
        # This lets us compute any subarray sum quickly:
        # sum(l..r) = prefix[r + 1] - prefix[l]
        #
        # We will use prefix sums repeatedly when reasoning about
        # "take a block, remove one element from inside it, maybe add
        # something from the left or right".
        # ------------------------------------------------------------
        prefix: List[int] = [0] * (n + 1)
        for i in range(n):
            prefix[i + 1] = prefix[i] + profits[i]

        # ------------------------------------------------------------
        # Step 2: Standard Kadane-style helper arrays.
        #
        # left_best_end[i]:
        #   maximum sum of a non-empty subarray that ends exactly at i.
        #
        # right_best_start[i]:
        #   maximum sum of a non-empty subarray that starts exactly at i.
        #
        # These are classic DP arrays:
        #   left_best_end[i] = max(profits[i], left_best_end[i-1] + profits[i])
        #   right_best_start[i] = max(profits[i], profits[i] + right_best_start[i+1])
        #
        # Why do we need them?
        # Because after moving one element away, the best final subarray can look like:
        #   [best suffix ending before removed element]
        #   + [best prefix starting after removed element]
        #
        # This captures the idea of "bridging across" a bad element.
        # ------------------------------------------------------------
        left_best_end: List[int] = [0] * n
        left_best_end[0] = profits[0]
        for i in range(1, n):
            left_best_end[i] = max(profits[i], left_best_end[i - 1] + profits[i])

        right_best_start: List[int] = [0] * n
        right_best_start[n - 1] = profits[n - 1]
        for i in range(n - 2, -1, -1):
            right_best_start[i] = max(profits[i], profits[i] + right_best_start[i + 1])

        # ------------------------------------------------------------
        # Step 3: Baseline answer without any move.
        #
        # If moving is not helpful, we are allowed to do nothing.
        # The normal maximum subarray sum is simply max(left_best_end).
        # ------------------------------------------------------------
        answer: int = max(left_best_end)

        # ------------------------------------------------------------
        # Step 4: Case A - the moved element is INSIDE the chosen final window.
        #
        # Suppose we choose an original index i and move profits[i] to some later
        # position j, but the moved element still remains inside the final chosen
        # subarray after the move.
        #
        # Important observation:
        # If the moved element stays inside the chosen final subarray, then the final
        # chosen subarray corresponds in the original array to:
        #   a contiguous block [L..R], with one cut at i
        # and after the move, the order becomes:
        #   [L..i-1] + [i+1..R] + [i]
        #
        # The sum is still exactly sum(L..R).
        #
        # So the only thing that changes is the order, not which elements are included.
        # This can help because removing profits[i] from the middle may allow the final
        # subarray to be contiguous after rearrangement.
        #
        # For a fixed i, the best such value is:
        #   best suffix ending at i-1
        #   + best prefix starting at i+1
        #   + profits[i]
        #
        # Why?
        # - We want the best left part that ends immediately before i.
        # - We want the best right part that starts immediately after i.
        # - Then we append the moved element at the end.
        #
        # Any of these parts may be absent, except the final subarray must be non-empty.
        # Since profits[i] itself is included in this case, the result is always non-empty.
        # ------------------------------------------------------------
        for i in range(n):
            current: int = profits[i]
            if i > 0:
                current += max(0, left_best_end[i - 1])
            if i + 1 < n:
                current += max(0, right_best_start[i + 1])
            answer = max(answer, current)

        # ------------------------------------------------------------
        # Step 5: Case B - the moved element is NOT inside the chosen final window.
        #
        # This is the more subtle case and the one that creates the big improvement
        # in examples like [5, -100, 6, 7].
        #
        # If we move profits[i] to the right, and the final chosen subarray does NOT
        # include that moved element, then effectively we have "deleted" profits[i]
        # from some original contiguous block.
        #
        # More precisely, the final chosen subarray corresponds to:
        #   [L..i-1] + [i+1..R]
        # for some L <= i <= R, where the removed element i is inside the original block.
        #
        # Its sum is:
        #   sum(L..R) - profits[i]
        #
        # For fixed i, we need the maximum subarray sum over all original blocks [L..R]
        # that contain i, then subtract profits[i].
        #
        # Let:
        #   best_containing_i = best suffix ending at i + best prefix starting at i+1
        # but that double-counts profits[i] if using the standard "through i" formula.
        #
        # A cleaner formula for the best block containing i is:
        #   (best suffix ending at i) + (best prefix starting at i) - profits[i]
        #
        # Then removing profits[i] gives:
        #   best suffix ending at i + best prefix starting at i - 2 * profits[i]
        #
        # However, that formula forces both sides to include i and is less intuitive
        # for implementation with optional empty left/right parts around the removed
        # element.
        #
        # The equivalent and simpler expression is:
        #   max(0, best suffix ending at i-1) + max(0, best prefix starting at i+1)
        #
        # This means:
        # - take the best left piece ending just before i, if it helps
        # - take the best right piece starting just after i, if it helps
        # - remove i entirely from the chosen window
        #
        # This exactly models deleting one element from the middle of a chosen block.
        #
        # But there is one crucial validity condition:
        # Since the move is only allowed FORWARD, after removing index i from the chosen
        # window, we must be able to reinsert it somewhere later OUTSIDE that window.
        #
        # That means the chosen final window cannot end at the very last position of the
        # modified array while i was before it in a way that leaves no room to place i
        # after the window.
        #
        # In original-array terms, if the chosen block after deletion uses elements up to
        # original index R, then we need some insertion position strictly after that final
        # window. This is possible exactly when R < n - 1.
        #
        # Therefore, when we delete i and keep a right piece starting at i+1, that right
        # piece cannot be forced to extend all the way to the last element if we want the
        # moved element outside the final window.
        #
        # To handle this correctly, we compute:
        #   best non-empty prefix starting at k but ending at some position <= n-2
        # and similarly allow empty right part.
        #
        # We will build a helper array:
        #   right_best_start_not_last[i]
        # = maximum sum of a non-empty subarray starting at i and ending at some index <= n-2
        #
        # Then for deleting i and excluding moved element from final window:
        #   max(0, left_best_end[i-1]) + max(0, right_best_start_not_last[i+1])
        #
        # This guarantees there is still at least one position after the chosen final
        # window where the moved element can be inserted.
        #
        # Also, if we use only the left part, that is always valid as long as i < n-1,
        # because we can insert the moved element somewhere after that left-only window.
        # ------------------------------------------------------------
        neg_inf: int = -(10 ** 30)
        right_best_start_not_last: List[int] = [neg_inf] * n

        # For index n-1, there is no non-empty subarray starting there and ending <= n-2.
        right_best_start_not_last[n - 1] = neg_inf

        # For index n-2, the only allowed subarray is [n-2..n-2].
        if n >= 2:
            right_best_start_not_last[n - 2] = profits[n - 2]

        # For earlier positions:
        # We can either stop immediately at i, or extend to i+1 using another allowed
        # subarray that still ends by n-2.
        for i in range(n - 3, -1, -1):
            right_best_start_not_last[i] = max(
                profits[i],
                profits[i] + right_best_start_not_last[i + 1],
            )

        for i in range(n - 1):
            left_part: int = 0
            if i > 0:
                left_part = max(0, left_best_end[i - 1])

            right_part: int = 0
            if i + 1 < n:
                right_part = max(0, right_best_start_not_last[i + 1])

            # At least one side must be non-empty, otherwise the final chosen subarray
            # would be empty, which is not allowed.
            if left_part > 0 or right_part > 0:
                answer = max(answer, left_part + right_part)
            else:
                # If both are zero, it may still be valid to take a negative single-side
                # subarray, but only if all candidates are negative. However the baseline
                # "no move" answer already covers the all-negative situation correctly.
                # So no update is needed here.
                pass

        return answer


if __name__ == "__main__":
    solution = Solution()

    sample_1: List[int] = [5, -100, 6, 7]
    sample_2: List[int] = [8, -3, 4, -2, 5]

    result_1: int = solution.max_profit_after_one_forward_transfer(sample_1)
    result_2: int = solution.max_profit_after_one_forward_transfer(sample_2)

    print(result_1)  # Expected: 18
    print(result_2)  # Expected: 15