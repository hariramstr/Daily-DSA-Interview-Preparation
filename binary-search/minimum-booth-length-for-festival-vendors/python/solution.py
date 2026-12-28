"""
Title: Minimum Booth Length for Festival Vendors

Problem Description:
A city is organizing a street festival and must place vendors along a straight road.
The road is represented by a sorted array `positions`, where `positions[i]` is the
coordinate of the `i`-th marked spot that can hold exactly one vendor.

The city wants to assign exactly `k` vendors to some of these spots. To keep setup
simple, all chosen vendors must fit inside one contiguous booth zone of fixed length `L`.

In other words, there must exist a segment [x, x + L] that contains at least `k` spots
from `positions`, and the city may place vendors on any `k` of those spots.

Your task is to return the minimum possible booth length `L` that allows placing all
`k` vendors.

This is a search problem on the answer: if a certain length `L` works, then any larger
length also works. We therefore solve it efficiently with binary search on the answer.

Key observation:
- Because `positions` is sorted, if some segment contains at least `k` spots, then there
  exists a group of `k` consecutive spots in the sorted order that fits inside that segment.
- So the minimum possible booth length is the minimum value of:
      positions[i + k - 1] - positions[i]
  over all valid starting indices `i`.
- The problem statement specifically asks for a binary-search style solution, so we use:
  1) Binary search on the answer `L`
  2) A linear feasibility check for each candidate `L`
"""

from typing import List


class Solution:
    def can_place_k_vendors(self, positions: List[int], k: int, length: int) -> bool:
        """
        Check whether there exists a segment of size `length` that contains at least `k` spots.

        Args:
            positions: Sorted list of spot coordinates.
            k: Number of vendors that must fit inside one booth segment.
            length: Candidate booth length to test.

        Returns:
            True if some segment [x, x + length] contains at least `k` positions,
            otherwise False.

        Time complexity:
            O(n), where n is the number of positions.

        Space complexity:
            O(1), ignoring input storage.
        """
        n: int = len(positions)

        # We only need to inspect groups of exactly k consecutive positions.
        # Why is that enough?
        # If some segment contains at least k spots, then among those contained spots,
        # take the leftmost k of them in sorted order. Those k spots are consecutive
        # in the sorted list of contained spots, and their span is no larger than the
        # whole segment length.
        #
        # Therefore, length works if and only if there exists an index i such that:
        # positions[i + k - 1] - positions[i] <= length
        #
        # This turns the feasibility check into a simple linear scan.
        for start_index in range(0, n - k + 1):
            end_index: int = start_index + k - 1

            # Span of these k consecutive spots:
            # leftmost coordinate = positions[start_index]
            # rightmost coordinate = positions[end_index]
            # minimum segment length needed to cover them all is their difference.
            required_length: int = positions[end_index] - positions[start_index]

            # If the required span fits inside the candidate length,
            # then we can place all k vendors in one booth zone of this length.
            if required_length <= length:
                return True

        # If no block of k consecutive spots fits, then this length is too small.
        return False

    def minimum_booth_length(self, positions: List[int], k: int) -> int:
        """
        Compute the minimum booth length needed to cover at least `k` spots.

        Args:
            positions: Sorted list of spot coordinates.
            k: Exact number of vendors to place.

        Returns:
            The minimum integer booth length L such that some segment [x, x + L]
            contains at least k spots.

        Time complexity:
            O(n log R), where:
            - n is the number of positions
            - R is positions[-1] - positions[0], the search range for the answer

        Space complexity:
            O(1), ignoring input storage.
        """
        # Special case:
        # If k == 1, we only need one spot. A segment of length 0 can contain one point.
        # The binary search below would also find 0, but handling this explicitly makes
        # the intent very clear for beginners.
        if k == 1:
            return 0

        # The minimum possible answer cannot be negative, so the lower bound is 0.
        left: int = 0

        # The maximum booth length we would ever need is the distance from the first
        # position to the last position. A segment of that length can cover all spots.
        right: int = positions[-1] - positions[0]

        # Standard binary search on the answer:
        #
        # Invariant:
        # - Any length < answer is impossible
        # - Any length >= answer is possible
        #
        # We shrink [left, right] until both meet at the smallest feasible length.
        while left < right:
            # Midpoint candidate.
            # Using this form avoids overflow in languages with fixed-size integers.
            # In Python overflow is not an issue, but this is still good practice.
            mid: int = left + (right - left) // 2

            # Test whether this candidate length is sufficient.
            if self.can_place_k_vendors(positions, k, mid):
                # If mid works, then the true answer is <= mid.
                # So we keep mid in the search space by moving the right boundary down.
                right = mid
            else:
                # If mid does not work, then every smaller length also does not work
                # because the problem is monotonic.
                # Therefore, the answer must be strictly larger than mid.
                left = mid + 1

        # At loop end, left == right and points to the smallest feasible length.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    positions_1: List[int] = [1, 3, 6, 10, 15]
    k_1: int = 3
    result_1: int = solution.minimum_booth_length(positions_1, k_1)
    print(result_1)  # Expected: 5

    # Example 2
    positions_2: List[int] = [2, 2, 4, 7, 9, 11]
    k_2: int = 4
    result_2: int = solution.minimum_booth_length(positions_2, k_2)
    print(result_2)  # Expected: 5

    # Additional quick checks
    positions_3: List[int] = [5]
    k_3: int = 1
    result_3: int = solution.minimum_booth_length(positions_3, k_3)
    print(result_3)  # Expected: 0

    positions_4: List[int] = [1, 1, 1, 1]
    k_4: int = 3
    result_4: int = solution.minimum_booth_length(positions_4, k_4)
    print(result_4)  # Expected: 0