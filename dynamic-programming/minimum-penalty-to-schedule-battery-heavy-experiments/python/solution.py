"""
Title: Minimum Penalty to Schedule Battery-Heavy Experiments

Problem Description:
A research lab must run n experiments in a fixed order over n consecutive time slots.
For each slot i, the experiment scheduled there has a battery demand demand[i].

The lab may optionally activate a cooling cycle before some slots.
If a cooling cycle is activated immediately before slot i, the battery system is
considered reset for that slot, and the penalty contributed by slot i is simply demand[i].

If no cooling cycle is used before slot i, then slot i belongs to the current uninterrupted
run since the most recent cooling cycle, and its penalty is demand[i] multiplied by the
length of that current run.

Using a cooling cycle has a fixed cost resetCost, and you may use at most k cooling cycles
in total. The first slot starts with a fresh system automatically and does not require
paying resetCost.

We want the minimum total penalty:
- Sum of weighted penalties inside each contiguous group
- Plus resetCost for every optional cooling cycle used

If a group is demand[l..r], its contribution is:
    sum((t - l + 1) * demand[t] for t in [l..r])
and additionally + resetCost if l > 0.

Constraints:
- 1 <= n <= 3000
- 1 <= demand[i] <= 10^6
- 0 <= k <= min(200, n - 1)
- 1 <= resetCost <= 10^12
- Answer fits in signed 64-bit integer
"""

from typing import List


class LiChaoTree:
    """
    Li Chao segment tree for minimum queries on a fixed set of x-coordinates.

    We use this data structure to optimize a dynamic programming transition of the form:
        dp_new[i] = min_j (m_j * x_i + b_j) + extra_term(i)

    where:
    - x_i are queried in a known discrete set
    - each previous split position j contributes one line y = m_j * x + b_j

    This implementation is iterative over a segment-tree-like node array and stores
    one line per node.

    Time complexity:
        - add_line: O(log M)
        - query: O(log M)
      where M is the number of distinct x-coordinates

    Space complexity:
        O(M)
    """

    def __init__(self, xs: List[int]) -> None:
        """
        Initialize the Li Chao tree over a fixed sorted list of x-values.

        Args:
            xs: Sorted list of x-coordinates that will ever be queried.

        Returns:
            None

        Time complexity:
            O(M)

        Space complexity:
            O(M)
        """
        self.xs: List[int] = xs
        self.n: int = len(xs)
        self.size: int = 1
        while self.size < self.n:
            self.size <<= 1

        # Each node stores either None or a line represented as (m, b)
        # meaning y = m * x + b.
        self.lines: List[tuple[int, int] | None] = [None] * (2 * self.size)

    @staticmethod
    def _value(line: tuple[int, int], x: int) -> int:
        """
        Evaluate a line at x.

        Args:
            line: Tuple (m, b) representing y = m*x + b
            x: Query x-coordinate

        Returns:
            The value m*x + b

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        return line[0] * x + line[1]

    def add_line(self, new_line: tuple[int, int]) -> None:
        """
        Insert a new line into the Li Chao tree.

        Args:
            new_line: Tuple (m, b) representing y = m*x + b

        Returns:
            None

        Time complexity:
            O(log M)

        Space complexity:
            O(1) auxiliary
        """
        node: int = 1
        left: int = 0
        right: int = self.size - 1
        line = new_line

        while True:
            if self.lines[node] is None:
                self.lines[node] = line
                return

            cur = self.lines[node]

            # We compare the current stored line and the new line at:
            # - left endpoint x
            # - midpoint x
            # This is the standard Li Chao insertion logic.
            mid = (left + right) >> 1

            x_left = self.xs[min(left, self.n - 1)]
            x_mid = self.xs[min(mid, self.n - 1)]

            if self._value(line, x_mid) < self._value(cur, x_mid):
                self.lines[node], line = line, cur
                cur = self.lines[node]

            if left == right:
                return

            if self._value(line, x_left) < self._value(cur, x_left):
                node <<= 1
                right = mid
            else:
                node = (node << 1) | 1
                left = mid + 1

    def query(self, x: int) -> int:
        """
        Query the minimum y-value among all inserted lines at coordinate x.

        Args:
            x: Query x-coordinate

        Returns:
            Minimum line value at x

        Time complexity:
            O(log M)

        Space complexity:
            O(1)
        """
        # Find the index of x in the fixed coordinate list.
        # In this problem we always query only values from the original xs list,
        # so we can use binary search.
        lo, hi = 0, self.n - 1
        idx = 0
        while lo <= hi:
            mid = (lo + hi) >> 1
            if self.xs[mid] == x:
                idx = mid
                break
            if self.xs[mid] < x:
                lo = mid + 1
            else:
                hi = mid - 1

        node: int = 1
        left: int = 0
        right: int = self.size - 1
        result: int = 10**30

        while node < len(self.lines):
            line = self.lines[node]
            if line is not None:
                result = min(result, self._value(line, x))

            if left == right:
                break

            mid = (left + right) >> 1
            if idx <= mid:
                node <<= 1
                right = mid
            else:
                node = (node << 1) | 1
                left = mid + 1

        return result


class Solution:
    def minimum_penalty(self, demand: List[int], k: int, resetCost: int) -> int:
        """
        Compute the minimum total penalty using at most k optional cooling cycles.

        Key DP idea:
        Let prefix sums be:
            S[i] = sum of demand[0..i-1]
            T[i] = sum of t * demand[t-1] style weighted prefix, more precisely:
                   T[i] = sum_{u=1..i} u * demand[u-1]

        Cost of one group covering indices [l..r] can be written in O(1) using prefix sums.
        Then define:
            dp[c][i] = minimum cost to process first i experiments using exactly c resets
                       among positions before those i experiments
        Transition:
            dp[c][i] = min over j < i:
                       dp[c-1][j] + resetCost + group_cost(j, i-1)
            for c >= 1
        and base:
            dp[0][i] = group_cost(0, i-1)

        After algebra, the transition becomes:
            dp[c][i] = (T[i] - i*S[i]) + resetCost + min_j (dp[c-1][j] + j*S[j] - T[j] + i*S[j])

        For fixed c, each j contributes a line:
            y = m*x + b
        with:
            m = S[j]
            b = dp[c-1][j] + j*S[j] - T[j]
        queried at:
            x = i

        Since S[j] is nondecreasing and x=i is increasing, several optimizations are possible.
        Here we use a Li Chao tree over discrete x = 1..n, which is clean and efficient.

        Args:
            demand: Battery demands for each experiment in fixed order.
            k: Maximum number of optional cooling cycles.
            resetCost: Fixed cost paid for each optional cooling cycle.

        Returns:
            Minimum possible total penalty.

        Time complexity:
            O((k + 1) * n * log n)

        Space complexity:
            O(n)
        """
        n: int = len(demand)

        # ------------------------------------------------------------
        # Step 1: Build prefix sums.
        #
        # We use 1-based prefix arrays because they make interval formulas
        # much easier to write and reason about.
        #
        # S[i] = demand[0] + demand[1] + ... + demand[i-1]
        # T[i] = 1*demand[0] + 2*demand[1] + ... + i*demand[i-1]
        #
        # These allow us to compute the weighted cost of any group [l..r]
        # in O(1) time.
        # ------------------------------------------------------------
        prefix_sum: List[int] = [0] * (n + 1)
        weighted_prefix_sum: List[int] = [0] * (n + 1)

        for i in range(1, n + 1):
            value = demand[i - 1]
            prefix_sum[i] = prefix_sum[i - 1] + value
            weighted_prefix_sum[i] = weighted_prefix_sum[i - 1] + i * value

        def group_cost(l: int, r: int) -> int:
            """
            Compute the penalty contribution of one contiguous group demand[l..r].

            The group starts fresh, so inside this group the weights are:
                1, 2, 3, ..., (r-l+1)

            Using prefix sums:
                sum_{t=l..r} (t-l+1) * demand[t]
            can be derived in O(1).

            Args:
                l: Left index of group, 0-based
                r: Right index of group, 0-based

            Returns:
                Weighted cost of this group only, excluding resetCost.

            Time complexity:
                O(1)

            Space complexity:
                O(1)
            """
            # Convert [l..r] in 0-based indexing to prefix endpoints:
            # interval corresponds to positions (l+1) .. (r+1) in 1-based prefix arrays.
            rr = r + 1

            # Sum of (t+1)*a[t] over t=l..r is:
            # weighted_prefix_sum[rr] - weighted_prefix_sum[l]
            weighted_part = weighted_prefix_sum[rr] - weighted_prefix_sum[l]

            # We need sum of (t-l+1)*a[t].
            # Since (t-l+1) = (t+1) - l,
            # subtract l * sum(a[t]) over the interval.
            plain_part = prefix_sum[rr] - prefix_sum[l]

            return weighted_part - l * plain_part

        # ------------------------------------------------------------
        # Step 2: Base DP for zero optional resets.
        #
        # If we never reset, then the whole prefix [0..i-1] is one single group.
        # So:
        #   dp_prev[i] = group_cost(0, i-1)
        #
        # We define dp_prev[0] = 0 for convenience.
        # ------------------------------------------------------------
        dp_prev: List[int] = [0] * (n + 1)
        for i in range(1, n + 1):
            dp_prev[i] = group_cost(0, i - 1)

        # Since we may use at most k resets, not necessarily exactly k,
        # the answer is the minimum over all counts from 0..k.
        answer: int = dp_prev[n]

        # ------------------------------------------------------------
        # Step 3: DP layers for 1..k resets.
        #
        # Transition:
        #   dp_cur[i] = min over j in [1..i-1] of:
        #       dp_prev[j] + resetCost + group_cost(j, i-1)
        #
        # Why j starts from 1:
        #   A reset can only happen before some slot i > 0, so the new group
        #   cannot start at index 0 as an "optional" reset. The first slot is
        #   already fresh for free.
        #
        # Also, with c resets, we need at least c+1 groups, so at least c+1 items
        # to have non-empty groups. We naturally enforce this by only computing
        # valid i values and using valid j values.
        #
        # Algebra:
        #   group_cost(j, i-1)
        # = (weighted_prefix_sum[i] - weighted_prefix_sum[j])
        #   - j * (prefix_sum[i] - prefix_sum[j])
        # = weighted_prefix_sum[i] - i*prefix_sum[i]   ??? not directly
        #
        # A cleaner rearrangement for fixed i and variable j is:
        #   group_cost(j, i-1)
        # = weighted_prefix_sum[i] - weighted_prefix_sum[j]
        #   - j*prefix_sum[i] + j*prefix_sum[j]
        #
        # Therefore:
        #   dp_cur[i]
        # = resetCost + weighted_prefix_sum[i]
        #   + min_j (dp_prev[j] - weighted_prefix_sum[j] + j*prefix_sum[j] - j*prefix_sum[i])
        #
        # This can be written as:
        #   dp_cur[i]
        # = resetCost + weighted_prefix_sum[i]
        #   + min_j ((-j) * prefix_sum[i] + (dp_prev[j] - weighted_prefix_sum[j] + j*prefix_sum[j]))
        #
        # So each j contributes a line:
        #   slope = -j
        #   intercept = dp_prev[j] - weighted_prefix_sum[j] + j*prefix_sum[j]
        # queried at x = prefix_sum[i]
        #
        # This is even nicer because x-values are nondecreasing prefix sums.
        # We use a Li Chao tree over the discrete set of all prefix_sum[i], i=1..n.
        # ------------------------------------------------------------
        xs: List[int] = prefix_sum[1:]

        max_resets: int = min(k, n - 1)

        for resets_used in range(1, max_resets + 1):
            inf = 10**30
            dp_cur: List[int] = [inf] * (n + 1)

            # We need at least 'resets_used' previous items to place that many resets
            # before starting the last group, and at least one item in the last group.
            #
            # Valid j for transitions are previous prefix lengths where the last group starts:
            #   j >= resets_used
            # because first j items must be splittable into exactly resets_used-1 resets,
            # i.e. resets_used groups before the final group start.
            #
            # We process i from left to right and insert line for j = i-1 as we go,
            # but to keep the logic simple and beginner-friendly, we insert eligible j
            # before querying each i.
            tree = LiChaoTree(xs)

            # First eligible split point for this layer is j = resets_used.
            # That means the first i we can compute is i = resets_used + 1.
            next_j_to_add = resets_used

            for i in range(resets_used + 1, n + 1):
                # ----------------------------------------------------
                # Add all valid split points j < i into the Li Chao tree.
                #
                # For this left-to-right loop, exactly one new j becomes available
                # each time: j = i-1. We use a while loop for clarity/general safety.
                # ----------------------------------------------------
                while next_j_to_add < i:
                    j = next_j_to_add

                    slope = -j
                    intercept = (
                        dp_prev[j]
                        - weighted_prefix_sum[j]
                        + j * prefix_sum[j]
                    )

                    tree.add_line((slope, intercept))
                    next_j_to_add += 1

                # ----------------------------------------------------
                # Query the best previous split point for current i.
                #
                # The variable part depending on j is represented by the Li Chao tree.
                # Then we add the i-dependent constant terms.
                # ----------------------------------------------------
                best_transition = tree.query(prefix_sum[i])

                dp_cur[i] = resetCost + weighted_prefix_sum[i] + best_transition

            dp_prev = dp_cur
            answer = min(answer, dp_prev[n])

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    demand1 = [4, 2, 7, 3]
    k1 = 1
    reset_cost1 = 5
    result1 = solution.minimum_penalty(demand1, k1, reset_cost1)
    print(result1)  # Correct result from the formal problem statement: 26

    # Example 2
    # Important note:
    # The narrative in the provided prompt contains inconsistent arithmetic.
    # We trust the formal definition and compute the true optimum from it.
    demand2 = [9, 1, 1, 9, 1]
    k2 = 2
    reset_cost2 = 4
    result2 = solution.minimum_penalty(demand2, k2, reset_cost2)
    print(result2)

    # Additional quick sanity checks
    print(solution.minimum_penalty([5], 0, 10))      # 5
    print(solution.minimum_penalty([1, 1, 1], 2, 1)) # Can reset before each later slot if beneficial