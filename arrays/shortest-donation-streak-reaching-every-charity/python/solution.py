"""
Title: Shortest Donation Streak Reaching Every Charity

Problem Description:
You are given an array donations where donations[i] is the charity ID that received
the i-th donation in chronological order. A fundraising analyst wants to find the
shortest contiguous streak of donations that includes at least one donation to every
distinct charity that appears anywhere in the full array.

Return the length of the shortest contiguous subarray that contains all distinct
charity IDs present in donations. If the array is empty, return 0.

This problem models a common analytics task: finding the smallest time window that
still preserves complete category coverage. The answer depends on the set of unique
IDs in the entire array, not on a separately provided target list.

For example, if the full donation history contains charity IDs {2, 5, 7}, then a
valid streak must contain at least one 2, one 5, and one 7. The streak may contain
extra donations as well. Your goal is to minimize the streak length.

Constraints:
- 0 <= donations.length <= 200000
- 1 <= donations[i] <= 1000000000
- Charity IDs are integers and are not guaranteed to be sorted
- An O(n) or O(n log n) solution is expected

Example 1:
Input: donations = [5, 2, 5, 7, 2, 7]
Output: 3
Explanation: The distinct charity IDs in the full array are {2, 5, 7}. The shortest
valid streak is [5, 7, 2] from indices 2 to 4, which has length 3.

Example 2:
Input: donations = [4, 4, 4, 4]
Output: 1
Explanation: There is only one distinct charity ID in the full array, so any single
donation already covers all charities.

Your task is to compute the minimum possible length of such a contiguous streak.
"""

from typing import Dict, List


class Solution:
    def shortest_donation_streak(self, donations: List[int]) -> int:
        """
        Compute the length of the shortest contiguous subarray that contains every
        distinct charity ID present in the full donations array.

        Args:
            donations: A list of charity IDs in chronological donation order.

        Returns:
            The minimum length of a contiguous subarray containing all distinct
            charity IDs from the full array. Returns 0 if the input is empty.

        Time complexity:
            O(n), where n is the length of donations. Each element is processed
            at most twice by the sliding window pointers.

        Space complexity:
            O(k), where k is the number of distinct charity IDs in donations.
        """
        # If the input array is empty, there is no donation streak at all.
        # The problem explicitly says to return 0 in this case.
        if not donations:
            return 0

        # First, determine how many distinct charity IDs exist in the ENTIRE array.
        # This is the coverage target for every valid window.
        #
        # Example:
        # donations = [5, 2, 5, 7, 2, 7]
        # distinct IDs = {2, 5, 7}
        # target_distinct_count = 3
        #
        # We use a set because:
        # - It automatically removes duplicates
        # - len(set(...)) gives the number of unique IDs efficiently
        target_distinct_count: int = len(set(donations))

        # This dictionary will store the frequency of each charity ID inside the
        # CURRENT sliding window [left, right].
        #
        # Example:
        # if window is [5, 2, 5], then window_counts = {5: 2, 2: 1}
        window_counts: Dict[int, int] = {}

        # This tracks how many distinct charity IDs are currently represented
        # in the window with frequency >= 1.
        #
        # Important distinction:
        # - target_distinct_count = how many unique IDs we need overall
        # - formed_distinct_count = how many of those are currently present
        formed_distinct_count: int = 0

        # Left boundary of the sliding window.
        left: int = 0

        # Best answer found so far.
        # Start with infinity so any real window length will be smaller.
        min_length: int = float("inf")

        # Expand the window by moving the right pointer from left to right.
        for right, charity_id in enumerate(donations):
            # Add the new rightmost charity ID into the window frequency map.
            window_counts[charity_id] = window_counts.get(charity_id, 0) + 1

            # If this charity ID was not previously in the window, then after adding
            # it, we have increased the number of distinct IDs currently covered.
            #
            # Specifically, if its count becomes exactly 1, it means this is the
            # first occurrence of that ID in the current window.
            if window_counts[charity_id] == 1:
                formed_distinct_count += 1

            # At this point, the window is [left, right].
            # If formed_distinct_count == target_distinct_count, then the current
            # window contains at least one of every distinct charity ID in the
            # entire array, so it is a VALID window.
            #
            # Once a window is valid, we try to shrink it from the left as much as
            # possible while keeping it valid. This is the key idea of the sliding
            # window technique for minimum-size coverage problems.
            while formed_distinct_count == target_distinct_count:
                # Compute current valid window length.
                current_length: int = right - left + 1

                # Update the best answer if this valid window is smaller.
                if current_length < min_length:
                    min_length = current_length

                # We now try to remove donations[left] from the window to see if
                # we can make the window even smaller and still keep all required IDs.
                left_charity_id: int = donations[left]
                window_counts[left_charity_id] -= 1

                # If the count drops to 0, that charity ID is no longer present in
                # the window at all. That means the window stops being valid after
                # we move left forward, because we are missing one required charity.
                if window_counts[left_charity_id] == 0:
                    formed_distinct_count -= 1

                # Move the left boundary rightward to shrink the window.
                left += 1

        # Since the array is non-empty, there is always at least one valid window:
        # the entire array itself contains all distinct IDs by definition.
        # Therefore min_length will always be updated from infinity.
        return min_length

    def solve(self, donations: List[int]) -> int:
        """
        Wrapper method that calls the main algorithm.

        Args:
            donations: A list of charity IDs in chronological donation order.

        Returns:
            The length of the shortest valid donation streak.

        Time complexity:
            O(n), where n is the length of donations.

        Space complexity:
            O(k), where k is the number of distinct charity IDs.
        """
        return self.shortest_donation_streak(donations)


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the problem statement:
    # donations = [5, 2, 5, 7, 2, 7]
    # Distinct IDs are {2, 5, 7}
    # Shortest valid streak length is 3, for example [5, 7, 2]
    donations_1: List[int] = [5, 2, 5, 7, 2, 7]
    result_1: int = solution.solve(donations_1)
    print(f"Input: {donations_1}")
    print(f"Output: {result_1}")
    print("Expected: 3")
    print()

    # Example 2 from the problem statement:
    # donations = [4, 4, 4, 4]
    # Only one distinct ID exists, so any single element works
    donations_2: List[int] = [4, 4, 4, 4]
    result_2: int = solution.solve(donations_2)
    print(f"Input: {donations_2}")
    print(f"Output: {result_2}")
    print("Expected: 1")
    print()

    # Additional edge case:
    # Empty input should return 0
    donations_3: List[int] = []
    result_3: int = solution.solve(donations_3)
    print(f"Input: {donations_3}")
    print(f"Output: {result_3}")
    print("Expected: 0")