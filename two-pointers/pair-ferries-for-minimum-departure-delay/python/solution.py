"""
Title: Pair Ferries for Minimum Departure Delay

Problem Description:
A port authority runs a shuttle system where each ferry can carry at most two cargo trucks.
You are given an array arrivalTimes where arrivalTimes[i] is the minute when the i-th truck
reaches the dock, and an integer maxWait.

A ferry may depart with either one truck or two trucks, but if two trucks share the same
ferry, the difference between their arrival times must be at most maxWait. Each truck can be
assigned to at most one ferry.

Your task is to compute the minimum number of ferries needed to transport all trucks.

A truck may leave alone even if it could have been paired, but the goal is to minimize the
total number of ferries. The trucks do not need to be processed in the given order; you may
reorder them when planning departures.

This problem is intended to be solved efficiently using sorting and a two-pointer strategy.
After sorting the arrival times, a good solution should decide whether the earliest remaining
truck can share a ferry with the latest remaining truck that still satisfies the waiting
constraint.

Constraints:
- 1 <= arrivalTimes.length <= 100000
- 0 <= arrivalTimes[i] <= 10^9
- 0 <= maxWait <= 10^9

Example 1:
Input: arrivalTimes = [4, 1, 7, 3, 6], maxWait = 2
Output: 3

Example 2:
Input: arrivalTimes = [2, 10, 11, 20], maxWait = 1
Output: 3
"""

from typing import List


class Solution:
    def min_ferries(self, arrivalTimes: List[int], maxWait: int) -> int:
        """
        Compute the minimum number of ferries needed to transport all trucks.

        The strategy is:
        1. Sort the arrival times.
        2. Use two pointers to try to pair trucks greedily.
        3. If two adjacent trucks in sorted order can share a ferry, pair them.
           Otherwise, the earlier truck must go alone.

        This greedy idea is optimal because after sorting, if the earliest remaining truck
        cannot pair with the next earliest truck, then it cannot pair with any later truck
        either (later trucks only increase the time difference). If it can pair with the
        next earliest truck, pairing them immediately is safe and helps maximize the number
        of pairs, which minimizes the number of ferries.

        Args:
            arrivalTimes: List of truck arrival times.
            maxWait: Maximum allowed difference between two trucks sharing one ferry.

        Returns:
            The minimum number of ferries required.

        Time complexity:
            O(n log n), due to sorting.

        Space complexity:
            O(n) in Python because sorted() creates a new list.
        """
        # First, sort all arrival times so that trucks are considered in chronological order.
        # This is the key preprocessing step that makes a greedy two-pointer approach possible.
        #
        # Why sorting helps:
        # - Once sorted, trucks that are close in time appear next to each other.
        # - If a truck cannot pair with the next truck, it cannot pair with any later truck.
        # - Therefore, local greedy decisions become globally correct.
        sorted_times: List[int] = sorted(arrivalTimes)

        # This variable counts how many ferries we will need in total.
        ferries_needed: int = 0

        # We use a single index as a forward-moving pointer through the sorted list.
        # At each step, we decide whether the current truck:
        # - shares a ferry with the next truck, or
        # - leaves alone.
        index: int = 0
        n: int = len(sorted_times)

        # Process trucks until every truck has been assigned to a ferry.
        while index < n:
            # Check whether there is a "next" truck available to potentially pair with
            # the current truck.
            if index + 1 < n:
                # Compute the difference between the current truck and the next truck.
                # Since the list is sorted, this is the smallest possible difference
                # involving the current truck and any unassigned later truck.
                time_difference: int = sorted_times[index + 1] - sorted_times[index]

                # If the difference is within the allowed waiting limit, these two trucks
                # can share one ferry.
                if time_difference <= maxWait:
                    # We use one ferry for this pair.
                    ferries_needed += 1

                    # Move forward by 2 because both trucks are now assigned.
                    index += 2
                    continue

            # If we reach here, one of two things happened:
            # 1. There was no next truck (the current truck is the last one), or
            # 2. The next truck was too far away in time to pair.
            #
            # In either case, the current truck must take a ferry alone.
            ferries_needed += 1

            # Move forward by 1 because only the current truck was assigned.
            index += 1

        return ferries_needed

    def numRescueBoats(self, arrivalTimes: List[int], maxWait: int) -> int:
        """
        Compatibility wrapper method.

        This method simply calls the main algorithm method. It is included so the class
        can still feel familiar to readers who have seen similar pairing problems under
        different method names.

        Args:
            arrivalTimes: List of truck arrival times.
            maxWait: Maximum allowed difference between two trucks sharing one ferry.

        Returns:
            The minimum number of ferries required.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        return self.min_ferries(arrivalTimes, maxWait)


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the problem statement:
    # Sorted: [1, 3, 4, 6, 7]
    # Pair (1, 3), pair (4, 6), 7 alone => 3 ferries
    arrival_times_1: List[int] = [4, 1, 7, 3, 6]
    max_wait_1: int = 2
    result_1: int = solution.min_ferries(arrival_times_1, max_wait_1)
    print("Example 1 Result:", result_1)  # Expected: 3

    # Example 2 from the problem statement:
    # Sorted: [2, 10, 11, 20]
    # 2 alone, pair (10, 11), 20 alone => 3 ferries
    arrival_times_2: List[int] = [2, 10, 11, 20]
    max_wait_2: int = 1
    result_2: int = solution.min_ferries(arrival_times_2, max_wait_2)
    print("Example 2 Result:", result_2)  # Expected: 3

    # Additional small checks for beginners:
    arrival_times_3: List[int] = [5]
    max_wait_3: int = 10
    result_3: int = solution.min_ferries(arrival_times_3, max_wait_3)
    print("Single Truck Result:", result_3)  # Expected: 1

    arrival_times_4: List[int] = [1, 2, 3, 4]
    max_wait_4: int = 0
    result_4: int = solution.min_ferries(arrival_times_4, max_wait_4)
    print("No Pairing Allowed Result:", result_4)  # Expected: 4

    arrival_times_5: List[int] = [1, 2, 2, 3]
    max_wait_5: int = 1
    result_5: int = solution.min_ferries(arrival_times_5, max_wait_5)
    print("Additional Test Result:", result_5)  # Expected: 2