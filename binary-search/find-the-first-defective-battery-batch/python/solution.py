"""
Title: Find the First Defective Battery Batch

Problem Description:
A battery factory runs quality checks on production batches in chronological order
from batch 1 to batch n. Once a defective batch appears, every batch produced after
it is also considered defective because the same machine calibration issue remains
unfixed. You are given an integer n and access to an API function
isDefective(batchNumber) that returns true if the given batch is defective and false
otherwise.

Your task is to find the smallest batch number that is defective. If no batch is
defective, return -1.

The batches are numbered from 1 to n, and the defect status is monotonic: there
exists some position p such that all batches before p are not defective, and all
batches from p onward are defective. This makes the problem a natural fit for
binary search.

Constraints:
- 1 <= n <= 10^9
- isDefective(batchNumber) is monotonic over the range [1, n]
- Time complexity target: O(log n)
- Extra space: O(1)

Example 1:
Input: n = 8, firstDefective = 5
Output: 5

Example 2:
Input: n = 6, firstDefective = none
Output: -1
"""

from typing import Optional


class DefectiveBatchAPI:
    """
    Simple helper class that simulates the external isDefective API.

    In many interview problems, the API is provided by the platform and you only
    implement the search logic. For this runnable example, we simulate that API
    so the program can be executed end-to-end.
    """

    def __init__(self, first_defective: Optional[int]) -> None:
        """
        Initialize the simulated API.

        Args:
            first_defective: The first defective batch number, or None if no batch
                is defective.

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.first_defective = first_defective

    def isDefective(self, batch_number: int) -> bool:
        """
        Return whether the given batch is defective.

        Args:
            batch_number: The batch number to check.

        Returns:
            True if the batch is defective, otherwise False.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        if self.first_defective is None:
            return False
        return batch_number >= self.first_defective


class Solution:
    def __init__(self, api: DefectiveBatchAPI) -> None:
        """
        Store the API object used to query whether a batch is defective.

        Args:
            api: An object that provides the isDefective(batch_number) method.

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.api = api

    def first_defective_batch(self, n: int) -> int:
        """
        Find the smallest defective batch number using binary search.

        This method searches the range [1, n] for the first batch where
        isDefective(batch) becomes True. If no such batch exists, it returns -1.

        Args:
            n: Total number of batches, numbered from 1 to n.

        Returns:
            The first defective batch number, or -1 if no batch is defective.

        Time complexity:
            O(log n)

        Space complexity:
            O(1)
        """
        # We will search over the full valid batch range from 1 through n.
        # Because the defect status is monotonic:
        # - False, False, False, ..., False, True, True, True
        # there is a "boundary" where the answer begins.
        #
        # Binary search is ideal for finding such a boundary efficiently.

        left: int = 1
        right: int = n

        # This variable will store the best candidate answer found so far.
        # We start with -1 to mean "no defective batch has been found yet".
        answer: int = -1

        # Continue searching while the current search interval is valid.
        # At every step, we cut the search space roughly in half.
        while left <= right:
            # Compute the middle batch safely.
            # In Python, integer overflow is not a concern, but this form is
            # still the standard and very readable binary search pattern.
            mid: int = left + (right - left) // 2

            # Ask the API whether this middle batch is defective.
            if self.api.isDefective(mid):
                # If mid is defective, then mid could be the first defective batch,
                # but there might be an earlier defective batch on the left side.
                #
                # So:
                # 1. Record mid as a current valid answer candidate.
                # 2. Continue searching the left half to find a smaller defective batch.
                answer = mid
                right = mid - 1
            else:
                # If mid is NOT defective, then the first defective batch cannot be
                # at mid or anywhere to the left of mid, because all those batches
                # must also be non-defective due to monotonicity.
                #
                # Therefore, we discard the left half including mid and search only
                # the right half.
                left = mid + 1

        # If we found at least one defective batch, answer holds the smallest one.
        # Otherwise, answer remains -1, which correctly indicates that no defective
        # batch exists in the range [1, n].
        return answer


if __name__ == "__main__":
    # Example 1:
    # n = 8, firstDefective = 5
    # Expected output: 5
    #
    # Quick trace:
    # - Search [1, 8], mid = 4 -> not defective
    # - Search [5, 8], mid = 6 -> defective, answer = 6
    # - Search [5, 5], mid = 5 -> defective, answer = 5
    # - Done, result = 5
    api_example_1 = DefectiveBatchAPI(first_defective=5)
    solution_example_1 = Solution(api_example_1)
    result_1 = solution_example_1.first_defective_batch(8)
    print("Example 1 Result:", result_1)

    # Example 2:
    # n = 6, firstDefective = None
    # Expected output: -1
    #
    # Quick trace:
    # - Search [1, 6], mid = 3 -> not defective
    # - Search [4, 6], mid = 5 -> not defective
    # - Search [6, 6], mid = 6 -> not defective
    # - Done, no defective batch found, result = -1
    api_example_2 = DefectiveBatchAPI(first_defective=None)
    solution_example_2 = Solution(api_example_2)
    result_2 = solution_example_2.first_defective_batch(6)
    print("Example 2 Result:", result_2)

    # Additional beginner-friendly checks:
    # Case: first batch is defective
    api_example_3 = DefectiveBatchAPI(first_defective=1)
    solution_example_3 = Solution(api_example_3)
    result_3 = solution_example_3.first_defective_batch(10)
    print("Additional Example 3 Result:", result_3)

    # Case: last batch is the first defective
    api_example_4 = DefectiveBatchAPI(first_defective=10)
    solution_example_4 = Solution(api_example_4)
    result_4 = solution_example_4.first_defective_batch(10)
    print("Additional Example 4 Result:", result_4)