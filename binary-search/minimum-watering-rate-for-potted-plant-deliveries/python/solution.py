"""
Title: Minimum Watering Rate for Potted Plant Deliveries

Problem Description:
A nursery prepares potted plants for delivery in a fixed order. The i-th plant needs
water[i] milliliters of water before it can be loaded onto the truck. A single watering
machine works at a constant rate of x milliliters per hour, and plants are watered one
at a time in the given order. Watering a plant can be split across hours, but the machine
cannot work on two plants at the same time. For logistics reasons, all plants must be
fully watered within h hours.

Your task is to find the minimum integer watering rate x such that the entire list of
plants can be completed within h hours.

If the machine waters at rate x, then the time needed for a plant requiring water[i]
milliliters is ceil(water[i] / x) hours. The total time is the sum of these values over
all plants.

Return the smallest possible integer x.

Constraints:
- 1 <= water.length <= 100000
- 1 <= water[i] <= 1000000000
- water.length <= h <= 1000000000
- x must be a positive integer

Key Insight:
This is a binary search on the answer problem. If a watering rate x is fast enough to
finish within h hours, then any rate larger than x will also be fast enough. That means
the set of valid rates is monotonic, so we can binary search for the smallest valid rate.
"""

from typing import List


class Solution:
    def hours_needed(self, water: List[int], rate: int, limit: int) -> int:
        """
        Compute the total number of hours needed to water all plants at a given rate.

        For each plant, the required time is ceil(water[i] / rate). We use the integer
        math identity:
            ceil(a / b) = (a + b - 1) // b
        This avoids floating-point operations and is both fast and exact.

        Args:
            water: List of water requirements for each plant.
            rate: Candidate watering rate in milliliters per hour.
            limit: Hour limit used for early stopping when total already exceeds it.

        Returns:
            The total hours needed at the given rate. If the running total exceeds
            the limit, the method returns early with a value greater than limit.

        Time complexity:
            O(n), where n is the number of plants.

        Space complexity:
            O(1), excluding input storage.
        """
        total_hours: int = 0

        # We process each plant independently because the total time is simply the sum
        # of the time required for every plant at the chosen constant rate.
        for amount in water:
            # Compute ceil(amount / rate) using integer arithmetic.
            # Example:
            #   amount = 10, rate = 4
            #   ceil(10 / 4) = 3
            #   (10 + 4 - 1) // 4 = 13 // 4 = 3
            total_hours += (amount + rate - 1) // rate

            # Early exit optimization:
            # If we already exceeded the allowed number of hours, there is no need to
            # continue summing. This can save time on large inputs.
            if total_hours > limit:
                return total_hours

        return total_hours

    def min_watering_rate(self, water: List[int], h: int) -> int:
        """
        Find the minimum integer watering rate that allows all plants to be completed
        within h hours.

        We binary search the answer space:
        - The slowest possible valid rate is 1.
        - The fastest rate we ever need to consider is max(water), because at that rate
          every plant takes at most 1 hour, and since h >= len(water), this is always
          sufficient.

        Binary search logic:
        - If a rate is fast enough, try smaller rates to see if we can minimize it.
        - If a rate is too slow, move to larger rates.

        Args:
            water: List of water requirements for each plant.
            h: Maximum allowed total hours.

        Returns:
            The smallest positive integer watering rate that finishes within h hours.

        Time complexity:
            O(n log m), where:
            - n is the number of plants
            - m is max(water)

        Space complexity:
            O(1), excluding input storage.
        """
        # Lower bound:
        # Rate must be at least 1 because the problem requires a positive integer rate.
        left: int = 1

        # Upper bound:
        # A rate of max(water) guarantees each plant takes at most 1 hour.
        # Since h is at least the number of plants, this upper bound is always feasible.
        right: int = max(water)

        # We will shrink the search interval until left == right.
        # At that point, it will represent the smallest feasible rate.
        while left < right:
            # Middle candidate rate.
            # We use this standard midpoint formula to avoid overflow in languages where
            # integer overflow matters. In Python it is not necessary, but it is still
            # a good habit and very readable.
            mid: int = left + (right - left) // 2

            # Determine how many hours this candidate rate would require.
            needed: int = self.hours_needed(water, mid, h)

            # If the candidate rate finishes within h hours, it is feasible.
            # Because we want the MINIMUM feasible rate, we keep searching on the left
            # side, including mid itself.
            if needed <= h:
                right = mid
            else:
                # Otherwise, the rate is too slow, so we must search strictly to the
                # right of mid.
                left = mid + 1

        # When the loop ends, left == right and points to the smallest feasible rate.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    water1: List[int] = [30, 11, 23, 4, 20]
    h1: int = 6
    result1: int = solution.min_watering_rate(water1, h1)
    print("Example 1:")
    print(f"water = {water1}, h = {h1}")
    print(f"Minimum watering rate = {result1}")
    print("Expected = 23")
    print()

    # Example 2
    water2: List[int] = [5, 8, 10]
    h2: int = 7
    result2: int = solution.min_watering_rate(water2, h2)
    print("Example 2:")
    print(f"water = {water2}, h = {h2}")
    print(f"Minimum watering rate = {result2}")
    print("Expected = 4")
    print()

    # Additional simple test
    water3: List[int] = [1, 1, 1, 1]
    h3: int = 4
    result3: int = solution.min_watering_rate(water3, h3)
    print("Additional Test:")
    print(f"water = {water3}, h = {h3}")
    print(f"Minimum watering rate = {result3}")
    print("Expected = 1")