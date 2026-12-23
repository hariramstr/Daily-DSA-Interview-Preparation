"""
Title: Maximum Uniform Delay for Train Departures with Skip Tokens

Problem Description:
A rail control system manages n trains that must pass through a single inspection tunnel
in a fixed order. The i-th train is scheduled to arrive at time arrivals[i] and requires
inspect[i] minutes inside the tunnel. Only one train can use the tunnel at a time, and
train i cannot start inspection before its arrival time. The control system wants to
apply the same additional departure delay D to every train, meaning train i must finish
inspection no later than deadline[i] + D.

To handle disruptions, the system also has exactly k skip tokens. Spending one skip token
on a train means that train is considered successful regardless of whether it misses its
delayed deadline, but the train still occupies the tunnel for its full inspection time
and still must be processed in order.

Your task is to compute the minimum integer D such that all trains can be processed in
order and at most k trains miss their delayed deadlines.

Formally, if a train starts at time s, then s >= arrivals[i], it finishes at
f = s + inspect[i], and the next train cannot start before f. A train is late if
f > deadline[i] + D, unless a skip token is used on that train. You may choose which
trains receive skip tokens after simulating the fixed-order schedule.

Return the smallest non-negative integer D that makes the schedule feasible.

Constraints:
- 1 <= n <= 200000
- 0 <= k <= n
- 0 <= arrivals[i], inspect[i], deadline[i] <= 10^18
- arrivals is not guaranteed to be sorted, but trains must be processed in the given index order
- 1 <= inspect[i] if n > 0

Key Insight:
Because the processing order is fixed and every train must still use the tunnel even if
it is skipped, the actual finish time of each train is completely determined by the input.
For any chosen D, a train is "bad" if finish_time[i] > deadline[i] + D. Since skip tokens
can be assigned after the schedule is known, feasibility for D simply means:
    number_of_bad_trains <= k

This condition is monotonic:
- If some D works, then any larger D also works.
Therefore, we can binary search the smallest feasible D.
"""

from typing import List


class Solution:
    def _compute_finish_times(self, arrivals: List[int], inspect: List[int]) -> List[int]:
        """
        Compute the deterministic finish time for each train in the fixed processing order.

        The tunnel can inspect only one train at a time.
        Train i starts at:
            max(arrivals[i], finish_time_of_previous_train)
        and finishes after inspect[i] minutes.

        Args:
            arrivals: Arrival times of trains.
            inspect: Inspection durations of trains.

        Returns:
            A list where result[i] is the finish time of train i.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(arrivals)
        finish_times: List[int] = [0] * n

        # "current_time" stores when the tunnel becomes free after processing
        # the previous train. Initially the tunnel is free at time 0.
        current_time: int = 0

        # We process trains strictly in the given index order.
        for i in range(n):
            # The train cannot start before:
            # 1) it arrives
            # 2) the previous train has finished
            start_time: int = max(current_time, arrivals[i])

            # Once started, it occupies the tunnel for its full inspection duration.
            current_time = start_time + inspect[i]

            # Record the finish time because later feasibility checks depend on it.
            finish_times[i] = current_time

        return finish_times

    def _can_make_feasible(self, finish_times: List[int], deadline: List[int], k: int, delay: int) -> bool:
        """
        Check whether a given uniform delay value makes the schedule feasible.

        A train is late if:
            finish_times[i] > deadline[i] + delay

        Since skip tokens can be assigned after seeing which trains are late,
        the best strategy is simply to spend tokens on late trains.
        Therefore, the schedule is feasible iff the number of late trains is at most k.

        Args:
            finish_times: Precomputed finish times for each train.
            deadline: Original deadlines for each train.
            k: Maximum number of trains allowed to miss via skip tokens.
            delay: Candidate uniform delay D being tested.

        Returns:
            True if at most k trains are late under this delay, otherwise False.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        late_count: int = 0

        # Scan every train and count how many miss the delayed deadline.
        for i in range(len(finish_times)):
            # If the finish time exceeds the allowed deadline after adding the
            # candidate delay, then this train would require a skip token.
            if finish_times[i] > deadline[i] + delay:
                late_count += 1

                # Early exit:
                # As soon as we need more than k skip tokens, this delay fails.
                if late_count > k:
                    return False

        # If we finish the scan with late_count <= k, then this delay works.
        return True

    def minimum_uniform_delay(self, arrivals: List[int], inspect: List[int], deadline: List[int], k: int) -> int:
        """
        Find the minimum non-negative integer delay D such that at most k trains
        miss their delayed deadlines.

        Strategy:
        1. Precompute the fixed finish time of every train.
        2. Use binary search on D because feasibility is monotonic:
           - If D works, any larger D also works.
        3. For each candidate D, count how many trains are late.

        Args:
            arrivals: Arrival times of trains in fixed order.
            inspect: Inspection durations of trains.
            deadline: Deadlines of trains.
            k: Number of available skip tokens.

        Returns:
            The smallest non-negative integer D that makes the schedule feasible.

        Time complexity:
            O(n log M), where M is the search range for D.
            Here M is bounded by the maximum lateness, so this is efficient.

        Space complexity:
            O(n) for storing finish times.
        """
        n: int = len(arrivals)

        # Edge case:
        # If there are no trains, no delay is needed.
        if n == 0:
            return 0

        # Step 1:
        # Compute the actual finish time of every train under the fixed order.
        # This schedule is deterministic and does not depend on D or on which
        # trains are skipped, because skipped trains still consume tunnel time.
        finish_times: List[int] = self._compute_finish_times(arrivals, inspect)

        # Step 2:
        # Build a safe binary-search range.
        #
        # The minimum possible answer is 0 because the problem asks for a
        # non-negative integer delay.
        left: int = 0

        # To get a guaranteed upper bound:
        # For each train, if finish_times[i] <= deadline[i] + D, then
        # D >= finish_times[i] - deadline[i].
        #
        # If we choose D as the maximum of these values over all trains
        # (clamped at least to 0), then every train is on time and we need
        # zero skip tokens. Therefore that D is always feasible.
        max_required_delay: int = 0
        for i in range(n):
            if finish_times[i] > deadline[i]:
                max_required_delay = max(max_required_delay, finish_times[i] - deadline[i])

        right: int = max_required_delay

        # Step 3:
        # Standard binary search for the first feasible delay.
        #
        # Invariant:
        # - The answer lies in [left, right].
        # - right is feasible (by construction).
        while left < right:
            mid: int = (left + right) // 2

            # If "mid" works, try to find an even smaller valid delay.
            if self._can_make_feasible(finish_times, deadline, k, mid):
                right = mid
            else:
                # Otherwise, we need a larger delay.
                left = mid + 1

        # At loop end, left == right and is the smallest feasible delay.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt:
    # arrivals = [0, 2, 4]
    # inspect  = [3, 2, 1]
    # deadline = [2, 6, 7]
    # k = 1
    #
    # Finish times:
    # train 0: start max(0,0)=0, finish 3
    # train 1: start max(3,2)=3, finish 5
    # train 2: start max(5,4)=5, finish 6
    # finish = [3, 5, 6]
    #
    # With D = 0:
    # delayed deadlines = [2, 6, 7]
    # late trains: only train 0 because 3 > 2
    # late_count = 1 <= k, so answer is 0.
    arrivals1: List[int] = [0, 2, 4]
    inspect1: List[int] = [3, 2, 1]
    deadline1: List[int] = [2, 6, 7]
    k1: int = 1
    print(solution.minimum_uniform_delay(arrivals1, inspect1, deadline1, k1))  # Expected: 0

    # Example 2 from the prompt:
    # arrivals = [5, 5, 20, 21]
    # inspect  = [10, 3, 4, 2]
    # deadline = [12, 14, 25, 26]
    # k = 1
    #
    # Finish times:
    # train 0: start 5, finish 15
    # train 1: start 15, finish 18
    # train 2: start 20, finish 24
    # train 3: start 24, finish 26
    # finish = [15, 18, 24, 26]
    #
    # Check D = 2:
    # delayed deadlines = [14, 16, 27, 28]
    # late trains: train 0 (15 > 14), train 1 (18 > 16) => 2 late, not feasible
    #
    # Check D = 3:
    # delayed deadlines = [15, 17, 28, 29]
    # late trains: only train 1 (18 > 17) => 1 late, feasible
    #
    # So the correct answer is 3.
    arrivals2: List[int] = [5, 5, 20, 21]
    inspect2: List[int] = [10, 3, 4, 2]
    deadline2: List[int] = [12, 14, 25, 26]
    k2: int = 1
    print(solution.minimum_uniform_delay(arrivals2, inspect2, deadline2, k2))  # Expected: 3