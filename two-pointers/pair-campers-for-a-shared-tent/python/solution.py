"""
Title: Pair Campers for a Shared Tent

Problem Description:
A campsite organizer has a list of camper gear weights. Each tent can hold at most
two campers, and the combined gear weight of the two campers assigned to the same
tent cannot exceed a given limit. Every camper must be assigned to exactly one tent,
either alone or paired with one other camper.

Given an integer array weights where weights[i] is the gear weight of the i-th camper,
and an integer limit representing the maximum total gear weight allowed in one tent,
return the minimum number of tents needed to accommodate all campers.

You should design an efficient solution. A common interview-friendly approach is to
sort the weights and use two pointers: one pointer for the lightest remaining camper
and one for the heaviest remaining camper. If the lightest and heaviest campers can
share a tent without exceeding the limit, place them together. Otherwise, the heaviest
camper must take a tent alone.

Constraints:
- 1 <= weights.length <= 50000
- 1 <= weights[i] <= limit <= 100000
- At most two campers can be placed in one tent

Example 1:
Input: weights = [3, 2, 2, 1], limit = 3
Output: 3
Explanation: One optimal arrangement is [1,2], [2], [3]. So 3 tents are enough.

Example 2:
Input: weights = [1, 2, 4, 3], limit = 4
Output: 3
Explanation: One optimal arrangement is [1,3], [2], [4]. Using only 2 tents is
impossible because the camper with weight 4 cannot share with anyone.
"""

from typing import List


class Solution:
    def numRescueBoats(self, weights: List[int], limit: int) -> int:
        """
        Compute the minimum number of tents needed to accommodate all campers.

        The strategy is:
        1. Sort the camper weights.
        2. Use two pointers:
           - left points to the lightest remaining camper
           - right points to the heaviest remaining camper
        3. Always place the heaviest remaining camper into a tent.
           - If the lightest remaining camper can share with that heaviest camper
             without exceeding the limit, pair them together.
           - Otherwise, the heaviest camper goes alone.

        Args:
            weights: A list of camper gear weights.
            limit: The maximum total gear weight allowed in one tent.

        Returns:
            The minimum number of tents required.

        Time complexity:
            O(n log n), because sorting dominates the runtime.

        Space complexity:
            O(1) extra space beyond the sort operation if sorting in place is allowed.
            In Python, the internal sorting implementation may use additional memory.
        """
        # First, sort the list of weights in non-decreasing order.
        #
        # Why do we sort?
        # Sorting lets us efficiently compare the lightest and heaviest remaining
        # campers. This is the key idea behind the two-pointer technique.
        #
        # After sorting:
        # - The smallest weight is at the beginning.
        # - The largest weight is at the end.
        #
        # This arrangement makes it easy to decide whether the heaviest camper can
        # share a tent with the lightest camper.
        weights.sort()

        # Initialize two pointers:
        #
        # left:
        #   Points to the lightest camper not yet assigned to a tent.
        #
        # right:
        #   Points to the heaviest camper not yet assigned to a tent.
        left: int = 0
        right: int = len(weights) - 1

        # This variable counts how many tents we have used so far.
        tents: int = 0

        # Continue until all campers have been assigned.
        #
        # The condition left <= right means:
        # - If left < right, there are at least two campers remaining.
        # - If left == right, exactly one camper remains, and they need one final tent.
        while left <= right:
            # We are definitely going to use one tent for the heaviest remaining camper.
            #
            # Why is this always safe?
            # Because the heaviest camper must be placed somewhere, and we are trying
            # to see whether they can share with the lightest remaining camper.
            #
            # If they cannot share with the lightest camper, then they cannot share
            # with anyone else either, because everyone else is heavier than or equal
            # to the lightest camper.
            tents += 1

            # Check whether the lightest and heaviest remaining campers can share.
            #
            # If their combined weight is within the limit, pairing them is optimal.
            # This is because:
            # - We successfully place the heaviest camper.
            # - We also place the lightest camper at the same time.
            # - This leaves the middle weights for future decisions.
            if weights[left] + weights[right] <= limit:
                # They can share one tent.
                #
                # So we move the left pointer forward because the lightest camper
                # has now been assigned.
                left += 1

            # Whether paired or alone, the heaviest camper at index right has now
            # been assigned to a tent, so move the right pointer backward.
            right -= 1

        # After the loop ends, every camper has been assigned to a tent.
        # The variable tents now holds the minimum number of tents needed.
        return tents


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1 from the problem description.
    weights1: List[int] = [3, 2, 2, 1]
    limit1: int = 3
    result1: int = solution.numRescueBoats(weights1, limit1)
    print("Example 1:")
    print(f"weights = {weights1}, limit = {limit1}")
    print(f"Minimum tents needed = {result1}")
    print("Expected = 3")
    print()

    # Example 2 from the problem description.
    weights2: List[int] = [1, 2, 4, 3]
    limit2: int = 4
    result2: int = solution.numRescueBoats(weights2, limit2)
    print("Example 2:")
    print(f"weights = {weights2}, limit = {limit2}")
    print(f"Minimum tents needed = {result2}")
    print("Expected = 3")
    print()

    # Additional beginner-friendly test cases.
    weights3: List[int] = [2]
    limit3: int = 3
    result3: int = solution.numRescueBoats(weights3, limit3)
    print("Additional Test 1:")
    print(f"weights = {weights3}, limit = {limit3}")
    print(f"Minimum tents needed = {result3}")
    print("Expected = 1")
    print()

    weights4: List[int] = [1, 1, 1, 1]
    limit4: int = 2
    result4: int = solution.numRescueBoats(weights4, limit4)
    print("Additional Test 2:")
    print(f"weights = {weights4}, limit = {limit4}")
    print(f"Minimum tents needed = {result4}")
    print("Expected = 2")