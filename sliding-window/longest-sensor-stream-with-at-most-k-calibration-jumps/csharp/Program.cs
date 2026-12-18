/*
Title: Longest Sensor Stream With At Most K Calibration Jumps
Difficulty: Hard
Topic: Sliding Window

Problem Description:
You are given an array readings where readings[i] is the numeric output of a sensor at second i, and an integer k.
A contiguous time window is considered calibration-friendly if, after sorting the values inside that window,
the difference between every pair of adjacent sorted values is at most k.

Intuitively, the window may contain noise, but it cannot contain a large calibration jump between nearby values
once the readings are viewed in order.

Return the length of the longest calibration-friendly contiguous subarray of readings.

A subarray is contiguous, meaning it consists of readings[l], readings[l+1], ..., readings[r] for some 0 <= l <= r < n.

This is a hard sliding window problem because the validity of a window depends on the sorted order of its elements,
not their original positions. Efficient solutions typically maintain the current window values in sorted form and
detect whether any adjacent sorted pair differs by more than k while expanding and shrinking the window.

Constraints:
- 1 <= readings.length <= 200000
- -1000000000 <= readings[i] <= 1000000000
- 0 <= k <= 1000000000

Example 1:
Input: readings = [5, 1, 3, 2, 4], k = 1
Output: 5
Explanation:
The subarray [1, 3, 2, 4] sorts to [1, 2, 3, 4], and every adjacent difference is 1, so it is valid.
The full array sorts to [1, 2, 3, 4, 5], which is also valid, so the answer is actually 5.

Example 2:
Input: readings = [1, 10, 2, 11, 3], k = 3
Output: 2
Explanation:
Any window containing both a value near 1..3 and a value near 10..11 creates a sorted adjacent gap larger than 3.
Valid windows include [1], [10], [2], [11], [3], [10, 11].
The longest valid contiguous window has length 2.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - Each insertion/removal/query on the Treap is O(log n) on average.
    - Each array element enters the sliding window once and leaves once.
    - Therefore total time is O(n log n).

    Space Complexity:
    - The Treap stores at most all elements currently in the window, up to O(n).
    - Additional recursion depth is O(log n) on average.
    - Total space is O(n).
    */
    public int LongestCalibrationFriendlySubarray(int[] readings, int k)
    {
        // We maintain a classic sliding window [left..right].
        // The challenge is that validity depends on the values in SORTED order,
        // not in their original order inside the array.
        //
        // Key observation:
        // A window is valid if and only if, after sorting its values,
        // every adjacent difference is <= k.
        //
        // So if we can dynamically maintain:
        //   1) the multiset of values currently in the window
        //   2) the maximum adjacent gap among the sorted distinct positions
        //
        // then we can test validity quickly.
        //
        // To do this efficiently, we use a randomized balanced BST (Treap) as a multiset.
        // For every insertion/removal, we only need to update gaps around the affected value.
        //
        // Important detail about duplicates:
        // If a value appears multiple times, adjacent equal values contribute gap 0.
        // Therefore, gap structure only changes when the count of a value goes:
        //   0 -> 1  (a new distinct value appears)
        //   1 -> 0  (a distinct value disappears)
        //
        // If count changes from 1 to 2 or 2 to 1, the set of distinct sorted values
        // does not change, so adjacent distinct gaps do not change either.

        var multiset = new OrderedMultisetWithGapTracking();
        int left = 0;
        int best = 0;

        for (int right = 0; right < readings.Length; right++)
        {
            // Step 1: expand the window by including readings[right].
            // We insert the new value into our ordered multiset.
            multiset.Add(readings[right]);

            // Step 2: while the current window is invalid, shrink from the left.
            //
            // The window is invalid exactly when the maximum adjacent gap
            // in sorted order is greater than k.
            //
            // Why is checking only the maximum enough?
            // Because the rule says EVERY adjacent sorted difference must be <= k.
            // That is equivalent to saying the largest such difference must be <= k.
            while (multiset.MaxGap > k)
            {
                multiset.Remove(readings[left]);
                left++;
            }

            // Step 3: now the window [left..right] is valid.
            // Update the best answer with its length.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        return best;
    }

    private sealed class OrderedMultisetWithGapTracking
    {
        // This Treap stores distinct values as keys and a frequency count for duplicates.
        // In addition, we maintain another Treap that stores all adjacent gaps between
        // neighboring distinct values in sorted order.
        //
        // Example:
        // Distinct values: [1, 3, 4, 10]
        // Gaps stored:     [2, 1, 6]
        // MaxGap = 6
        //
        // If we insert 5:
        // Distinct values become [1, 3, 4, 5, 10]
        // Old gap (4,10)=6 is removed
        // New gaps (4,5)=1 and (5,10)=5 are added
        //
        // This lets us maintain validity in O(log n) per update.

        private readonly TreapMap _values = new();
        private readonly TreapMap _gaps = new();

        public int MaxGap => _gaps.TryGetMaxKey(out int maxGap) ? maxGap : 0;

        public void Add(int value)
        {
            // First check whether this value already exists in the multiset.
            // If it already exists, we only increase frequency.
            // No distinct-order structure changes, so no gap changes are needed.
            if (_values.TryGetCount(value, out int existingCount))
            {
                _values.SetCount(value, existingCount + 1);
                return;
            }

            // This is a brand new distinct value.
            // We must insert it into the sorted distinct set and update neighboring gaps.

            // Find predecessor and successor among distinct values BEFORE insertion.
            bool hasPred = _values.TryGetPredecessor(value, out int pred);
            bool hasSucc = _values.TryGetSuccessor(value, out int succ);

            // If the new value lands between pred and succ, then previously there was
            // one direct adjacent gap: succ - pred.
            // After insertion, that old gap disappears and is replaced by:
            //   value - pred
            //   succ - value
            //
            // So we remove the old combined gap if both neighbors exist.
            if (hasPred && hasSucc)
            {
                _gaps.DecrementCount(succ - pred);
            }

            // Add the new left-side gap if predecessor exists.
            if (hasPred)
            {
                _gaps.IncrementCount(value - pred);
            }

            // Add the new right-side gap if successor exists.
            if (hasSucc)
            {
                _gaps.IncrementCount(succ - value);
            }

            // Finally insert the new distinct value with frequency 1.
            _values.SetCount(value, 1);
        }

        public void Remove(int value)
        {
            // The value must exist because we only remove values that are currently
            // inside the sliding window.
            _values.TryGetCount(value, out int existingCount);

            // If frequency is more than 1, removing one copy does not remove the distinct value.
            // Therefore the sorted distinct structure and the adjacent gaps remain unchanged.
            if (existingCount > 1)
            {
                _values.SetCount(value, existingCount - 1);
                return;
            }

            // We are removing the last copy of this distinct value.
            // So the distinct sorted set changes, and we must repair the gap structure.

            // Find predecessor and successor among distinct values BEFORE deletion.
            bool hasPred = _values.TryGetPredecessor(value, out int pred);
            bool hasSucc = _values.TryGetSuccessor(value, out int succ);

            // The value currently contributes up to two adjacent gaps:
            //   value - pred
            //   succ - value
            // These disappear after deletion.
            if (hasPred)
            {
                _gaps.DecrementCount(value - pred);
            }

            if (hasSucc)
            {
                _gaps.DecrementCount(succ - value);
            }

            // If both neighbors exist, then after removing 'value',
            // pred and succ become adjacent, so a new combined gap appears.
            if (hasPred && hasSucc)
            {
                _gaps.IncrementCount(succ - pred);
            }

            // Finally remove the distinct value itself.
            _values.RemoveKey(value);
        }
    }

    private sealed class TreapMap
    {
        private sealed class Node
        {
            public int Key;
            public int Count;
            public uint Priority;
            public Node? Left;
            public Node? Right;

            public Node(int key, int count, uint priority)
            {
                Key = key;
                Count = count;
                Priority = priority;
            }
        }

        private Node? _root;
        private uint _seed = 2463534242u;

        private uint NextRandom()
        {
            // Simple xorshift PRNG.
            _seed ^= _seed << 13;
            _seed ^= _seed >> 17;
            _seed ^= _seed << 5;
            return _seed;
        }

        public bool TryGetCount(int key, out int count)
        {
            Node? cur = _root;
            while (cur != null)
            {
                if (key < cur.Key)
                {
                    cur = cur.Left;
                }
                else if (key > cur.Key)
                {
                    cur = cur.Right;
                }
                else
                {
                    count = cur.Count;
                    return true;
                }
            }

            count = 0;
            return false;
        }

        public void SetCount(int key, int count)
        {
            _root = InsertOrAssign(_root, key, count);
        }

        public void IncrementCount(int key)
        {
            if (TryGetCount(key, out int count))
            {
                SetCount(key, count + 1);
            }
            else
            {
                SetCount(key, 1);
            }
        }

        public void DecrementCount(int key)
        {
            if (!TryGetCount(key, out int count))
            {
                return;
            }

            if (count == 1)
            {
                RemoveKey(key);
            }
            else
            {
                SetCount(key, count - 1);
            }
        }

        public void RemoveKey(int key)
        {
            _root = Remove(_root, key);
        }

        public bool TryGetPredecessor(int key, out int predecessor)
        {
            Node? cur = _root;
            bool found = false;
            int best = 0;

            while (cur != null)
            {
                if (cur.Key < key)
                {
                    found = true;
                    best = cur.Key;
                    cur = cur.Right;
                }
                else
                {
                    cur = cur.Left;
                }
            }

            predecessor = best;
            return found;
        }

        public bool TryGetSuccessor(int key, out int successor)
        {
            Node? cur = _root;
            bool found = false;
            int best = 0;

            while (cur != null)
            {
                if (cur.Key > key)
                {
                    found = true;
                    best = cur.Key;
                    cur = cur.Left;
                }
                else
                {
                    cur = cur.Right;
                }
            }

            successor = best;
            return found;
        }

        public bool TryGetMaxKey(out int maxKey)
        {
            if (_root == null)
            {
                maxKey = 0;
                return false;
            }

            Node cur = _root;
            while (cur.Right != null)
            {
                cur = cur.Right;
            }

            maxKey = cur.Key;
            return true;
        }

        private Node InsertOrAssign(Node? node, int key, int count)
        {
            // Standard Treap insertion/update:
            // - BST property by key
            // - Heap property by random priority
            if (node == null)
            {
                return new Node(key, count, NextRandom());
            }

            if (key < node.Key)
            {
                node.Left = InsertOrAssign(node.Left, key, count);
                if (node.Left != null && node.Left.Priority > node.Priority)
                {
                    node = RotateRight(node);
                }
            }
            else if (key > node.Key)
            {
                node.Right = InsertOrAssign(node.Right, key, count);
                if (node.Right != null && node.Right.Priority > node.Priority)
                {
                    node = RotateLeft(node);
                }
            }
            else
            {
                node.Count = count;
            }

            return node;
        }

        private Node? Remove(Node? node, int key)
        {
            if (node == null)
            {
                return null;
            }

            if (key < node.Key)
            {
                node.Left = Remove(node.Left, key);
                return node;
            }

            if (key > node.Key)
            {
                node.Right = Remove(node.Right, key);
                return node;
            }

            // Found the node to remove.
            // In a Treap, if both children exist, rotate the higher-priority child up
            // until the target node becomes easy to remove.
            if (node.Left == null) return node.Right;
            if (node.Right == null) return node.Left;

            if (node.Left.Priority > node.Right.Priority)
            {
                node = RotateRight(node);
                node.Right = Remove(node.Right, key);
            }
            else
            {
                node = RotateLeft(node);
                node.Left = Remove(node.Left, key);
            }

            return node;
        }

        private static Node RotateRight(Node root)
        {
            Node newRoot = root.Left!;
            root.Left = newRoot.Right;
            newRoot.Right = root;
            return newRoot;
        }

        private static Node RotateLeft(Node root)
        {
            Node newRoot = root.Right!;
            root.Right = newRoot.Left;
            newRoot.Left = root;
            return newRoot;
        }
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] readings1 = { 5, 1, 3, 2, 4 };
int k1 = 1;
int result1 = solution.LongestCalibrationFriendlySubarray(readings1, k1);
Console.WriteLine(result1); // Expected: 5

// Example 2
int[] readings2 = { 1, 10, 2, 11, 3 };
int k2 = 3;
int result2 = solution.LongestCalibrationFriendlySubarray(readings2, k2);
Console.WriteLine(result2); // Expected: 2

// Additional quick checks
int[] readings3 = { 7 };
int k3 = 0;
Console.WriteLine(solution.LongestCalibrationFriendlySubarray(readings3, k3)); // Expected: 1

int[] readings4 = { 4, 4, 4, 4 };
int k4 = 0;
Console.WriteLine(solution.LongestCalibrationFriendlySubarray(readings4, k4)); // Expected: 4