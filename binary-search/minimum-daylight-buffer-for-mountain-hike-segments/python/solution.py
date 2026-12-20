"""
Title: Minimum Daylight Buffer for Mountain Hike Segments
Difficulty: Medium
Topic: Binary Search

Problem Description:
You are planning a multi-day mountain hike along a fixed trail. The trail is divided
into n consecutive segments, and segment i requires segments[i] hours to complete.
Hikers must walk the segments in order and cannot split a segment across two days.
Each day has the same amount of usable daylight, denoted by D hours. If the next
segment does not fit in the remaining daylight for the current day, the hiker must
stop for the day and continue from that segment the next morning.

Given an array segments and an integer maxDays, return the minimum integer value D
such that the entire trail can be completed in at most maxDays days.

This is a decision-search problem: for any candidate daylight value D, it is possible
to simulate how many days are needed if each day has exactly D hours. Your task is to
find the smallest feasible D.

Constraints:
- 1 <= n <= 100000
- 1 <= segments[i] <= 1000000000
- 1 <= maxDays <= n
- The answer fits in a 64-bit signed integer.

Example 1:
Input: segments = [7, 2, 5, 10, 8], maxDays = 2
Output: 18
Explanation: With D = 18, one valid split is [7, 2, 5] and [10, 8]. Any smaller value
fails because the last two segments already require 18 hours together, and D = 17
would force a third day.

Example 2:
Input: segments = [3, 6, 2, 4, 7], maxDays = 3
Correct Output: 9
Explanation:
- D = 8 leads to 4 days: [3], [6, 2], [4], [7]
- D = 9 leads to 3 days: [3, 6], [2, 4], [7]
So the minimum feasible daylight value is 9.
"""

from typing import List


class Solution:
    def days_needed(self, segments: List[int], daylight: int) -> int:
        """
        Simulate how many days are required if each day has exactly `daylight` hours.

        Args:
            segments: A list where segments[i] is the number of hours needed for segment i.
            daylight: Candidate daylight capacity available per day.

        Returns:
            The number of days needed to finish all segments in order.

        Time complexity:
            O(n), where n is the number of segments.

        Space complexity:
            O(1), because only a few variables are used.
        """
        # We start with day 1 because even if there is at least one segment,
        # we must use at least one day to walk something.
        days: int = 1

        # `current_day_total` stores how many hours have already been used
        # on the current day.
        current_day_total: int = 0

        # We process segments in the given order because the problem explicitly
        # says the hiker must walk them consecutively and cannot reorder them.
        for hours in segments:
            # If adding this segment still fits in today's remaining daylight,
            # we keep walking on the same day.
            if current_day_total + hours <= daylight:
                current_day_total += hours
            else:
                # Otherwise, this segment does not fit today.
                # So we must start a new day and place this segment there.
                days += 1
                current_day_total = hours

        return days

    def min_daylight(self, segments: List[int], maxDays: int) -> int:
        """
        Find the minimum integer daylight capacity needed to finish the trail
        in at most `maxDays` days.

        This uses binary search over the answer:
        - If a candidate daylight value works, try smaller values.
        - If it does not work, try larger values.

        Args:
            segments: A list where segments[i] is the number of hours needed for segment i.
            maxDays: Maximum number of days allowed to complete the hike.

        Returns:
            The minimum feasible daylight value.

        Time complexity:
            O(n * log(sum(segments))), because each binary search step runs
            a linear simulation over the segments.

        Space complexity:
            O(1), excluding input storage.
        """
        # Lower bound:
        # The daylight must be at least the largest single segment,
        # because a segment cannot be split across days.
        left: int = max(segments)

        # Upper bound:
        # In the worst case, we could do everything in one day,
        # so the total sum is always a feasible capacity.
        right: int = sum(segments)

        # `answer` will store the best feasible daylight found so far.
        # We initialize it to `right`, which is guaranteed to work.
        answer: int = right

        # Standard binary search on the answer space.
        while left <= right:
            # Middle candidate daylight value.
            mid: int = (left + right) // 2

            # Compute how many days are needed if each day has `mid` hours.
            required_days: int = self.days_needed(segments, mid)

            # If we can finish within the allowed number of days,
            # then `mid` is feasible. We record it and try to do better
            # by searching for an even smaller feasible value.
            if required_days <= maxDays:
                answer = mid
                right = mid - 1
            else:
                # If too many days are needed, `mid` is too small.
                # We must increase the daylight capacity.
                left = mid + 1

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    segments1: List[int] = [7, 2, 5, 10, 8]
    max_days1: int = 2
    result1: int = solution.min_daylight(segments1, max_days1)
    print("Example 1:")
    print("segments =", segments1)
    print("maxDays =", max_days1)
    print("Minimum daylight =", result1)
    print()

    # Example 2
    segments2: List[int] = [3, 6, 2, 4, 7]
    max_days2: int = 3
    result2: int = solution.min_daylight(segments2, max_days2)
    print("Example 2:")
    print("segments =", segments2)
    print("maxDays =", max_days2)
    print("Minimum daylight =", result2)
    print()

    # Additional quick checks
    segments3: List[int] = [1, 2, 3, 4, 5]
    max_days3: int = 5
    result3: int = solution.min_daylight(segments3, max_days3)
    print("Additional Example 3:")
    print("segments =", segments3)
    print("maxDays =", max_days3)
    print("Minimum daylight =", result3)
    print()

    segments4: List[int] = [1, 2, 3, 4, 5]
    max_days4: int = 1
    result4: int = solution.min_daylight(segments4, max_days4)
    print("Additional Example 4:")
    print("segments =", segments4)
    print("maxDays =", max_days4)
    print("Minimum daylight =", result4)