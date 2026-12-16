"""
Title: Find the Earliest Day a Store Beats Last Week

Problem Description:
A retail team tracks daily sales for two equal-length periods: last week and this week.
You are given two integer arrays, `lastWeek` and `thisWeek`, where `lastWeek[i]` is the
sales total on day `i` of the previous week and `thisWeek[i]` is the sales total on the
corresponding day this week.

Your task is to return the smallest index `i` such that:
    thisWeek[i] > lastWeek[i]

If there is no such day, return -1.

This is a simple array scanning problem that tests careful comparison logic and handling
of edge cases. The answer must be the earliest matching day, not just any day where this
week's sales are higher. If the arrays contain only equal values or this week's values
are always lower, the result is -1.

Constraints:
- 1 <= lastWeek.length == thisWeek.length <= 100000
- 0 <= lastWeek[i], thisWeek[i] <= 1000000

Example 1:
Input:
    lastWeek = [120, 150, 130, 160]
    thisWeek = [110, 155, 140, 150]
Output:
    1
Explanation:
    At index 0, 110 is not greater than 120.
    At index 1, 155 is greater than 150, so the earliest day is 1.

Example 2:
Input:
    lastWeek = [90, 80, 70]
    thisWeek = [90, 80, 70]
Output:
    -1
Explanation:
    No day in this week has sales strictly greater than the corresponding day in last week.
"""

from typing import List


class Solution:
    def earliest_day_beats_last_week(self, lastWeek: List[int], thisWeek: List[int]) -> int:
        """
        Find the earliest index where this week's sales are strictly greater than last week's sales.

        Args:
            lastWeek: A list of integers representing sales from last week.
            thisWeek: A list of integers representing sales from this week.

        Returns:
            The smallest index i such that thisWeek[i] > lastWeek[i].
            Returns -1 if no such index exists.

        Time Complexity:
            O(n), where n is the length of the arrays, because we scan through the arrays once.

        Space Complexity:
            O(1), because we use only a constant amount of extra space.
        """
        # We scan from left to right because the problem asks for the earliest index.
        # "Earliest" means the smallest index, so the first valid match we encounter
        # is immediately the correct answer.
        #
        # This is why a simple linear scan is the best choice:
        # 1. It is easy to understand.
        # 2. It checks indices in the exact order we care about.
        # 3. It runs in O(n), which matches the expected efficient solution.
        #
        # We do not need any extra data structures like sets, dictionaries, stacks,
        # or queues because each decision depends only on comparing two values at
        # the same index.

        for i in range(len(lastWeek)):
            # At each position i:
            # - lastWeek[i] is the sales value from the previous week
            # - thisWeek[i] is the sales value from the current week
            #
            # We must check whether this week's sales are STRICTLY greater.
            # That means:
            #   thisWeek[i] > lastWeek[i]
            #
            # Important:
            # - If values are equal, that does NOT count.
            # - If this week's value is smaller, that also does NOT count.
            if thisWeek[i] > lastWeek[i]:
                # The moment we find the first index where this week's sales
                # beat last week's sales, we return it immediately.
                #
                # This is correct because:
                # - We are scanning from index 0 upward.
                # - Therefore, this is the smallest possible valid index.
                return i

        # If the loop finishes, it means we checked every index and never found
        # a day where this week's sales were greater than last week's sales.
        #
        # In that case, the required answer is -1.
        return -1


if __name__ == "__main__":
    # Create an instance of the Solution class so we can call the method.
    solution = Solution()

    # Example 1 from the problem statement:
    # lastWeek = [120, 150, 130, 160]
    # thisWeek = [110, 155, 140, 150]
    #
    # Step-by-step trace:
    # index 0: 110 > 120 ? No
    # index 1: 155 > 150 ? Yes
    # Earliest valid index is 1
    last_week_1: List[int] = [120, 150, 130, 160]
    this_week_1: List[int] = [110, 155, 140, 150]
    result_1: int = solution.earliest_day_beats_last_week(last_week_1, this_week_1)
    print(result_1)  # Expected output: 1

    # Example 2 from the problem statement:
    # lastWeek = [90, 80, 70]
    # thisWeek = [90, 80, 70]
    #
    # Step-by-step trace:
    # index 0: 90 > 90 ? No
    # index 1: 80 > 80 ? No
    # index 2: 70 > 70 ? No
    # No valid index exists, so answer is -1
    last_week_2: List[int] = [90, 80, 70]
    this_week_2: List[int] = [90, 80, 70]
    result_2: int = solution.earliest_day_beats_last_week(last_week_2, this_week_2)
    print(result_2)  # Expected output: -1

    # Additional beginner-friendly test:
    # Here the first day already beats last week.
    last_week_3: List[int] = [50, 60, 70]
    this_week_3: List[int] = [51, 60, 65]
    result_3: int = solution.earliest_day_beats_last_week(last_week_3, this_week_3)
    print(result_3)  # Expected output: 0