"""
Title: Minimum Cost to Schedule Study Topics with Memory Boosters

Problem Description:
You are planning a sequence of study sessions for an exam. There are n days, and on day i
you must study exactly one topic chosen from 0 to m - 1. The understanding value of
studying topic t on day i is given by understanding[i][t]. A higher value is better.

However, changing topics between consecutive days causes mental switching cost.
The switching cost from topic a on one day to topic b on the next day is given by
switchCost[a][b].

In addition, you own exactly k one-time memory boosters. If you use a booster on day i,
the understanding value gained that day is doubled for the chosen topic.
At most one booster can be used per day.

Your goal is to maximize the total net score over all n days, where net score is the sum
of gained understanding values minus the sum of switching costs between consecutive days.

Return the maximum possible net score.

Formally, if topic choice is topics[0...n-1] and boosterUsed[i] is 0 or 1, then the score is:
sum(understanding[i][topics[i]] * (2 if boosterUsed[i] else 1))
- sum(switchCost[topics[i-1]][topics[i]] for i from 1 to n-1)
subject to exactly one topic per day and at most k boosted days.

Constraints:
- 1 <= n <= 100
- 1 <= m <= 50
- 0 <= k <= n
- 0 <= understanding[i][t] <= 10^4
- 0 <= switchCost[a][b] <= 10^4
- The answer fits in a 64-bit signed integer
"""

from typing import List


class Solution:
    def maximum_net_score(
        self,
        n: int,
        m: int,
        k: int,
        understanding: List[List[int]],
        switch_cost: List[List[int]],
    ) -> int:
        """
        Compute the maximum possible net score over all study days.

        We use dynamic programming where:
        - day is processed from left to right
        - current topic is tracked
        - number of boosters used so far is tracked

        State meaning:
        dp_prev[used][topic] = best score after finishing the previous day,
        having used exactly 'used' boosters total, and ending on 'topic'.

        Transition:
        To compute the value for today's topic 'cur_topic', we consider every possible
        previous topic 'prev_topic'. Moving from prev_topic to cur_topic costs
        switch_cost[prev_topic][cur_topic].

        Then for today's understanding gain, we have two choices:
        1. Do not use a booster today
        2. Use a booster today (if we still have boosters available)

        Args:
            n: Number of days.
            m: Number of topics.
            k: Maximum number of boosters that can be used.
            understanding: Matrix where understanding[i][t] is the value of studying
                topic t on day i.
            switch_cost: Matrix where switch_cost[a][b] is the cost to move from
                topic a on one day to topic b on the next day.

        Returns:
            The maximum achievable net score.

        Time complexity:
            O(n * k * m * m)

        Space complexity:
            O(k * m)
        """
        # We use a very small number as "negative infinity" for impossible states.
        # This is safe because all real answers fit in 64-bit signed integer range,
        # and our values are much larger than any possible negative score we would see.
        neg_inf: int = -10**30

        # ------------------------------------------------------------
        # Base case initialization for day 0
        # ------------------------------------------------------------
        # On the first day, there is no previous day, so:
        # - no switching cost is paid
        # - we simply choose a topic
        # - optionally use a booster if k >= 1
        #
        # dp_prev[used][topic] means:
        # best score after day 0, ending with 'topic', using exactly 'used' boosters.
        dp_prev: List[List[int]] = [[neg_inf] * m for _ in range(k + 1)]

        for topic in range(m):
            # Choose this topic on day 0 without using a booster.
            dp_prev[0][topic] = understanding[0][topic]

            # If we are allowed to use at least one booster, we can also boost day 0.
            if k >= 1:
                dp_prev[1][topic] = understanding[0][topic] * 2

        # ------------------------------------------------------------
        # Process days 1 to n - 1
        # ------------------------------------------------------------
        # For each new day, we build a fresh DP table dp_cur from dp_prev.
        for day in range(1, n):
            # Initialize current day's DP table with impossible values.
            dp_cur: List[List[int]] = [[neg_inf] * m for _ in range(k + 1)]

            # We iterate over how many boosters have been used up to the previous day.
            for used in range(k + 1):
                # For each possible previous topic, if the state is reachable,
                # we try transitioning to every current topic.
                for prev_topic in range(m):
                    prev_score: int = dp_prev[used][prev_topic]

                    # Skip impossible states to avoid unnecessary work.
                    if prev_score == neg_inf:
                        continue

                    # Try every topic choice for the current day.
                    for cur_topic in range(m):
                        # If we move from prev_topic to cur_topic, we pay switching cost.
                        # This applies even if prev_topic == cur_topic, because the problem
                        # explicitly allows switch_cost[a][a] to be nonzero.
                        transition_score: int = prev_score - switch_cost[prev_topic][cur_topic]

                        # --------------------------------------------------------
                        # Option 1: Do NOT use a booster today
                        # --------------------------------------------------------
                        no_boost_score: int = transition_score + understanding[day][cur_topic]
                        if no_boost_score > dp_cur[used][cur_topic]:
                            dp_cur[used][cur_topic] = no_boost_score

                        # --------------------------------------------------------
                        # Option 2: Use a booster today
                        # --------------------------------------------------------
                        # We can only do this if we still have a booster available.
                        if used < k:
                            boost_score: int = transition_score + understanding[day][cur_topic] * 2
                            if boost_score > dp_cur[used + 1][cur_topic]:
                                dp_cur[used + 1][cur_topic] = boost_score

            # Move to the next day.
            dp_prev = dp_cur

        # ------------------------------------------------------------
        # Final answer extraction
        # ------------------------------------------------------------
        # The problem says "at most k boosted days", so any number of used boosters
        # from 0 to k is valid. We take the best among all ending topics and all
        # allowed booster counts.
        answer: int = neg_inf
        for used in range(k + 1):
            for topic in range(m):
                if dp_prev[used][topic] > answer:
                    answer = dp_prev[used][topic]

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    n1 = 3
    m1 = 2
    k1 = 1
    understanding1 = [
        [5, 1],
        [4, 7],
        [3, 6],
    ]
    switch_cost1 = [
        [0, 2],
        [2, 0],
    ]
    result1 = solution.maximum_net_score(n1, m1, k1, understanding1, switch_cost1)
    print("Example 1 Output:", result1)  # Expected: 22

    # Example 2
    n2 = 4
    m2 = 3
    k2 = 2
    understanding2 = [
        [3, 8, 2],
        [6, 1, 4],
        [5, 7, 3],
        [2, 9, 6],
    ]
    switch_cost2 = [
        [0, 5, 1],
        [5, 0, 2],
        [1, 2, 0],
    ]
    result2 = solution.maximum_net_score(n2, m2, k2, understanding2, switch_cost2)
    print("Example 2 Output:", result2)  # Expected: 41