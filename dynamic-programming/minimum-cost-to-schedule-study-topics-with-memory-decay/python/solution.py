"""
Title: Minimum Cost to Schedule Study Topics with Memory Decay

Problem Description:
You are preparing a study plan for an exam over n days. On day i, you must study exactly
one topic from a catalog of m topics. Studying topic j on day i has a base effort cost
baseCost[i][j]. However, if you studied the same topic recently, your notes are still
fresh and the effective cost becomes smaller. Specifically, if the previous day on which
you studied topic j was day p, then the actual cost on day i is max(0, baseCost[i][j] - decay[i - p]),
where decay[d] is a given nondecreasing array for 1 <= d <= n. If topic j has never been
studied before, no discount applies.

You are also given a required array need of length m, where need[j] is the minimum number
of times topic j must appear in the full n-day plan. Your task is to compute the minimum
possible total cost to build a valid schedule of exactly n days that satisfies all topic
frequency requirements. If no valid schedule exists, return -1.

Constraints:
- 1 <= n <= 60
- 1 <= m <= 8
- 0 <= need[j] <= n
- sum(need) <= n
- 0 <= baseCost[i][j] <= 10^6
- 0 <= decay[d] <= 10^6
- decay is nondecreasing
"""

from typing import Dict, List, Tuple


class Solution:
    def _build_count_states(self, need: List[int], n: int) -> Tuple[List[Tuple[int, ...]], Dict[Tuple[int, ...], int]]:
        """
        Build all capped count states and a mapping from state tuple to integer id.

        Each topic count is capped at need[j]. This is enough because the final constraint
        only asks whether we reached at least need[j], not the exact larger value.

        Args:
            need: Minimum required appearances for each topic.
            n: Number of days.

        Returns:
            A pair:
            - list of all count-state tuples
            - dictionary mapping each tuple to its integer id

        Time complexity:
            O(product(need[j] + 1) * m)

        Space complexity:
            O(product(need[j] + 1) * m)
        """
        states: List[Tuple[int, ...]] = [tuple()]
        for req in need:
            new_states: List[Tuple[int, ...]] = []
            for prefix in states:
                for value in range(req + 1):
                    new_states.append(prefix + (value,))
            states = new_states

        state_to_id: Dict[Tuple[int, ...], int] = {state: idx for idx, state in enumerate(states)}
        return states, state_to_id

    def _encode_last_days(self, last_days: List[int], base: int) -> int:
        """
        Encode the vector of last-seen days into a single integer using base-(n+1) digits.

        Day values are in [0, n], where 0 means "never studied before".

        Args:
            last_days: Last studied day for each topic.
            base: Encoding base, equal to n + 1.

        Returns:
            Encoded integer key.

        Time complexity:
            O(m)

        Space complexity:
            O(1)
        """
        key: int = 0
        for value in last_days:
            key = key * base + value
        return key

    def _decode_last_days(self, key: int, m: int, base: int) -> List[int]:
        """
        Decode an integer key back into the vector of last-seen days.

        Args:
            key: Encoded state key.
            m: Number of topics.
            base: Encoding base, equal to n + 1.

        Returns:
            List of last studied days for each topic.

        Time complexity:
            O(m)

        Space complexity:
            O(m)
        """
        result: List[int] = [0] * m
        for idx in range(m - 1, -1, -1):
            result[idx] = key % base
            key //= base
        return result

    def min_cost_schedule(self, n: int, m: int, baseCost: List[List[int]], decay: List[int], need: List[int]) -> int:
        """
        Compute the minimum total cost of a valid n-day study schedule.

        The algorithm uses dynamic programming over days. A DP state contains:
        1) the capped counts of how many times each topic has been used so far
        2) the last day each topic was studied

        Why this state is sufficient:
        - Future discounts only depend on the most recent previous day of the same topic.
        - Final feasibility only depends on whether each topic count reaches need[j], so
          counts can be safely capped at need[j].

        Args:
            n: Number of days.
            m: Number of topics.
            baseCost: baseCost[i][j] is the base effort of studying topic j on day i.
            decay: decay[d - 1] gives the discount when the same topic was last studied d days ago.
            need: Minimum required number of appearances for each topic.

        Returns:
            Minimum total cost, or -1 if no valid schedule exists.

        Time complexity:
            In the worst case this DP can be large. Let S = product(need[j] + 1), and let
            T be the number of reachable last-day patterns encountered during the DP.
            The transition work is roughly O(n * number_of_reachable_states * m).
            This is exponential in m but practical here because m <= 8 and n <= 60.

        Space complexity:
            O(number_of_reachable_states)
        """
        # ------------------------------------------------------------
        # Step 1: Quick impossible-case check.
        #
        # If the total minimum required appearances already exceeds the number of days,
        # then there is no way to build any valid schedule.
        # ------------------------------------------------------------
        if sum(need) > n:
            return -1

        # ------------------------------------------------------------
        # Step 2: Build all capped count states.
        #
        # Example:
        # need = [2, 1]
        # Then possible capped count states are:
        # (0,0), (0,1), (1,0), (1,1), (2,0), (2,1)
        #
        # We cap counts because once a topic has already been used need[j] times,
        # using it more does not change whether the final requirement is satisfied.
        # ------------------------------------------------------------
        count_states, count_state_to_id = self._build_count_states(need, n)
        target_count_state: Tuple[int, ...] = tuple(need)

        # ------------------------------------------------------------
        # Step 3: Prepare helpers for encoding the "last studied day" vector.
        #
        # For each topic j, last_days[j] is:
        # - 0 if topic j has never been studied yet
        # - otherwise the 1-based day index of its most recent appearance
        #
        # We encode this vector into one integer so it can be used as a dictionary key.
        # ------------------------------------------------------------
        base: int = n + 1

        # ------------------------------------------------------------
        # Step 4: Initialize DP for day 0 (before any study day).
        #
        # Initial count state is all zeros.
        # Initial last-day vector is all zeros (nothing studied yet).
        #
        # dp maps:
        #   (count_state_id, encoded_last_days) -> minimum total cost
        # ------------------------------------------------------------
        zero_count_state: Tuple[int, ...] = tuple(0 for _ in range(m))
        zero_count_id: int = count_state_to_id[zero_count_state]
        zero_last_key: int = self._encode_last_days([0] * m, base)

        dp: Dict[Tuple[int, int], int] = {(zero_count_id, zero_last_key): 0}

        # ------------------------------------------------------------
        # Step 5: Process days one by one.
        #
        # We use 1-based day numbering for the discount formula because the problem
        # defines the previous studied day p and current day i, so the gap is i - p.
        #
        # For each current DP state, we try choosing every possible topic for the
        # current day and compute:
        # - the actual cost for that choice
        # - the updated capped counts
        # - the updated last-day vector
        #
        # Then we relax the next DP state with the smaller total cost.
        # ------------------------------------------------------------
        for day in range(1, n + 1):
            next_dp: Dict[Tuple[int, int], int] = {}

            # Iterate through every reachable state after day-1.
            for (count_id, last_key), current_cost in dp.items():
                counts: Tuple[int, ...] = count_states[count_id]
                last_days: List[int] = self._decode_last_days(last_key, m, base)

                # Try scheduling each topic on this day.
                for topic in range(m):
                    # ------------------------------------------------
                    # Compute the actual cost for choosing this topic.
                    #
                    # If this topic has never been studied before, no discount applies.
                    # Otherwise, let previous day be p = last_days[topic].
                    # Gap = day - p, and discount = decay[gap - 1] because decay is
                    # given as a 0-based Python list representing distances 1..n.
                    # ------------------------------------------------
                    previous_day: int = last_days[topic]
                    actual_cost: int = baseCost[day - 1][topic]

                    if previous_day != 0:
                        gap: int = day - previous_day
                        discount: int = decay[gap - 1]
                        actual_cost = max(0, actual_cost - discount)

                    new_total_cost: int = current_cost + actual_cost

                    # ------------------------------------------------
                    # Update the capped count state.
                    #
                    # We only increase the chosen topic's count, but cap it at need[topic].
                    # This keeps the state space finite and focused on what matters.
                    # ------------------------------------------------
                    new_counts_list: List[int] = list(counts)
                    if new_counts_list[topic] < need[topic]:
                        new_counts_list[topic] += 1
                    new_counts: Tuple[int, ...] = tuple(new_counts_list)
                    new_count_id: int = count_state_to_id[new_counts]

                    # ------------------------------------------------
                    # Update the last-day vector:
                    # the chosen topic was just studied on 'day'.
                    # All other topics keep their previous last studied day.
                    # ------------------------------------------------
                    new_last_days: List[int] = last_days[:]
                    new_last_days[topic] = day
                    new_last_key: int = self._encode_last_days(new_last_days, base)

                    state_key: Tuple[int, int] = (new_count_id, new_last_key)

                    # ------------------------------------------------
                    # Standard DP relaxation:
                    # keep only the minimum cost for each state.
                    # ------------------------------------------------
                    old_best: int = next_dp.get(state_key, -1)
                    if old_best == -1 or new_total_cost < old_best:
                        next_dp[state_key] = new_total_cost

            dp = next_dp

        # ------------------------------------------------------------
        # Step 6: Among all states after exactly n days, find the minimum cost whose
        # capped count state equals the target need vector.
        #
        # Because counts are capped, equality with target_count_state means every
        # topic requirement has been satisfied.
        # ------------------------------------------------------------
        target_count_id: int = count_state_to_id[target_count_state]
        answer: int = -1

        for (count_id, _last_key), total_cost in dp.items():
            if count_id == target_count_id:
                if answer == -1 or total_cost < answer:
                    answer = total_cost

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    n1 = 4
    m1 = 2
    baseCost1 = [
        [5, 8],
        [6, 4],
        [3, 7],
        [8, 2],
    ]
    decay1 = [0, 2, 5, 6]
    need1 = [2, 1]
    result1 = solution.min_cost_schedule(n1, m1, baseCost1, decay1, need1)
    print(result1)  # Expected: 10

    # Example 2
    n2 = 3
    m2 = 3
    baseCost2 = [
        [2, 9, 4],
        [7, 3, 8],
        [6, 5, 1],
    ]
    decay2 = [0, 1, 3]
    need2 = [2, 2, 0]
    result2 = solution.min_cost_schedule(n2, m2, baseCost2, decay2, need2)
    print(result2)  # Expected: -1