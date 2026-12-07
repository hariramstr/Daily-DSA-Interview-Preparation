"""
Title: Minimum Processing Rate for Chunked Report Export

Difficulty: Medium
Topic: Binary Search

Problem Description:
A reporting service must export n data reports in order. The i-th report contains
reports[i] megabytes of data. The exporter works at a fixed integer processing rate
r megabytes per hour. In one hour, it can process up to r megabytes from the current
report only. If a report finishes before the hour ends, the remaining time in that
hour is wasted and the next report cannot start until the next hour. This means each
report takes ceil(reports[i] / r) hours.

You are also given an integer h representing the maximum total number of hours allowed
to finish all exports. Return the minimum integer processing rate r such that all
reports can be exported within h hours. If it is impossible even with arbitrarily
large r, return -1.

This problem is designed to test whether you can recognize a monotonic search space:
if a rate r is sufficient, then any larger rate is also sufficient. Use that property
to search efficiently instead of trying every possible rate.

Constraints:
- 1 <= reports.length <= 100000
- 1 <= reports[i] <= 1000000000
- 1 <= h <= 1000000000
- Reports must be processed in the given order
- The answer must be an integer

Note:
Since each non-empty report needs at least one full hour, if h < reports.length,
the answer is impossible.

Example 1:
Input: reports = [30, 11, 23, 4, 20], h = 6
Output: 23

Explanation:
At rate 23, the required time is:
ceil(30/23) + ceil(11/23) + ceil(23/23) + ceil(4/23) + ceil(20/23)
= 2 + 1 + 1 + 1 + 1 = 6.
Any smaller rate needs more than 6 hours.

Example 2:
Input: reports = [8, 5, 8], h = 2
Output: -1

Explanation:
There are 3 non-empty reports, and each one needs at least 1 hour regardless of rate.
Since h = 2, finishing all exports is impossible.
"""

from typing import List


class Solution:
    def hours_needed(self, reports: List[int], rate: int) -> int:
        """
        Compute the total number of hours needed to process all reports at a given rate.

        Args:
            reports: A list where reports[i] is the size of the i-th report in megabytes.
            rate: The fixed integer processing rate in megabytes per hour.

        Returns:
            The total number of hours required to process all reports.

        Time complexity:
            O(n), where n is the number of reports, because we scan the list once.

        Space complexity:
            O(1), because we use only a constant amount of extra space.
        """
        total_hours: int = 0

        # We process each report independently because the problem states that:
        # - In one hour, we can only work on the current report.
        # - If we finish early, leftover time is wasted.
        #
        # Therefore, the time for one report of size `size` at rate `rate` is:
        # ceil(size / rate)
        #
        # To avoid floating-point math, we use the standard integer formula:
        # ceil(a / b) = (a + b - 1) // b
        for size in reports:
            total_hours += (size + rate - 1) // rate

        return total_hours

    def minProcessingRate(self, reports: List[int], h: int) -> int:
        """
        Find the minimum integer processing rate needed to finish all reports within h hours.

        Args:
            reports: A list where reports[i] is the size of the i-th report in megabytes.
            h: The maximum allowed total number of hours.

        Returns:
            The minimum integer processing rate that allows all reports to finish within h hours.
            Returns -1 if it is impossible.

        Time complexity:
            O(n log m), where:
            - n is the number of reports
            - m is the maximum report size
            We perform binary search over the rate range [1, max(reports)],
            and each check scans all reports.

        Space complexity:
            O(1), because we use only a constant amount of extra space.
        """
        # Step 1: Handle the impossible case immediately.
        #
        # Every report is non-empty according to the constraints (reports[i] >= 1).
        # Even with an extremely large rate, each report still needs at least 1 hour,
        # because we cannot start the next report in the same hour.
        #
        # So the absolute minimum possible total time is exactly len(reports).
        # If h is smaller than that, no rate can ever work.
        n: int = len(reports)
        if h < n:
            return -1

        # Step 2: Set up the binary search boundaries.
        #
        # Lowest possible rate:
        # - At minimum, rate can be 1 MB/hour.
        #
        # Highest necessary rate:
        # - max(reports) is always enough when h >= n, because then each report can
        #   finish in exactly 1 hour or less, which becomes 1 full hour per report.
        # - So total hours would be n, and since we already know h >= n, this upper
        #   bound is guaranteed to be feasible.
        left: int = 1
        right: int = max(reports)

        # We will store the best valid answer found so far.
        answer: int = right

        # Step 3: Binary search on the processing rate.
        #
        # Why binary search works:
        # - If a rate `r` is sufficient, then any larger rate is also sufficient.
        # - If a rate `r` is not sufficient, then any smaller rate is also not sufficient.
        #
        # This is a monotonic property, which is exactly what binary search needs.
        while left <= right:
            # Choose the middle candidate rate.
            mid: int = (left + right) // 2

            # Compute how many hours this candidate rate would require.
            required_hours: int = self.hours_needed(reports, mid)

            # If this rate is fast enough, it is a valid candidate.
            if required_hours <= h:
                # Record it as the current best answer.
                answer = mid

                # But we still want the MINIMUM valid rate,
                # so we continue searching on the left half.
                right = mid - 1
            else:
                # This rate is too slow, so we must search for a larger rate.
                left = mid + 1

        # After binary search finishes, `answer` holds the smallest feasible rate.
        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the problem statement
    reports1: List[int] = [30, 11, 23, 4, 20]
    h1: int = 6
    result1: int = solution.minProcessingRate(reports1, h1)
    print("Example 1:")
    print(f"reports = {reports1}, h = {h1}")
    print(f"Minimum processing rate = {result1}")
    print("Expected = 23")
    print()

    # Example 2 from the problem statement
    reports2: List[int] = [8, 5, 8]
    h2: int = 2
    result2: int = solution.minProcessingRate(reports2, h2)
    print("Example 2:")
    print(f"reports = {reports2}, h = {h2}")
    print(f"Minimum processing rate = {result2}")
    print("Expected = -1")
    print()

    # Additional beginner-friendly test
    reports3: List[int] = [3, 6, 7, 11]
    h3: int = 8
    result3: int = solution.minProcessingRate(reports3, h3)
    print("Additional Test:")
    print(f"reports = {reports3}, h = {h3}")
    print(f"Minimum processing rate = {result3}")