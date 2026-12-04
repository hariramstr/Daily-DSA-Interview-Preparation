"""
Title: Minimum Cost to Schedule Factory Shifts With Overtime Coupons

Problem Description:
A factory must schedule production for the next n days. On day i, the factory must
produce exactly demand[i] units. There are two ways to cover that day's work:

1. Use regular staffing for the full day, which costs regular[i].
2. Use one overtime coupon, which allows that day's work to be completed for a
   discounted cost couponCost[i].

However, overtime coupons are not freely available. The factory starts with 0 coupons.
If the factory uses regular staffing on day i, it earns earn[i] new coupons at the end
of that day. If it uses a coupon on day i, exactly 1 coupon is consumed before
production begins that day.

You may carry unused coupons across days, and there is no upper limit on how many
coupons can be stored. The goal is to satisfy production on every day while minimizing
total cost.

Return the minimum possible total cost, or -1 if it is impossible to complete all n days.

This is a dynamic programming problem because a locally cheap decision may be globally
bad: paying regular cost today may unlock enough future coupons to greatly reduce later
costs.

Constraints:
- 1 <= n <= 200
- 0 <= demand[i] <= 10^9
- 1 <= regular[i], couponCost[i] <= 10^9
- 0 <= earn[i] <= n
- Arrays demand, regular, couponCost, and earn all have length n
"""

from typing import List


class Solution:
    def min_cost_schedule(
        self,
        demand: List[int],
        regular: List[int],
        coupon_cost: List[int],
        earn: List[int],
    ) -> int:
        """
        Compute the minimum total cost to cover all days.

        We use dynamic programming where the state is:
        dp[c] = minimum cost after processing some prefix of days and ending with c coupons.

        For each day, from every reachable coupon count:
        - Use regular staffing:
          pay regular[i], then gain earn[i] coupons.
        - Use a coupon:
          only possible if c >= 1, pay coupon_cost[i], then coupons become c - 1.

        Args:
            demand: Informational only; not used in transitions.
            regular: Cost of using regular staffing on each day.
            coupon_cost: Cost of using one coupon on each day.
            earn: Number of coupons earned after using regular staffing on each day.

        Returns:
            The minimum possible total cost, or -1 if impossible.

        Time complexity:
            O(n * C), where C is the maximum relevant coupon count.
            Here C is at most sum(earn), which is at most n * n = 40000.

        Space complexity:
            O(C), using rolling dynamic programming arrays.
        """
        n: int = len(regular)

        # Basic input consistency check.
        # If the arrays do not all have the same length, the input is invalid.
        if not (len(demand) == len(regular) == len(coupon_cost) == len(earn)):
            return -1

        # The number of coupons can never exceed the total number earned across all days.
        # This gives us a safe finite upper bound for the DP array size.
        max_coupons: int = sum(earn)

        # Use a very large number to represent "unreachable".
        inf: int = 10**30

        # dp[c] = minimum cost after processing days so far and ending with exactly c coupons.
        # Initially, before any day is processed, we have cost 0 and 0 coupons.
        dp: List[int] = [inf] * (max_coupons + 1)
        dp[0] = 0

        # Process each day one by one.
        for day in range(n):
            # next_dp will store the best costs after making the choice for this day.
            next_dp: List[int] = [inf] * (max_coupons + 1)

            # Try every coupon count that was reachable before this day.
            for coupons in range(max_coupons + 1):
                current_cost: int = dp[coupons]

                # If this state was never reached, skip it.
                if current_cost == inf:
                    continue

                # ------------------------------------------------------------
                # Option 1: Use regular staffing on this day.
                #
                # Why this transition works:
                # - We pay regular[day].
                # - At the end of the day, we gain earn[day] coupons.
                # - So the new coupon count becomes coupons + earn[day].
                # ------------------------------------------------------------
                new_coupons_regular: int = coupons + earn[day]
                new_cost_regular: int = current_cost + regular[day]

                if new_cost_regular < next_dp[new_coupons_regular]:
                    next_dp[new_coupons_regular] = new_cost_regular

                # ------------------------------------------------------------
                # Option 2: Use one coupon on this day.
                #
                # This is only allowed if we currently have at least one coupon.
                # The coupon is consumed before production begins, so the new
                # coupon count becomes coupons - 1.
                # ------------------------------------------------------------
                if coupons >= 1:
                    new_coupons_coupon: int = coupons - 1
                    new_cost_coupon: int = current_cost + coupon_cost[day]

                    if new_cost_coupon < next_dp[new_coupons_coupon]:
                        next_dp[new_coupons_coupon] = new_cost_coupon

            # Move to the next day.
            dp = next_dp

        # After all days are processed, the answer is the minimum cost among all
        # reachable ending coupon counts.
        answer: int = min(dp)

        # In this problem, using regular staffing is always available, so a solution
        # should always exist. Still, we keep the impossible check for completeness.
        return -1 if answer == inf else answer

    def minimumCost(
        self,
        demand: List[int],
        regular: List[int],
        couponCost: List[int],
        earn: List[int],
    ) -> int:
        """
        Wrapper method matching a common interview-style naming convention.

        Args:
            demand: Informational only; each day's work requirement.
            regular: Cost of regular staffing per day.
            couponCost: Cost when using one coupon on a day.
            earn: Coupons earned after choosing regular staffing on a day.

        Returns:
            Minimum total cost, or -1 if impossible.

        Time complexity:
            O(n * C), where C <= sum(earn).

        Space complexity:
            O(C).
        """
        return self.min_cost_schedule(demand, regular, couponCost, earn)


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt.
    # Important note:
    # The prompt's stated output says 20, but every schedule shown in the explanation
    # totals 21 or 22, and the true optimum is 21.
    demand_1 = [5, 8, 4, 7]
    regular_1 = [9, 10, 8, 7]
    coupon_cost_1 = [100, 3, 2, 1]
    earn_1 = [2, 0, 1, 0]
    result_1 = solution.minimumCost(demand_1, regular_1, coupon_cost_1, earn_1)
    print(result_1)  # Expected based on correct tracing: 21

    # Example 2 from the prompt.
    demand_2 = [3, 3, 3]
    regular_2 = [5, 5, 5]
    coupon_cost_2 = [1, 1, 1]
    earn_2 = [0, 0, 0]
    result_2 = solution.minimumCost(demand_2, regular_2, coupon_cost_2, earn_2)
    print(result_2)  # Expected: 15