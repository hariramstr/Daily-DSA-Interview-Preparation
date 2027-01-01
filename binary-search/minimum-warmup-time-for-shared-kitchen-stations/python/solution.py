"""
Title: Minimum Warmup Time for Shared Kitchen Stations

Problem Description:
A food delivery company operates several kitchen stations along a straight hallway.
The positions of the stations are given in a sorted integer array `stations`, where
`stations[i]` is the location of the `i`-th station. Before the lunch rush begins,
portable heaters can be placed only at the given integer positions in array `heaters`,
which is also sorted. Every station must be within the warmup range of at least one
heater. If a heater is configured with warmup time `t`, it can warm every station
whose distance from that heater is at most `t`.

Your task is to return the minimum integer warmup time `t` such that all kitchen
stations are covered by the available heaters.

This is a decision-search problem: for a candidate warmup time `t`, determine whether
every station can be covered, then use binary search over the answer space to find
the smallest feasible `t`.

Constraints:
- 1 <= stations.length, heaters.length <= 2 * 10^5
- -10^9 <= stations[i], heaters[i] <= 10^9
- stations is sorted in non-decreasing order
- heaters is sorted in non-decreasing order
- Duplicate positions may appear in either array
- The solution should run in O((n + m) log R) time or better, where R is the search range

Examples:
1) stations = [1, 5, 9], heaters = [2, 8]
   Output: 3

2) stations = [-4, 0, 6, 14], heaters = [-1, 10]
   Output: 4
"""

from typing import List


class Solution:
    def can_cover_all(self, stations: List[int], heaters: List[int], t: int) -> bool:
        """
        Check whether all stations can be covered using warmup time t.

        The idea is to scan both sorted arrays with two pointers:
        - One pointer walks through stations from left to right.
        - One pointer walks through heaters from left to right.
        For each heater, we know it covers the interval [heater - t, heater + t].
        Because both arrays are sorted, once a station is covered, we never need
        to revisit it.

        Args:
            stations: Sorted list of station positions.
            heaters: Sorted list of heater positions.
            t: Candidate warmup time (coverage radius).

        Returns:
            True if every station is covered by at least one heater, otherwise False.

        Time complexity:
            O(n + m), where n = len(stations), m = len(heaters)

        Space complexity:
            O(1)
        """
        # `station_index` points to the first station that has not yet been confirmed covered.
        station_index: int = 0
        station_count: int = len(stations)

        # We process heaters one by one from left to right.
        # Since positions are sorted, each heater covers a continuous interval.
        for heater_pos in heaters:
            # Compute the leftmost and rightmost station positions this heater can cover.
            left_reach: int = heater_pos - t
            right_reach: int = heater_pos + t

            # If there are uncovered stations strictly to the left of this heater's coverage,
            # then those stations can never be covered by this heater or any later heater,
            # because later heaters are even farther to the right.
            # Therefore, coverage fails immediately.
            if station_index < station_count and stations[station_index] < left_reach:
                return False

            # Advance `station_index` while the current station lies inside this heater's
            # coverage interval. Every such station is now covered.
            while station_index < station_count and stations[station_index] <= right_reach:
                station_index += 1

            # If all stations are covered, we can stop early.
            if station_index == station_count:
                return True

        # After using all heaters, coverage succeeds only if every station was covered.
        return station_index == station_count

    def minimum_warmup_time(self, stations: List[int], heaters: List[int]) -> int:
        """
        Find the minimum integer warmup time needed so that all stations are covered.

        We use binary search on the answer:
        - If a candidate time `mid` is enough to cover all stations, then any larger
          time is also enough, so we search the left half.
        - If `mid` is not enough, we must search the right half.

        The search range is from 0 to a safe upper bound based on the farthest possible
        distance between a station and a heater.

        Args:
            stations: Sorted list of station positions.
            heaters: Sorted list of heater positions.

        Returns:
            The minimum integer warmup time required.

        Time complexity:
            O((n + m) log R), where:
            - n = len(stations)
            - m = len(heaters)
            - R is the size of the binary search range

        Space complexity:
            O(1)
        """
        # Lower bound:
        # A warmup time can never be negative, so 0 is the smallest possible answer.
        left: int = 0

        # Upper bound:
        # A safe and simple upper bound is the maximum distance between the extreme
        # station positions and the extreme heater positions.
        #
        # Why this works:
        # - The farthest station from any heater cannot require more than the distance
        #   to one of the extreme heaters.
        # - This gives us a guaranteed feasible upper bound for binary search.
        right: int = max(
            abs(stations[0] - heaters[0]),
            abs(stations[0] - heaters[-1]),
            abs(stations[-1] - heaters[0]),
            abs(stations[-1] - heaters[-1]),
        )

        # Standard binary search for the smallest feasible value.
        while left < right:
            mid: int = (left + right) // 2

            # Decision step:
            # If `mid` can cover all stations, try to find an even smaller valid answer.
            if self.can_cover_all(stations, heaters, mid):
                right = mid
            else:
                # Otherwise, `mid` is too small, so the answer must be larger.
                left = mid + 1

        # At loop end, `left == right` and points to the minimum feasible warmup time.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    stations_1: List[int] = [1, 5, 9]
    heaters_1: List[int] = [2, 8]
    result_1: int = solution.minimum_warmup_time(stations_1, heaters_1)
    print("Example 1:")
    print("stations =", stations_1)
    print("heaters  =", heaters_1)
    print("minimum warmup time =", result_1)
    print()

    # Example 2
    stations_2: List[int] = [-4, 0, 6, 14]
    heaters_2: List[int] = [-1, 10]
    result_2: int = solution.minimum_warmup_time(stations_2, heaters_2)
    print("Example 2:")
    print("stations =", stations_2)
    print("heaters  =", heaters_2)
    print("minimum warmup time =", result_2)
    print()

    # Additional quick checks
    stations_3: List[int] = [1, 2, 3, 4]
    heaters_3: List[int] = [1, 4]
    result_3: int = solution.minimum_warmup_time(stations_3, heaters_3)
    print("Additional Example 3:")
    print("stations =", stations_3)
    print("heaters  =", heaters_3)
    print("minimum warmup time =", result_3)
    print()

    stations_4: List[int] = [5]
    heaters_4: List[int] = [5]
    result_4: int = solution.minimum_warmup_time(stations_4, heaters_4)
    print("Additional Example 4:")
    print("stations =", stations_4)
    print("heaters  =", heaters_4)
    print("minimum warmup time =", result_4)