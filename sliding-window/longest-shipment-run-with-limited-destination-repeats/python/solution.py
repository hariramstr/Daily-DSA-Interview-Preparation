"""
Title: Longest Shipment Run With Limited Destination Repeats

Problem Description:
A logistics company records the destination city code for each package in the exact
order packages arrive on a conveyor belt. To avoid overloading any one route planner,
the company wants to process the longest contiguous run of packages such that no
destination city appears more than k times within that run.

Given an array destinations where destinations[i] is the city code of the i-th package,
and an integer k, return the length of the longest contiguous subarray in which every
distinct city code appears at most k times.

A contiguous run means you must choose packages that appear next to each other in the
original order. If a city appears more than k times inside the chosen run, that run is
invalid. Your task is to find the maximum valid length.

This problem is designed for an efficient sliding window solution. A brute-force
approach that checks all subarrays will be too slow for large inputs.

Constraints:
- 1 <= destinations.length <= 200000
- 1 <= destinations[i] <= 1000000000
- 1 <= k <= destinations.length

Example 1:
Input: destinations = [4, 1, 4, 2, 4, 1, 2, 2], k = 2
Output: 5
Explanation: One longest valid run is [1, 4, 2, 4, 1]. In this run, city 1 appears
2 times, city 4 appears 2 times, and city 2 appears 1 time. Any longer window would
cause some city to appear more than 2 times.

Example 2:
Input: destinations = [7, 7, 3, 7, 3, 3, 8], k = 1
Output: 3
Explanation: A valid longest run is [7, 3, 8]. Since k = 1, all city codes in the
chosen run must be distinct. No contiguous run of length 4 satisfies this condition.
"""

from typing import Dict, List


class Solution:
    def max_subarray_length(self, destinations: List[int], k: int) -> int:
        """
        Return the length of the longest contiguous subarray where every distinct
        value appears at most k times.

        Args:
            destinations: List of destination city codes in arrival order.
            k: Maximum allowed frequency for any city code inside the chosen window.

        Returns:
            The maximum length of a valid contiguous subarray.

        Time Complexity:
            O(n), where n is the length of destinations.
            Each element is added to the sliding window once and removed at most once.

        Space Complexity:
            O(m), where m is the number of distinct city codes currently tracked
            in the frequency dictionary. In the worst case, this can be O(n).
        """
        # This dictionary stores how many times each destination city code appears
        # inside the CURRENT sliding window.
        #
        # Example:
        # If the current window is [4, 1, 4, 2], then:
        # counts = {4: 2, 1: 1, 2: 1}
        counts: Dict[int, int] = {}

        # 'left' marks the beginning of the current window.
        # The current window will always be destinations[left:right+1].
        left: int = 0

        # This variable stores the best (largest) valid window length found so far.
        best_length: int = 0

        # We expand the window by moving 'right' from left to right across the array.
        for right, city_code in enumerate(destinations):
            # Step 1: Include the new element at index 'right' into the window.
            # We increase its frequency count because it is now part of the window.
            counts[city_code] = counts.get(city_code, 0) + 1

            # Step 2: If adding this city made its frequency exceed k,
            # then the window is invalid and must be shrunk from the left.
            #
            # Important observation:
            # Only the count of 'city_code' could have become invalid right now,
            # because all other counts were already valid before we added this one.
            #
            # So we keep moving 'left' forward until counts[city_code] <= k again.
            while counts[city_code] > k:
                # The element at the left edge is leaving the window.
                left_city: int = destinations[left]

                # Decrease its count because it is no longer inside the window.
                counts[left_city] -= 1

                # Move the left boundary one step to the right.
                left += 1

            # Step 3: At this point, the window is guaranteed to be valid:
            # no destination appears more than k times.
            #
            # So we compute its length and update the best answer if needed.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        # After processing all positions, best_length is the answer.
        return best_length

    def maxShipmentRunWithLimitedRepeats(self, destinations: List[int], k: int) -> int:
        """
        Wrapper method using a more descriptive problem-specific name.

        Args:
            destinations: List of destination city codes in arrival order.
            k: Maximum allowed frequency for any city code inside the chosen window.

        Returns:
            The maximum length of a valid contiguous subarray.

        Time Complexity:
            O(n), where n is the length of destinations.

        Space Complexity:
            O(m), where m is the number of distinct city codes tracked.
        """
        return self.max_subarray_length(destinations, k)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    destinations_1: List[int] = [4, 1, 4, 2, 4, 1, 2, 2]
    k_1: int = 2
    result_1: int = solution.maxShipmentRunWithLimitedRepeats(destinations_1, k_1)
    print("Example 1 Result:", result_1)  # Expected: 5

    # Example 2
    destinations_2: List[int] = [7, 7, 3, 7, 3, 3, 8]
    k_2: int = 1
    result_2: int = solution.maxShipmentRunWithLimitedRepeats(destinations_2, k_2)
    print("Example 2 Result:", result_2)  # Expected: 3

    # Additional quick checks
    destinations_3: List[int] = [1, 2, 3, 4]
    k_3: int = 1
    result_3: int = solution.maxShipmentRunWithLimitedRepeats(destinations_3, k_3)
    print("Additional Check 1:", result_3)  # Expected: 4

    destinations_4: List[int] = [5, 5, 5, 5]
    k_4: int = 2
    result_4: int = solution.maxShipmentRunWithLimitedRepeats(destinations_4, k_4)
    print("Additional Check 2:", result_4)  # Expected: 2