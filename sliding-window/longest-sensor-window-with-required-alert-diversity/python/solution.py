"""
Title: Longest Sensor Window With Required Alert Diversity

Problem Description:
You are given an array alerts of length n, where alerts[i] is the alert type produced
by a monitoring system at time i. You are also given an integer array need of length m,
where each need[j] = [type, minCount] means that any valid window must contain alert
type type at least minCount times. In addition, you are given an integer maxDistinct,
meaning the window may contain at most maxDistinct distinct alert types in total,
including both required and non-required types.

Your task is to return the length of the longest contiguous subarray of alerts that
satisfies both conditions:
1. For every pair [type, minCount] in need, the window contains that type at least
   minCount times.
2. The number of distinct alert types inside the window is at most maxDistinct.

If no valid window exists, return 0.

This problem is designed for large log streams, so an efficient solution is required.
A brute-force check of all subarrays will time out. Be careful: a window can contain
extra occurrences of required types, and it may also contain unrelated types as long as
the distinct-type limit is not exceeded. The challenge is to expand and shrink the
window while simultaneously tracking requirement satisfaction and distinct-count
feasibility.
"""

from typing import Dict, List


class Solution:
    def longest_sensor_window(
        self,
        alerts: List[int],
        need: List[List[int]],
        max_distinct: int,
    ) -> int:
        """
        Find the length of the longest contiguous window that:
        1) contains each required alert type at least its minimum count, and
        2) contains at most max_distinct distinct alert types total.

        Args:
            alerts: List of alert types over time.
            need: List of [type, minCount] requirements.
            max_distinct: Maximum allowed number of distinct alert types in a valid window.

        Returns:
            The maximum valid window length. Returns 0 if no valid window exists.

        Time complexity:
            O(n), where n is len(alerts), because each pointer moves from left to right
            at most once.

        Space complexity:
            O(k + m), where k is the number of distinct values currently tracked in the
            sliding window and m is the number of required types.
        """
        # -----------------------------
        # Step 1: Build a fast lookup map for requirements.
        # -----------------------------
        # We convert the "need" list into a dictionary:
        #   required[type] = minimum count needed
        #
        # Why?
        # - We need O(1) average-time checks to know whether an alert type is required.
        # - We also need to know the exact threshold for each required type.
        required: Dict[int, int] = {}
        for alert_type, min_count in need:
            required[alert_type] = min_count

        # Number of different required types that must be satisfied.
        total_required_types: int = len(required)

        # Quick impossibility check:
        # If the number of required distinct types itself is already greater than
        # max_distinct, then no window can ever be valid.
        if total_required_types > max_distinct:
            return 0

        # Another useful impossibility check:
        # If the total minimum required occurrences exceed the entire array length,
        # then it is impossible to satisfy all requirements.
        total_min_needed: int = 0
        for min_count in required.values():
            total_min_needed += min_count
        if total_min_needed > len(alerts):
            return 0

        # -----------------------------
        # Step 2: Prepare sliding window state.
        # -----------------------------
        # window_count keeps the frequency of every alert type currently inside
        # the window [left, right].
        #
        # We track all types, not only required ones, because the distinct-type limit
        # applies to every type in the window.
        window_count: Dict[int, int] = {}

        # left is the left boundary of the sliding window.
        left: int = 0

        # distinct_count = how many different alert types are currently in the window.
        distinct_count: int = 0

        # satisfied_required_types = how many required alert types currently meet
        # their minimum count.
        #
        # Example:
        # if need says type 1 needs 2 copies, then:
        # - count 0 or 1 => not satisfied
        # - count 2 or more => satisfied
        #
        # We only increment this number at the exact moment a required type reaches
        # its threshold, and decrement it at the exact moment it falls below threshold.
        satisfied_required_types: int = 0

        # best stores the maximum valid window length found so far.
        best: int = 0

        # -----------------------------
        # Step 3: Expand the window with the right pointer.
        # -----------------------------
        # We iterate right from 0 to n-1, adding alerts[right] into the window.
        for right, value in enumerate(alerts):
            # If this value is not currently in the window, adding it creates a new
            # distinct type.
            if window_count.get(value, 0) == 0:
                distinct_count += 1

            # Add the current alert to the window frequency map.
            window_count[value] = window_count.get(value, 0) + 1

            # If this alert type is one of the required types, we may have just
            # satisfied its minimum count.
            if value in required:
                # We only increase satisfied_required_types when the count becomes
                # exactly equal to the required threshold.
                #
                # Why exactly equal?
                # Because if count goes from threshold to threshold+1, it was already
                # satisfied before, so we must not count it twice.
                if window_count[value] == required[value]:
                    satisfied_required_types += 1

            # -----------------------------
            # Step 4: Restore feasibility for the distinct-type constraint.
            # -----------------------------
            # The window is not allowed to have more than max_distinct distinct types.
            # If it does, we must move left forward until the distinct count is valid.
            #
            # Important:
            # We only shrink here when the distinct constraint is violated.
            # We do NOT shrink just because the window is valid, because the goal is
            # to find the longest valid window, so keeping it as large as possible is
            # beneficial.
            while distinct_count > max_distinct:
                left_value: int = alerts[left]

                # Before removing left_value, if it is required and currently exactly
                # at its threshold, then removing one copy will make it unsatisfied.
                if left_value in required:
                    if window_count[left_value] == required[left_value]:
                        satisfied_required_types -= 1

                # Remove one occurrence of the leftmost value.
                window_count[left_value] -= 1

                # If its count becomes zero, it is no longer present in the window,
                # so the number of distinct types decreases.
                if window_count[left_value] == 0:
                    distinct_count -= 1
                    del window_count[left_value]

                # Move the left boundary rightward.
                left += 1

            # -----------------------------
            # Step 5: Check whether the current window is fully valid.
            # -----------------------------
            # A window is valid if:
            # - all required types are satisfied, and
            # - distinct_count <= max_distinct
            #
            # The second condition is guaranteed here because of the while-loop above.
            if satisfied_required_types == total_required_types:
                current_length: int = right - left + 1
                if current_length > best:
                    best = current_length

        return best

    def longestSensorWindow(
        self,
        alerts: List[int],
        need: List[List[int]],
        maxDistinct: int,
    ) -> int:
        """
        Compatibility wrapper using camelCase naming.

        Args:
            alerts: List of alert types over time.
            need: List of [type, minCount] requirements.
            maxDistinct: Maximum allowed number of distinct alert types in a valid window.

        Returns:
            The maximum valid window length. Returns 0 if no valid window exists.

        Time complexity:
            O(n), where n is len(alerts).

        Space complexity:
            O(k + m), where k is the number of distinct values tracked in the current
            window and m is the number of required types.
        """
        return self.longest_sensor_window(alerts, need, maxDistinct)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    alerts_1: List[int] = [4, 1, 2, 1, 3, 2, 1, 4, 3, 2]
    need_1: List[List[int]] = [[1, 2], [2, 2], [3, 1]]
    max_distinct_1: int = 4
    result_1: int = solution.longest_sensor_window(alerts_1, need_1, max_distinct_1)
    print(result_1)  # Expected: 8

    # Example 2
    alerts_2: List[int] = [7, 5, 7, 8, 5, 9, 7, 5]
    need_2: List[List[int]] = [[7, 2], [5, 2], [8, 1]]
    max_distinct_2: int = 3
    result_2: int = solution.longest_sensor_window(alerts_2, need_2, max_distinct_2)
    print(result_2)  # Expected: 5

    # Additional quick checks
    alerts_3: List[int] = [1, 2, 3]
    need_3: List[List[int]] = [[1, 1], [2, 1], [3, 1]]
    max_distinct_3: int = 2
    result_3: int = solution.longest_sensor_window(alerts_3, need_3, max_distinct_3)
    print(result_3)  # Expected: 0

    alerts_4: List[int] = [1, 1, 2, 2, 3, 3, 2, 1]
    need_4: List[List[int]] = [[1, 2], [2, 2]]
    max_distinct_4: int = 3
    result_4: int = solution.longest_sensor_window(alerts_4, need_4, max_distinct_4)
    print(result_4)  # Expected: 8