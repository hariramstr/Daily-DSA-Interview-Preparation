"""
Title: Maximum Training Points with Topic Cooldown

Problem Description:
A learning platform offers n days of optional training. On day i, you may study
exactly one topic from a catalog of m topics, or skip the day entirely. If you
study topic j on day i, you earn points[i][j]. However, the platform applies a
cooldown rule: once you study a topic, you cannot study that same topic again
for the next k days. In other words, if you choose topic j on day i, then topic
j cannot be chosen on days i+1 through i+k. Skipping a day earns 0 points and
does not create any cooldown.

Your task is to compute the maximum total points you can earn over all n days
while respecting the cooldown rule.

This is a realistic scheduling optimization problem where local greedy choices
may fail because picking a high-value topic today can block better future
combinations. You should return only the maximum possible score.

Constraints:
- 1 <= n <= 200
- 1 <= m <= 8
- 0 <= k <= 7
- 0 <= points[i][j] <= 10^4
- points is an n x m integer matrix
"""

from typing import Dict, List, Tuple


class Solution:
    def max_training_points(self, points: List[List[int]], k: int) -> int:
        """
        Compute the maximum total training points with a per-topic cooldown.

        We process days from left to right using dynamic programming.
        The key idea is that, on any day, the future choices only depend on
        how many more days each topic must wait before it becomes available again.

        Args:
            points: A matrix where points[i][j] is the score earned by studying
                topic j on day i.
            k: Cooldown length. After using a topic, that same topic cannot be
                used for the next k days.

        Returns:
            The maximum total score achievable over all days.

        Time complexity:
            O(n * S * m), where:
            - n is the number of days
            - m is the number of topics
            - S is the number of reachable cooldown states
            In the worst case, S can be up to (k + 1)^m, but with m <= 8 and
            k <= 7 this state-based DP is practical for the given constraints.

        Space complexity:
            O(S), where S is the number of states stored for one day.
        """
        # If there are no days or no topics, the answer is trivially 0.
        # The problem constraints guarantee at least one day and one topic,
        # but this makes the function safer and easier to understand.
        if not points or not points[0]:
            return 0

        # Number of days and number of topics.
        n: int = len(points)
        m: int = len(points[0])

        # A DP state is a tuple of length m.
        # For each topic j, state[j] tells us how many more days topic j must wait
        # before it becomes available again.
        #
        # Interpretation:
        # - 0 means the topic is available today.
        # - A positive number x means the topic is still cooling down for x more days.
        #
        # Example with m = 3:
        # state = (0, 2, 1)
        # means:
        # - topic 0 can be chosen today
        # - topic 1 must wait 2 more days
        # - topic 2 must wait 1 more day
        #
        # We start before day 0 with no cooldown on any topic.
        initial_state: Tuple[int, ...] = tuple(0 for _ in range(m))

        # dp maps:
        #   cooldown_state -> best score achievable after processing previous days
        #
        # At the start, before any day is processed, the only possible state is
        # "all topics available" with score 0.
        dp: Dict[Tuple[int, ...], int] = {initial_state: 0}

        # Process each day one by one.
        for day in range(n):
            # next_dp will store the best scores for states after making a choice
            # on the current day.
            next_dp: Dict[Tuple[int, ...], int] = {}

            # We examine every reachable cooldown configuration from the previous day.
            for state, current_score in dp.items():
                # ---------------------------------------------------------------
                # Option 1: Skip the current day
                # ---------------------------------------------------------------
                # Skipping gives 0 points today, and importantly, skipping does NOT
                # create any new cooldown.
                #
                # However, time still passes by one day, so all existing cooldowns
                # decrease by 1, but never below 0.
                skipped_state: Tuple[int, ...] = tuple(
                    max(0, remaining - 1) for remaining in state
                )

                # If this resulting state has not been seen yet today, or if we found
                # a better score for it, update it.
                if skipped_state not in next_dp or current_score > next_dp[skipped_state]:
                    next_dp[skipped_state] = current_score

                # ---------------------------------------------------------------
                # Option 2: Study one available topic today
                # ---------------------------------------------------------------
                # We try every topic. A topic can only be chosen if its cooldown
                # value is 0, meaning it is available today.
                for topic in range(m):
                    if state[topic] != 0:
                        # This topic is still cooling down, so it cannot be chosen today.
                        continue

                    # First, let one day pass for all topics, because after today's
                    # action we move to the next day.
                    #
                    # This reduces every existing cooldown by 1, but not below 0.
                    new_state_list: List[int] = [
                        max(0, remaining - 1) for remaining in state
                    ]

                    # Now apply the effect of choosing this topic today.
                    #
                    # If we choose topic `topic` today, then it cannot be chosen on
                    # the next k days. Therefore, in the state for the NEXT day,
                    # its remaining cooldown should be exactly k.
                    #
                    # Why k and not k+1?
                    # Because the state is defined for the next day after today's
                    # action has already consumed one day of time progression.
                    #
                    # Example:
                    # - If k = 2 and we choose topic A today,
                    # - then A is forbidden on the next 2 days,
                    # - so tomorrow's state should say "2 days remaining".
                    new_state_list[topic] = k

                    new_state: Tuple[int, ...] = tuple(new_state_list)

                    # Add today's earned points for this topic.
                    new_score: int = current_score + points[day][topic]

                    # Keep only the best score for each resulting state.
                    if new_state not in next_dp or new_score > next_dp[new_state]:
                        next_dp[new_state] = new_score

            # Move to the next day.
            dp = next_dp

        # After processing all days, the answer is simply the best score among
        # all reachable ending states.
        return max(dp.values(), default=0)

    def maximumTrainingPoints(self, points: List[List[int]], k: int) -> int:
        """
        Wrapper method using an alternative camelCase name.

        This method is provided for convenience in case a platform expects a
        different naming style.

        Args:
            points: A matrix where points[i][j] is the score earned by studying
                topic j on day i.
            k: Cooldown length.

        Returns:
            The maximum total score achievable.

        Time complexity:
            O(n * S * m), where S is the number of reachable cooldown states.

        Space complexity:
            O(S), where S is the number of states stored for one day.
        """
        return self.max_training_points(points, k)


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1 from the problem statement.
    points1: List[List[int]] = [
        [8, 5, 6],
        [7, 9, 4],
        [6, 3, 10],
        [5, 8, 7],
    ]
    k1: int = 1
    result1: int = solution.max_training_points(points1, k1)
    print("Example 1 Result:", result1)  # Expected: 35

    # Example 2 from the problem statement.
    points2: List[List[int]] = [
        [10, 1],
        [9, 8],
        [7, 6],
        [12, 2],
    ]
    k2: int = 2
    result2: int = solution.max_training_points(points2, k2)
    print("Example 2 Result:", result2)  # Expected: 30

    # Additional small sanity check:
    # If k = 0, the same topic can be chosen every day without restriction.
    points3: List[List[int]] = [
        [3, 1],
        [4, 2],
        [5, 6],
    ]
    k3: int = 0
    result3: int = solution.max_training_points(points3, k3)
    print("Additional Test Result:", result3)  # Expected: 3 + 4 + 6 = 13