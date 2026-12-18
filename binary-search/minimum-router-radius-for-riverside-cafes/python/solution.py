"""
Title: Minimum Router Radius for Riverside Cafes

Problem Description:
A city has opened a line of cafes along a riverside walkway. The walkway is modeled
as a 1-dimensional number line. You are given an integer array cafes, where
cafes[i] is the position of the i-th cafe, and an integer array routers, where
routers[j] is the position of a Wi-Fi router already installed somewhere on the
same line. A router with signal radius r covers every cafe whose distance from
that router is at most r.

Your task is to return the minimum integer radius r such that every cafe is
covered by at least one router.

The arrays are not guaranteed to be sorted. Positions may be negative, and
multiple cafes or routers may share the same position. You should design an
algorithm that is efficient for large inputs. A brute-force comparison of every
cafe with every router will be too slow.

A common approach is to sort the router positions and, for each cafe, use binary
search to find the closest router on the left or right. The answer is the maximum
of these nearest-router distances across all cafes.

Constraints:
- 1 <= cafes.length, routers.length <= 2 * 10^5
- -10^9 <= cafes[i], routers[j] <= 10^9
- The answer fits in a 32-bit signed integer

Example 1:
Input: cafes = [1, 5, 9], routers = [2, 8]
Output: 3
Explanation: Cafe 1 is 1 unit from router 2, cafe 5 is 3 units from the nearest
router (2 or 8), and cafe 9 is 1 unit from router 8. The smallest radius that
covers all cafes is 3.

Example 2:
Input: cafes = [-4, 0, 7, 15], routers = [-2, 10]
Output: 5
Explanation: Distances to the nearest router are 2, 2, 3, and 5 respectively.
Therefore, the minimum required radius is 5.
"""

from bisect import bisect_left
from typing import List


class Solution:
    def _nearest_router_distance(self, cafe_position: int, sorted_routers: List[int]) -> int:
        """
        Compute the distance from one cafe to its nearest router.

        Args:
            cafe_position: The position of the current cafe on the number line.
            sorted_routers: Router positions sorted in non-decreasing order.

        Returns:
            The minimum absolute distance from the cafe to any router.

        Time complexity:
            O(log m), where m is the number of routers, due to binary search.

        Space complexity:
            O(1), ignoring the input storage.
        """
        # We use bisect_left to find the insertion point where cafe_position would be
        # placed in the sorted router list while preserving sorted order.
        #
        # This index is extremely useful because:
        # - The router at index `idx` (if it exists) is the first router that is
        #   greater than or equal to the cafe position. This is the nearest candidate
        #   on the right side.
        # - The router at index `idx - 1` (if it exists) is the router immediately
        #   before that insertion point. This is the nearest candidate on the left side.
        #
        # In a sorted list, the closest value to a target must be one of these two
        # neighbors around the insertion point. We do not need to check any other
        # routers, which is why this approach is efficient.
        idx: int = bisect_left(sorted_routers, cafe_position)

        # Start with a very large number so that any real distance we compute will
        # be smaller. We will minimize this value using the left and right candidates.
        nearest_distance: int = float("inf")

        # Check the router on the left side, if such a router exists.
        # This happens when idx > 0.
        if idx > 0:
            left_router_position: int = sorted_routers[idx - 1]
            left_distance: int = abs(cafe_position - left_router_position)
            nearest_distance = min(nearest_distance, left_distance)

        # Check the router on the right side, if such a router exists.
        # This happens when idx < len(sorted_routers).
        if idx < len(sorted_routers):
            right_router_position: int = sorted_routers[idx]
            right_distance: int = abs(right_router_position - cafe_position)
            nearest_distance = min(nearest_distance, right_distance)

        return nearest_distance

    def find_radius(self, cafes: List[int], routers: List[int]) -> int:
        """
        Return the minimum integer radius needed so every cafe is covered by at least one router.

        Args:
            cafes: Positions of cafes on the number line.
            routers: Positions of routers on the number line.

        Returns:
            The minimum radius required to cover all cafes.

        Time complexity:
            O(m log m + n log m), where:
            - n is the number of cafes
            - m is the number of routers
            We sort the routers once, then binary search for each cafe.

        Space complexity:
            O(m) in the worst case for Python's sorting internals / sorted copy.
        """
        # Step 1: Sort the router positions.
        #
        # Why do we sort only routers?
        # The binary-search strategy requires a sorted list to quickly locate the
        # nearest router to any cafe.
        #
        # We do not need to sort cafes for correctness because each cafe can be
        # processed independently. Sorting cafes could also work, but it is not
        # necessary for this binary-search solution.
        sorted_routers: List[int] = sorted(routers)

        # Step 2: Track the largest nearest-router distance seen so far.
        #
        # Why the maximum?
        # Suppose each cafe has some distance to its nearest router:
        #   d1, d2, d3, ...
        # A radius r covers all cafes if and only if r is at least every one of
        # those distances. Therefore, the smallest valid radius is exactly:
        #   max(d1, d2, d3, ...)
        #
        # So we compute the nearest-router distance for each cafe and keep the maximum.
        required_radius: int = 0

        # Step 3: Process each cafe one by one.
        for cafe_position in cafes:
            # For the current cafe, find the distance to the nearest router using
            # binary search on the sorted router list.
            nearest_distance: int = self._nearest_router_distance(cafe_position, sorted_routers)

            # Update the answer if this cafe needs a larger radius than any cafe
            # we have seen before.
            required_radius = max(required_radius, nearest_distance)

        # Step 4: After all cafes are processed, required_radius is the minimum
        # radius that covers every cafe.
        return required_radius


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    cafes1: List[int] = [1, 5, 9]
    routers1: List[int] = [2, 8]
    result1: int = solution.find_radius(cafes1, routers1)
    print("Example 1 Result:", result1)  # Expected: 3

    # Example 2
    cafes2: List[int] = [-4, 0, 7, 15]
    routers2: List[int] = [-2, 10]
    result2: int = solution.find_radius(cafes2, routers2)
    print("Example 2 Result:", result2)  # Expected: 5

    # Additional quick checks
    cafes3: List[int] = [0]
    routers3: List[int] = [0]
    result3: int = solution.find_radius(cafes3, routers3)
    print("Additional Check 1:", result3)  # Expected: 0

    cafes4: List[int] = [1, 2, 3, 4]
    routers4: List[int] = [1, 4]
    result4: int = solution.find_radius(cafes4, routers4)
    print("Additional Check 2:", result4)  # Expected: 1