"""
Title: Pair Couriers for a Tandem Elevator

Problem Description:
A logistics company uses a small service elevator to move couriers and their hand carts
between floors. For safety reasons, exactly two couriers may ride together, and the
combined weight of the two couriers must not exceed a given elevator limit. Each courier
can be used in at most one pair. You are given an array `weights` where `weights[i]` is
the weight of the `i`th courier, and an integer `limit` representing the elevator capacity.

Return the maximum number of valid courier pairs that can be formed.

You may reorder the couriers in any way before pairing them. A pair is valid only if it
contains two different couriers and their total weight is less than or equal to `limit`.
Couriers who cannot be paired are simply left out.

This problem asks for the largest number of disjoint valid pairs, not the list of pairs
themselves. An efficient solution is expected for large inputs.

Constraints:
- 1 <= weights.length <= 2 * 10^5
- 1 <= weights[i] <= 10^9
- 1 <= limit <= 10^9
"""

from typing import List


class Solution:
    def max_valid_pairs(self, weights: List[int], limit: int) -> int:
        """
        Compute the maximum number of disjoint valid pairs whose summed weight
        does not exceed the given limit.

        The method sorts the weights and then uses a two-pointer greedy strategy:
        always try to pair the lightest remaining courier with the heaviest remaining
        courier. If they fit together, that is a valid pair and both are used.
        If they do not fit, the heaviest courier cannot be paired with anyone, so
        we discard that courier and continue.

        Args:
            weights: A list of courier weights.
            limit: The maximum allowed combined weight for a pair.

        Returns:
            The maximum number of valid disjoint pairs.

        Time complexity:
            O(n log n), due to sorting the list.

        Space complexity:
            O(n) in Python in the practical sense because `sorted(...)` creates a new list.
            The two-pointer scan itself uses O(1) extra working space.
        """
        # We sort the weights so that:
        # - the smallest remaining courier is easy to access from the left side
        # - the largest remaining courier is easy to access from the right side
        #
        # This ordering is the key to the greedy strategy.
        #
        # Why sorting helps:
        # If we know the heaviest remaining courier, then the best chance to pair them
        # is with the lightest remaining courier. If even that lightest courier is too
        # heavy to pair with the heaviest one, then nobody else can pair with the heaviest
        # courier either, because everyone else is at least as heavy.
        sorted_weights: List[int] = sorted(weights)

        # `left` points to the lightest courier not yet considered.
        left: int = 0

        # `right` points to the heaviest courier not yet considered.
        right: int = len(sorted_weights) - 1

        # This will count how many valid pairs we successfully form.
        pairs: int = 0

        # We continue while there are at least two different couriers available.
        # That means `left < right`.
        while left < right:
            # Read the current lightest and heaviest available couriers.
            lightest: int = sorted_weights[left]
            heaviest: int = sorted_weights[right]

            # Check whether these two can ride together safely.
            if lightest + heaviest <= limit:
                # They form a valid pair.
                pairs += 1

                # Since both couriers are now used, move both pointers inward.
                left += 1
                right -= 1
            else:
                # If the lightest + heaviest is already too large, then the heaviest
                # courier cannot pair with anyone:
                #
                # - The lightest courier is the smallest possible partner.
                # - Any other courier would be heavier than `lightest`.
                # - Therefore, pairing `heaviest` with anyone else would also exceed `limit`.
                #
                # So the heaviest courier must remain unpaired, and we discard them
                # by moving only the right pointer inward.
                right -= 1

        # After the loop finishes, we have counted the maximum possible number of pairs.
        return pairs


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    weights_1: List[int] = [40, 55, 60, 65, 80]
    limit_1: int = 120
    result_1: int = solution.max_valid_pairs(weights_1, limit_1)
    print("Example 1 Result:", result_1)  # Expected: 2

    # Example 2
    weights_2: List[int] = [30, 30, 45, 70, 75, 90]
    limit_2: int = 105
    result_2: int = solution.max_valid_pairs(weights_2, limit_2)
    print("Example 2 Result:", result_2)  # Expected: 2

    # Additional quick checks
    weights_3: List[int] = [50, 50, 50, 50]
    limit_3: int = 100
    result_3: int = solution.max_valid_pairs(weights_3, limit_3)
    print("Additional Check 1:", result_3)  # Expected: 2

    weights_4: List[int] = [101, 102, 103]
    limit_4: int = 100
    result_4: int = solution.max_valid_pairs(weights_4, limit_4)
    print("Additional Check 2:", result_4)  # Expected: 0

    weights_5: List[int] = [20, 80, 20, 80, 20]
    limit_5: int = 100
    result_5: int = solution.max_valid_pairs(weights_5, limit_5)
    print("Additional Check 3:", result_5)  # Expected: 2