"""
Title: Minimum Cost to Schedule App Features with Dependency Delays

Problem Description:
A mobile team wants to release exactly one feature per week over the next n weeks.
There are n candidate features, and feature i must be released in week i or later
if selected at that position in the final order. Releasing feature i in week w incurs
a base implementation cost cost[i][w], where 1 <= i, w <= n.

In addition, some features depend on others being released earlier, and delaying a
feature too far after its prerequisite creates a user-experience penalty.

You are given an array delayPenalty where delayPenalty[d] is the penalty added whenever
a feature is released d weeks after the most recently released dependent feature in the
chosen schedule. More precisely, if feature A must appear before feature B and B is
released d weeks after A, then delayPenalty[d] is added once for that dependency.
All dependencies form a chain in the product roadmap: feature 1 must be before feature 2,
feature 2 before feature 3, and so on up to feature n.

You may still choose the exact release week of each feature as long as the weeks are
strictly increasing and each week contains exactly one released feature.

Formally, choose weeks w1 < w2 < ... < wn from the set {1, 2, ..., n} such that
feature i is assigned to week wi. The total cost is:
1. sum of cost[i][wi] for all features i
2. plus sum of delayPenalty[wi - w(i-1)] for all i from 2 to n

Return the minimum possible total cost.

Important observation:
Because there are exactly n features, exactly n weeks available, the weeks must be
strictly increasing, and each week contains exactly one released feature, the only
possible assignment is:
w1 = 1, w2 = 2, ..., wn = n

So the schedule is fixed. That means:
- Base cost contribution is simply sum(cost[i][i])
- Every consecutive gap is exactly 1, so the penalty contribution is
  (n - 1) * delayPenalty[1]

The problem statement mentions dynamic programming, but under the exact formal
constraints given, no optimization over multiple schedules is actually needed.
The correct solution is therefore a direct computation.
"""

from typing import List


class Solution:
    def minimum_total_cost(self, n: int, cost: List[List[int]], delay_penalty: List[int]) -> int:
        """
        Compute the minimum total scheduling cost.

        Under the exact constraints in the statement, the schedule is forced:
        feature 1 must be in week 1, feature 2 in week 2, ..., feature n in week n.

        Args:
            n: Number of features and number of weeks.
            cost: A 0-indexed Python representation of the conceptual 1-indexed n x n
                cost matrix, where cost[i - 1][w - 1] is the cost of releasing
                feature i in week w.
            delay_penalty: A 0-indexed Python representation where delay_penalty[d - 1]
                stores the penalty for a gap of d weeks.

        Returns:
            The minimum possible total cost as an integer.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        # We will compute the answer in two clearly separated parts:
        #
        # Part 1: Base implementation costs
        # ---------------------------------
        # Since the schedule is forced to be:
        #   feature 1 -> week 1
        #   feature 2 -> week 2
        #   ...
        #   feature n -> week n
        #
        # the base cost is simply the sum of the main diagonal of the matrix:
        #   cost[0][0] + cost[1][1] + ... + cost[n-1][n-1]
        #
        # We store it in a 64-bit-safe Python integer (Python ints are arbitrary precision).
        total_cost: int = 0

        # Loop through each feature index i in 0-based indexing.
        for i in range(n):
            # Add the cost of assigning feature (i + 1) to week (i + 1).
            total_cost += cost[i][i]

        # Part 2: Dependency delay penalties
        # ----------------------------------
        # The dependency chain is:
        #   1 before 2 before 3 before ... before n
        #
        # Since the weeks are forced to be consecutive:
        #   w1 = 1, w2 = 2, ..., wn = n
        #
        # every gap is:
        #   wi - w(i-1) = 1
        #
        # There are exactly (n - 1) such adjacent dependencies:
        #   (1 -> 2), (2 -> 3), ..., (n-1 -> n)
        #
        # So the total penalty is:
        #   (n - 1) * delayPenalty[1]
        #
        # In Python 0-based indexing, delayPenalty[1] from the statement becomes
        # delay_penalty[0].
        if n >= 2:
            total_cost += (n - 1) * delay_penalty[0]

        return total_cost

    def minCost(self, n: int, cost: List[List[int]], delayPenalty: List[int]) -> int:
        """
        Compatibility wrapper using the exact parameter name from the statement.

        Args:
            n: Number of features and weeks.
            cost: Cost matrix.
            delayPenalty: Penalty array.

        Returns:
            Minimum total cost.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        return self.minimum_total_cost(n, cost, delayPenalty)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # Forced schedule: weeks are (1, 2, 3)
    # Base cost = 4 + 3 + 1 = 8
    # Penalty = 2 * delayPenalty[1] = 2 * 0 = 0
    # Total = 8
    n1: int = 3
    cost1: List[List[int]] = [
        [4, 1, 9],
        [7, 3, 2],
        [8, 6, 1],
    ]
    delay_penalty1: List[int] = [0, 5]
    result1: int = solution.minimum_total_cost(n1, cost1, delay_penalty1)
    print(result1)  # Expected: 8

    # Example 2
    # Under the formal constraints, the schedule is forced: (1, 2, 3, 4)
    # Base cost = 3 + 2 + 3 + 1 = 9
    # Penalty = 3 * delayPenalty[1] = 3 * 1 = 3
    # Total = 12
    #
    # Note:
    # The problem statement says Output: 10, but its own explanation computes 12
    # for the only valid schedule. Therefore, 10 is inconsistent with the formal
    # constraints. The correct answer for the stated rules is 12.
    n2: int = 4
    cost2: List[List[int]] = [
        [3, 8, 9, 20],
        [6, 2, 7, 8],
        [9, 4, 3, 6],
        [10, 8, 2, 1],
    ]
    delay_penalty2: List[int] = [1, 4, 10]
    result2: int = solution.minimum_total_cost(n2, cost2, delay_penalty2)
    print(result2)  # Correct under the formal statement: 12