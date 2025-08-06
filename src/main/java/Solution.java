class Solution {
    public int numOfUnplacedFruits(int[] fruits, int[] baskets) {
        int n = baskets.length;
        SegmentTree st = new SegmentTree(baskets);
        int res= 0;
      
        for(int f : fruits) {
            int ind = -1;
            int  l = 0;
            int r = n - 1;
            int mid;
            while(l <= r) {
                mid = l + (r - l) / 2;
                if(f <= st.getMaxInRange(0, mid)) {
                    ind = st.getIndexOfMaxInRange(0, mid);
                    r = mid - 1;
                }else {
                    l = mid + 1;
                }
            }
            if(ind != - 1) {
                st.update(ind, Integer.MIN_VALUE);
            }else res++;
        }
        return res;
    }
}


class SegmentTree {
    int length;
    int[] segmentTree;
    int[] maxIndexTree;
    int[] nums;
    int n;

    public SegmentTree(int[] nums) {
        this.nums = nums;
        n = nums.length;
        if ((n != 1) && ((n & (n - 1)) == 0)) {
            length = n * 2 - 1;
        } else {
            int power = 1;
            while (power < n) {
                power *= 2;
            }
            length = power * 2 - 1;
        }

        segmentTree = new int[length];
        maxIndexTree = new int[length];
        Arrays.fill(segmentTree, Integer.MIN_VALUE);
        Arrays.fill(maxIndexTree, -1);

        buildTree(0, n - 1, 0);
    }

    public void buildTree(int low, int high, int position) {
        if (low == high) {
            segmentTree[position] = nums[low];
            maxIndexTree[position] = low;
            return;
        }

        int mid = low + (high - low) / 2;

        buildTree(low, mid, 2 * position + 1);
        buildTree(mid + 1, high, 2 * position + 2);

        int left = 2 * position + 1;
        int right = 2 * position + 2;

        if (segmentTree[left] >= segmentTree[right]) {
            segmentTree[position] = segmentTree[left];
            maxIndexTree[position] = maxIndexTree[left];
        } else {
            segmentTree[position] = segmentTree[right];
            maxIndexTree[position] = maxIndexTree[right];
        }
    }

    public void update(int index, int val) {
        updateTree(0, n - 1, 0, index, val);
    }

    public void updateTree(int low, int high, int position, int index, int val) {
        if (index < low || index > high) {
            return;
        }

        if (low == high) {
            nums[index] = val;
            segmentTree[position] = val;
            maxIndexTree[position] = index;
            return;
        }

        int mid = low + (high - low) / 2;
        updateTree(low, mid, 2 * position + 1, index, val);
        updateTree(mid + 1, high, 2 * position + 2, index, val);

        int left = 2 * position + 1;
        int right = 2 * position + 2;

        if (segmentTree[left] >= segmentTree[right]) {
            segmentTree[position] = segmentTree[left];
            maxIndexTree[position] = maxIndexTree[left];
        } else {
            segmentTree[position] = segmentTree[right];
            maxIndexTree[position] = maxIndexTree[right];
        }
    }

    public int getMaxValue() {
        return segmentTree[0];
    }

    public int getMaxInRange(int queryLow, int queryHigh) {
        return getMaxInRangeHelper(0, n - 1, 0, queryLow, queryHigh);
    }

    private int getMaxInRangeHelper(int low, int high, int position, int queryLow, int queryHigh) {
        if (low > queryHigh || high < queryLow) {
            return Integer.MIN_VALUE;
        }

        if (low >= queryLow && high <= queryHigh) {
            return segmentTree[position];
        }

        int mid = low + (high - low) / 2;
        int leftMax = getMaxInRangeHelper(low, mid, 2 * position + 1, queryLow, queryHigh);
        int rightMax = getMaxInRangeHelper(mid + 1, high, 2 * position + 2, queryLow, queryHigh);

        return Math.max(leftMax, rightMax);
    }

   
    public int getIndexOfMaxInRange(int queryLow, int queryHigh) {
        return getIndexOfMaxInRangeHelper(0, n - 1, 0, queryLow, queryHigh);
    }

    private int getIndexOfMaxInRangeHelper(int low, int high, int position, int queryLow, int queryHigh) {
        if (low > queryHigh || high < queryLow) {
            return -1;
        }

        if (low >= queryLow && high <= queryHigh) {
            return maxIndexTree[position];
        }

        int mid = low + (high - low) / 2;
        int leftIndex = getIndexOfMaxInRangeHelper(low, mid, 2 * position + 1, queryLow, queryHigh);
        int rightIndex = getIndexOfMaxInRangeHelper(mid + 1, high, 2 * position + 2, queryLow, queryHigh);

        int leftVal = (leftIndex == -1) ? Integer.MIN_VALUE : nums[leftIndex];
        int rightVal = (rightIndex == -1) ? Integer.MIN_VALUE : nums[rightIndex];

        return (leftVal >= rightVal) ? leftIndex : rightIndex;
    }
}
