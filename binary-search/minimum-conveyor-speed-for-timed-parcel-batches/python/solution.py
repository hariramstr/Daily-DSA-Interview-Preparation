"""
Title: Minimum Conveyor Speed for Timed Parcel Batches

Problem Description:
A warehouse uses a single conveyor to process parcel batches in a fixed order.
The i-th batch contains parcels[i] items and must be fully processed no later
than deadlines[i] minutes from the start of the shift.

The conveyor runs at a constant integer speed s, meaning it can process s items
per minute. Batches must be handled one after another in the given order.
If a batch has x items, it takes ceil(x / s) whole minutes to finish that batch.

Task:
Return the minimum integer conveyor speed s such that every batch finishes by
its own deadline. If no speed can satisfy all deadlines, return -1.

Key idea:
This is a binary search on the answer.
- For a candidate speed s, we can simulate the elapsed time batch by batch.
- If every batch finishes by its deadline, then speed s is feasible.
- Feasibility is monotonic:
  if speed s works, then any speed larger than s also works.
"""

from typing import List


class Solution:
    def _can_finish_on_time(self, parcels: List[int], deadlines: List[int], speed: int) -> bool:
        """
        Check whether a given conveyor speed allows all batches to finish by their deadlines.

        Args:
            parcels: List where parcels[i] is the number of items in the i-th batch.
            deadlines: List where deadlines[i] is the latest allowed completion time
                for the i-th batch.
            speed: Candidate conveyor speed in items per minute.

        Returns:
            True if all batches finish by their respective deadlines at this speed,
            otherwise False.

        Time complexity:
            O(n), where n is the number of batches.

        Space complexity:
            O(1), ignoring input storage.
        """
        # This variable stores the total elapsed processing time after finishing
        # each batch in order.
        #
        # We must use cumulative time because batches are processed one after another.
        # That means the completion time of batch i depends on:
        #   1) how long all previous batches took
        #   2) how long the current batch takes
        elapsed_time: int = 0

        # We process batches in the exact given order because the problem states
        # that the conveyor handles them one after another in that order.
        for i in range(len(parcels)):
            # Compute how many whole minutes are needed for the current batch.
            #
            # We need ceil(parcels[i] / speed), but to avoid floating-point math,
            # we use the standard integer formula:
            #   ceil(a / b) = (a + b - 1) // b
            #
            # This is safer and faster than using math.ceil(a / b).
            minutes_for_batch: int = (parcels[i] + speed - 1) // speed

            # Add the current batch's processing time to the running total.
            elapsed_time += minutes_for_batch

            # After finishing batch i, its completion time is exactly elapsed_time.
            # If this exceeds deadlines[i], then this speed is not feasible.
            #
            # We can immediately return False because once one batch misses its
            # deadline, the candidate speed fails and there is no need to continue.
            if elapsed_time > deadlines[i]:
                return False

        # If we finish the loop without violating any deadline, then this speed works.
        return True

    def minimum_conveyor_speed(self, parcels: List[int], deadlines: List[int]) -> int:
        """
        Find the minimum integer conveyor speed that allows every batch to finish
        by its own deadline, or return -1 if impossible.

        Args:
            parcels: List where parcels[i] is the number of items in the i-th batch.
            deadlines: List where deadlines[i] is the deadline for the i-th batch.

        Returns:
            The minimum feasible integer speed, or -1 if no speed can satisfy all deadlines.

        Time complexity:
            O(n log M), where:
            - n is the number of batches
            - M is the search range of possible speeds

        Space complexity:
            O(1), ignoring input storage.
        """
        # Basic input size. The problem guarantees equal lengths, but storing this
        # can make the code easier to read if needed later.
        n: int = len(parcels)

        # Quick impossible check:
        #
        # Every batch takes at least 1 whole minute, no matter how large the speed is,
        # because ceil(x / s) >= 1 for any positive x and positive s.
        #
        # Therefore, after processing the first i+1 batches, the earliest possible
        # completion time of batch i is at least i+1 minutes.
        #
        # If deadlines[i] < i+1 for any i, then even infinite speed would not help,
        # because you still need at least one minute per batch.
        for i in range(n):
            if deadlines[i] < i + 1:
                return -1

        # We now need an upper bound for binary search.
        #
        # A safe and simple upper bound is max(parcels).
        #
        # Why is this enough?
        # - At speed = max(parcels), every batch takes at most 1 minute because
        #   each parcels[i] <= max(parcels).
        # - So completion times become 1, 2, 3, ..., n.
        # - Since we already checked deadlines[i] >= i+1 for all i, this speed
        #   must be feasible whenever any feasible speed exists.
        #
        # This gives us a guaranteed valid upper bound after the impossibility check.
        left: int = 1
        right: int = max(parcels)

        # Binary search for the minimum feasible speed.
        #
        # Invariant:
        # - The answer lies somewhere in [left, right].
        # - We shrink the range until left == right.
        while left < right:
            # Middle speed to test.
            #
            # Using this form avoids overflow in languages with fixed-size integers.
            # Python integers are unbounded, but this is still standard good practice.
            mid: int = left + (right - left) // 2

            # Check whether this candidate speed is sufficient.
            if self._can_finish_on_time(parcels, deadlines, mid):
                # If mid works, then the answer could be mid or something smaller.
                # So we keep the left half including mid.
                right = mid
            else:
                # If mid does not work, then all smaller speeds also do not work
                # because lower speed means equal or larger processing times.
                # Therefore, we must search strictly above mid.
                left = mid + 1

        # At loop end, left == right and points to the smallest feasible speed.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    parcels_1: List[int] = [8, 5, 10]
    deadlines_1: List[int] = [3, 5, 8]
    result_1: int = solution.minimum_conveyor_speed(parcels_1, deadlines_1)
    print("Example 1 Result:", result_1)  # Expected: 4

    # Example 2
    parcels_2: List[int] = [7, 7, 7]
    deadlines_2: List[int] = [1, 2, 2]
    result_2: int = solution.minimum_conveyor_speed(parcels_2, deadlines_2)
    print("Example 2 Result:", result_2)  # Expected: -1

    # Additional small sanity check
    parcels_3: List[int] = [1, 1, 1]
    deadlines_3: List[int] = [1, 2, 3]
    result_3: int = solution.minimum_conveyor_speed(parcels_3, deadlines_3)
    print("Additional Test Result:", result_3)  # Expected: 1