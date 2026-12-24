"""
Title: Find the First Day With No Sales Drop

Problem Description:
You are given an integer array sales where sales[i] represents the number of items sold on day i.
A day is considered stable if its sales value is greater than or equal to the previous day's sales.
The first day (index 0) has no previous day, so it is never considered as an answer.

Return the index of the first stable day in the array. In other words, find the smallest index i
such that i > 0 and sales[i] >= sales[i - 1]. If no such day exists, return -1.

This problem models a simple monitoring task in which a manager wants to know the earliest day
when sales stop dropping compared with the day before. You only need to scan the array once from
left to right and compare each value with the previous one.

Constraints:
- 1 <= sales.length <= 100000
- 0 <= sales[i] <= 1000000

Example 1:
Input: sales = [12, 9, 7, 7, 5]
Output: 3
Explanation: Sales keep dropping from day 0 to day 2. On day 3, sales[3] = 7 and sales[2] = 7,
so sales do not drop. The first stable day is index 3.

Example 2:
Input: sales = [20, 18, 15, 10]
Output: -1
Explanation: Every day has fewer sales than the previous day, so there is no stable day.
"""

from typing import List


class Solution:
    def first_stable_day(self, sales: List[int]) -> int:
        """
        Find the first index where sales do not decrease compared with the previous day.

        Args:
            sales: A list of integers where sales[i] is the number of items sold on day i.

        Returns:
            The smallest index i such that i > 0 and sales[i] >= sales[i - 1].
            Returns -1 if no such index exists.

        Time complexity:
            O(n), because we scan the list at most once from left to right.

        Space complexity:
            O(1), because we use only a constant amount of extra memory.
        """
        # We start from index 1 because:
        # - Index 0 has no previous day to compare against.
        # - The problem explicitly says day 0 can never be the answer.
        #
        # We will move left to right exactly once.
        # This is the most efficient approach because:
        # - We only need the first valid day.
        # - As soon as we find it, we can return immediately.
        for i in range(1, len(sales)):
            # At each step, compare today's sales with yesterday's sales.
            #
            # A "stable" day means sales did NOT drop, which includes:
            # - sales[i] > sales[i - 1]  -> sales increased
            # - sales[i] == sales[i - 1] -> sales stayed the same
            #
            # So the exact condition is:
            # sales[i] >= sales[i - 1]
            if sales[i] >= sales[i - 1]:
                # The moment we find the first such day, we return its index.
                # This guarantees correctness because we are scanning in order
                # from left to right, so this is the smallest valid index.
                return i

        # If the loop finishes, then every day after day 0 had strictly lower sales
        # than the previous day. That means no stable day exists.
        return -1


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1 from the problem statement:
    # sales = [12, 9, 7, 7, 5]
    #
    # Step-by-step trace:
    # - Day 1: 9 < 12  -> not stable
    # - Day 2: 7 < 9   -> not stable
    # - Day 3: 7 >= 7  -> stable, first such day
    #
    # Expected output: 3
    sales1: List[int] = [12, 9, 7, 7, 5]
    result1: int = solution.first_stable_day(sales1)
    print(f"Input: {sales1}")
    print(f"Output: {result1}")
    print("Expected: 3")
    print()

    # Example 2 from the problem statement:
    # sales = [20, 18, 15, 10]
    #
    # Step-by-step trace:
    # - Day 1: 18 < 20 -> not stable
    # - Day 2: 15 < 18 -> not stable
    # - Day 3: 10 < 15 -> not stable
    #
    # No stable day exists.
    #
    # Expected output: -1
    sales2: List[int] = [20, 18, 15, 10]
    result2: int = solution.first_stable_day(sales2)
    print(f"Input: {sales2}")
    print(f"Output: {result2}")
    print("Expected: -1")
    print()

    # Additional beginner-friendly test:
    # Day 1 already has sales greater than day 0, so answer should be 1.
    sales3: List[int] = [5, 8, 3, 2]
    result3: int = solution.first_stable_day(sales3)
    print(f"Input: {sales3}")
    print(f"Output: {result3}")
    print("Expected: 1")
    print()

    # Additional edge case:
    # Only one day exists, and day 0 cannot be an answer.
    # Therefore the result must be -1.
    sales4: List[int] = [42]
    result4: int = solution.first_stable_day(sales4)
    print(f"Input: {sales4}")
    print(f"Output: {result4}")
    print("Expected: -1")