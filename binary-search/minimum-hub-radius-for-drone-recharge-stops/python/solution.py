"""
Title: Minimum Hub Radius for Drone Recharge Stops

Problem Description:
A logistics company operates drones along a straight desert corridor. There are n delivery
checkpoints positioned on the x-axis, given in strictly increasing order by the array
checkpoints. The company may build at most k recharge hubs, and every hub can be placed
at any real-valued position on the same line. A drone checkpoint is considered covered if
its distance to at least one hub is at most R, where R is the hub service radius.

Your task is to compute the minimum possible value of R such that all checkpoints can be
covered using at most k hubs.

This is an optimization problem: you are not asked to output hub locations, only the
smallest feasible radius. The answer should be returned as an integer if all checkpoint
positions are integers and the optimal radius is an integer; otherwise, assume the judge
accepts a floating-point answer within 1e-6 absolute error.

A common approach is to binary search on the answer R and, for each candidate radius,
greedily determine how many hubs are required. If a hub is placed to cover the leftmost
uncovered checkpoint as far to the right as possible, it covers a continuous interval of
length 2 * R.

Constraints:
- 1 <= n <= 2 * 10^5
- 1 <= k <= n
- 0 <= checkpoints[i] <= 10^9
- checkpoints is strictly increasing
"""

from typing import List


class Solution:
    def _can_cover(self, checkpoints: List[int], k: int, radius: float) -> bool:
        """
        Determine whether all checkpoints can be covered using at most k hubs
        when each hub has service radius `radius`.

        The greedy strategy is:
        1. Start from the leftmost checkpoint that is not yet covered.
        2. Place a hub as far to the right as possible while still covering that checkpoint.
           If the checkpoint is at position x, the furthest such hub center is x + radius.
        3. That hub then covers every checkpoint up to x + 2 * radius.
        4. Repeat until all checkpoints are covered or we exceed k hubs.

        Args:
            checkpoints: Strictly increasing checkpoint positions on the x-axis.
            k: Maximum number of hubs allowed.
            radius: Candidate service radius to test.

        Returns:
            True if all checkpoints can be covered with at most k hubs, otherwise False.

        Time complexity:
            O(n), because each checkpoint is processed at most once.

        Space complexity:
            O(1), ignoring the input storage.
        """
        n: int = len(checkpoints)

        # `i` points to the first checkpoint that is not yet covered by previously placed hubs.
        i: int = 0

        # `used_hubs` counts how many hubs we have placed so far.
        used_hubs: int = 0

        # Small epsilon to protect against floating-point comparison edge cases.
        eps: float = 1e-12

        # Continue until every checkpoint is covered.
        while i < n:
            # We are about to place one more hub to cover checkpoint `checkpoints[i]`.
            used_hubs += 1

            # If we already need more than k hubs, this radius is not feasible.
            if used_hubs > k:
                return False

            # Let the leftmost uncovered checkpoint be at position `left`.
            left: float = checkpoints[i]

            # Best greedy placement:
            # Put the hub center at `left + radius`.
            # Why?
            # - It still covers `left` exactly.
            # - It pushes coverage as far right as possible.
            #
            # The resulting covered interval is:
            # [left, left + 2 * radius]
            #
            # We do not actually need to store the center itself; only the rightmost
            # covered position matters for skipping covered checkpoints.
            rightmost_covered: float = left + 2.0 * radius

            # Advance `i` while checkpoints are within this hub's coverage interval.
            #
            # Because checkpoints are sorted in strictly increasing order, once a checkpoint
            # is beyond `rightmost_covered`, no later checkpoint can be covered by this hub.
            while i < n and checkpoints[i] <= rightmost_covered + eps:
                i += 1

        # If we exit the loop, every checkpoint was covered using `used_hubs <= k`.
        return True

    def min_hub_radius(self, checkpoints: List[int], k: int) -> float:
        """
        Compute the minimum possible hub radius needed to cover all checkpoints
        using at most k hubs.

        We binary search on the answer:
        - If a radius R is feasible, then any larger radius is also feasible.
        - If a radius R is not feasible, then any smaller radius is also not feasible.
        This monotonic property makes binary search valid.

        Args:
            checkpoints: Strictly increasing checkpoint positions on the x-axis.
            k: Maximum number of hubs allowed.

        Returns:
            The minimum feasible radius as a float. If the result is effectively an
            integer, this method returns that integer value as a float-compatible result.

        Time complexity:
            O(n * log M), where:
            - n is the number of checkpoints
            - M is the search range of possible radius values
            In practice, we perform a fixed number of binary search iterations, so this
            is effectively O(n).

        Space complexity:
            O(1), ignoring the input storage.
        """
        n: int = len(checkpoints)

        # Trivial case:
        # If we can place at least one hub per checkpoint, radius 0 is enough because
        # each hub can be placed exactly on a checkpoint.
        if k >= n:
            return 0.0

        # Binary search boundaries:
        #
        # Lower bound:
        # - Radius cannot be negative, so start at 0.
        #
        # Upper bound:
        # - A single hub centered midway between the first and last checkpoint can cover
        #   all checkpoints with radius (last - first) / 2.
        # - Since we are allowed up to k hubs, this is certainly a valid upper bound.
        low: float = 0.0
        high: float = (checkpoints[-1] - checkpoints[0]) / 2.0

        # Perform enough iterations to guarantee precision well below 1e-6.
        #
        # 60 iterations is more than enough for double-precision floating-point values
        # over the given coordinate range.
        for _ in range(60):
            mid: float = (low + high) / 2.0

            # If `mid` works, try to find an even smaller feasible radius.
            if self._can_cover(checkpoints, k, mid):
                high = mid
            else:
                # Otherwise, we need a larger radius.
                low = mid

        # `high` is our best approximation of the minimum feasible radius.
        answer: float = high

        # If the answer is extremely close to an integer, return that integer value.
        # This makes outputs cleaner for examples like 4 or 2.
        nearest_int: int = round(answer)
        if abs(answer - nearest_int) <= 1e-7:
            return float(nearest_int)

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    checkpoints_1: List[int] = [1, 2, 8, 12, 17]
    k_1: int = 2
    result_1: float = solution.min_hub_radius(checkpoints_1, k_1)
    print(result_1)

    # Example 2
    checkpoints_2: List[int] = [0, 4, 7, 11, 20]
    k_2: int = 3
    result_2: float = solution.min_hub_radius(checkpoints_2, k_2)
    print(result_2)