"""
Title: Find Product Price for a Receipt Query

Problem Description:
You are given a sorted list of product prices from a store catalog and several customer
receipt queries. For each query amount, return the index of the product whose price is
exactly equal to that amount. If no product has that exact price, return -1.

The prices array is sorted in non-decreasing order, and duplicate prices may exist.
If the queried price appears multiple times, you may return any valid index where that
price occurs.

Your task is to implement an efficient solution using binary search rather than scanning
the array linearly. This is a common interview scenario where the input is already sorted,
so the expected time for each lookup is O(log n).

Write a function that takes the sorted array of prices and a list of query amounts, and
returns an array of answers where each answer is the index of the matching price or -1
if it does not exist.

Constraints:
- 1 <= prices.length <= 100000
- 1 <= queries.length <= 100000
- 0 <= prices[i], queries[i] <= 1000000000
- prices is sorted in non-decreasing order

Example 1:
Input: prices = [5, 12, 18, 21, 30], queries = [18, 7, 30]
Output: [2, -1, 4]

Example 2:
Input: prices = [3, 3, 8, 10, 14], queries = [3, 14, 9]
Output: [0, 4, -1]
Explanation: Price 3 appears more than once, so any valid index such as 0 or 1 is acceptable.
"""

from typing import List


class Solution:
    def binary_search(self, prices: List[int], target: int) -> int:
        """
        Search for a target price inside a sorted list using binary search.

        Args:
            prices: A sorted list of product prices in non-decreasing order.
            target: The price value we want to find.

        Returns:
            The index of any occurrence of target in prices if it exists; otherwise -1.

        Time complexity:
            O(log n), where n is the length of prices.

        Space complexity:
            O(1), because only a constant amount of extra memory is used.
        """
        # We maintain two pointers:
        # - left: the beginning of the current search range
        # - right: the end of the current search range
        #
        # Because the array is sorted, we can repeatedly cut the search range in half.
        # This is much faster than checking every element one by one.
        left: int = 0
        right: int = len(prices) - 1

        # Continue searching while there is still a valid range to inspect.
        # If left becomes greater than right, it means the target is not present.
        while left <= right:
            # Compute the middle index of the current range.
            # Using this midpoint lets us decide which half can be discarded.
            mid: int = left + (right - left) // 2

            # Read the value at the midpoint once so the code is easier to understand.
            mid_value: int = prices[mid]

            # If the midpoint value matches the target, we have found a valid answer.
            # Since duplicates are allowed and any valid index is acceptable,
            # we can return immediately without searching for the first or last occurrence.
            if mid_value == target:
                return mid

            # If the midpoint value is smaller than the target,
            # then the target can only be in the right half.
            # Why? Because the array is sorted, so everything to the left of mid
            # is less than or equal to mid_value and therefore also too small.
            if mid_value < target:
                left = mid + 1
            else:
                # Otherwise, the midpoint value is greater than the target.
                # That means the target, if it exists, must be in the left half.
                # So we move the right boundary to just before mid.
                right = mid - 1

        # If the loop ends, every possible location has been ruled out.
        # Therefore, the target does not exist in the array.
        return -1

    def find_product_price_indices(self, prices: List[int], queries: List[int]) -> List[int]:
        """
        Return the index of each queried price in the sorted prices list.

        Args:
            prices: A sorted list of product prices.
            queries: A list of receipt query amounts to search for.

        Returns:
            A list where each element is the index of the queried price in prices,
            or -1 if that price does not exist.

        Time complexity:
            O(q log n), where n is the length of prices and q is the length of queries.

        Space complexity:
            O(q) for the output list, not counting the input arrays.
        """
        # This list will store the answer for each query in the same order
        # that the queries were given.
        results: List[int] = []

        # Process each query independently.
        # For every query amount, we perform a binary search on the sorted prices array.
        for query in queries:
            # Find the index of the current query value.
            # The helper method returns:
            # - a valid index if found
            # - -1 if not found
            index: int = self.binary_search(prices, query)

            # Append the result so that the final output aligns with the input query order.
            results.append(index)

        # After all queries have been processed, return the completed answer list.
        return results


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the problem statement
    prices1: List[int] = [5, 12, 18, 21, 30]
    queries1: List[int] = [18, 7, 30]
    result1: List[int] = solution.find_product_price_indices(prices1, queries1)
    print("Example 1:")
    print("Prices:", prices1)
    print("Queries:", queries1)
    print("Output:", result1)
    # Expected: [2, -1, 4]

    # Example 2 from the problem statement
    prices2: List[int] = [3, 3, 8, 10, 14]
    queries2: List[int] = [3, 14, 9]
    result2: List[int] = solution.find_product_price_indices(prices2, queries2)
    print("\nExample 2:")
    print("Prices:", prices2)
    print("Queries:", queries2)
    print("Output:", result2)
    # Expected: [0, 4, -1] or [1, 4, -1] for the first query because duplicates are allowed

    # Additional small demonstration
    prices3: List[int] = [1, 4, 4, 6, 9, 15]
    queries3: List[int] = [4, 2, 15, 1, 10]
    result3: List[int] = solution.find_product_price_indices(prices3, queries3)
    print("\nAdditional Demo:")
    print("Prices:", prices3)
    print("Queries:", queries3)
    print("Output:", result3)