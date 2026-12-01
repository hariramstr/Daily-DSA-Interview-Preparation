"""
Title: Longest Export Queue With Per-File-Type Cooling Gap

Problem Description:
A cloud backup service emits a stream of file export jobs in the order they were requested.
Each job has a file type represented by an integer in the array jobs, where jobs[i] is the
type of the i-th job. To avoid overheating specialized hardware, the service enforces a
cooling rule inside any contiguous processing batch: for every file type t, any two
occurrences of t kept in the same batch must be at least cool[t] positions apart within
that batch. The distance is measured by index difference inside the original array, so if
the same type appears at positions i and j in the chosen subarray, then j - i must be
greater than or equal to cool[t].

Your task is to return the length of the longest contiguous subarray that can be processed
as one batch without violating any file type's cooling requirement.

You are given:
- an integer array jobs of length n
- an integer array cool of length m, where cool[t] is the required minimum spacing for
  file type t

You may assume every value in jobs is in the range [0, m - 1].

Constraints:
- 1 <= n <= 200000
- 1 <= m <= 200000
- 0 <= jobs[i] < m
- 1 <= cool[t] <= n
- The answer must be computed in O(n) or O(n log m) time.
"""

from typing import List


class Solution:
    def longest_export_queue(self, jobs: List[int], cool: List[int]) -> int:
        """
        Compute the length of the longest contiguous subarray that satisfies
        the per-file-type cooling gap rule.

        The key observation is:
        - When we process jobs from left to right, the only possible new violation
          introduced at position `right` is with the previous occurrence of the same
          file type.
        - If the same type last appeared at index `prev`, then the current window
          can include both `prev` and `right` only if:
              right - prev >= cool[jobs[right]]
        - If that condition is violated, we must move the left boundary to at least
          `prev + 1` so the previous conflicting occurrence is removed from the window.

        This naturally leads to a sliding window solution.

        Args:
            jobs: List of file types in request order.
            cool: cool[t] is the minimum allowed distance between two occurrences
                  of file type t inside the same chosen subarray.

        Returns:
            The maximum valid contiguous batch length.

        Time complexity:
            O(n), where n is len(jobs), because each index is processed once.

        Space complexity:
            O(m), for storing the most recent occurrence of each file type.
        """
        # Number of possible file types.
        #
        # We use this only to size the "last seen" array. Since every jobs[i] is guaranteed
        # to be in [0, len(cool) - 1], an array is faster and simpler than a dictionary.
        m: int = len(cool)

        # last_seen[t] will store the most recent index where file type t appeared.
        #
        # We initialize with -1 to mean "this type has not appeared yet".
        # Example:
        #   if last_seen[5] == -1, then type 5 has not been seen before.
        last_seen: List[int] = [-1] * m

        # `left` is the left boundary of our current valid sliding window.
        #
        # Invariant:
        #   At the start of each iteration for a given `right`, the window jobs[left:right]
        #   (excluding right for the moment) is valid.
        left: int = 0

        # `best` stores the maximum valid window length found so far.
        best: int = 0

        # We expand the window one position at a time by moving `right` from left to right.
        for right, file_type in enumerate(jobs):
            # Retrieve the previous occurrence of this exact file type.
            prev_index: int = last_seen[file_type]

            # If this file type has appeared before, we need to check whether keeping both
            # the previous occurrence and the current occurrence inside the same window
            # would violate the cooling rule.
            if prev_index != -1:
                # The required minimum spacing for this file type.
                required_gap: int = cool[file_type]

                # Actual distance between the previous occurrence and the current one.
                actual_gap: int = right - prev_index

                # The rule says:
                #   any two occurrences must be at least cool[file_type] apart
                # which means:
                #   actual_gap >= required_gap
                #
                # If actual_gap < required_gap, then the current window would become invalid
                # if it still contains prev_index.
                if actual_gap < required_gap:
                    # To restore validity, we must move `left` to one position after the
                    # conflicting previous occurrence.
                    #
                    # Why max(left, prev_index + 1)?
                    # - `left` only moves forward in a sliding window.
                    # - There may have been earlier constraints that already pushed `left`
                    #   further right.
                    # - We must never move `left` backward.
                    left = max(left, prev_index + 1)

            # Update the most recent occurrence of this file type to the current index.
            #
            # This must happen after the conflict check, because the conflict is with the
            # previous occurrence, not with the current one.
            last_seen[file_type] = right

            # The current window [left, right] is now valid.
            current_length: int = right - left + 1

            # Update the best answer if this window is the largest valid one so far.
            if current_length > best:
                best = current_length

        return best

    def longestValidSubarray(self, jobs: List[int], cool: List[int]) -> int:
        """
        Compatibility wrapper using an alternative method name.

        Args:
            jobs: List of file types in request order.
            cool: cool[t] is the minimum allowed distance between two occurrences
                  of file type t inside the same chosen subarray.

        Returns:
            The maximum valid contiguous batch length.

        Time complexity:
            O(n)

        Space complexity:
            O(m)
        """
        return self.longest_export_queue(jobs, cool)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    jobs1: List[int] = [1, 2, 1, 3, 2, 1, 2]
    cool1: List[int] = [1, 3, 2, 1]
    result1: int = solution.longest_export_queue(jobs1, cool1)
    print("Example 1 result:", result1)  # Expected: 4

    # Example 2
    jobs2: List[int] = [0, 1, 0, 1, 0, 1, 2]
    cool2: List[int] = [3, 2, 1]
    result2: int = solution.longest_export_queue(jobs2, cool2)
    print("Example 2 result:", result2)  # Expected: 3

    # Additional quick sanity checks
    jobs3: List[int] = [0, 0, 0, 0]
    cool3: List[int] = [2]
    result3: int = solution.longest_export_queue(jobs3, cool3)
    print("Sanity check 1 result:", result3)  # Expected: 1

    jobs4: List[int] = [0, 1, 2, 3]
    cool4: List[int] = [4, 4, 4, 4]
    result4: int = solution.longest_export_queue(jobs4, cool4)
    print("Sanity check 2 result:", result4)  # Expected: 4