import java.util.Arrays;

public class SegTreeLazy {

    long[] tree;
    long[] lazy;

    SegTreeLazy(int n) {
        tree = new long[4 * n];
        lazy = new long[4 * n];
    }

    void build(int node, int lo, int hi, long[] a) {
        if (lo == hi) {
            tree[node] = a[lo];
            return;
        }

        int m = (lo + hi) / 2;

        build(node * 2, lo, m, a);
        build(node * 2 + 1, m + 1, hi, a);

        tree[node] = Math.max(
                tree[node * 2],
                tree[node * 2 + 1]
        );
    }

    void pushDown(int node) {
        if (lazy[node] == 0)
            return;

        tree[node * 2] += lazy[node];
        lazy[node * 2] += lazy[node];

        tree[node * 2 + 1] += lazy[node];
        lazy[node * 2 + 1] += lazy[node];

        lazy[node] = 0;
    }

    void updateRange(int node,
                     int lo,
                     int hi,
                     int l,
                     int r,
                     long d) {

        // No Overlap
        if (r < lo || hi < l)
            return;

        // Complete Overlap
        if (l <= lo && hi <= r) {
            tree[node] += d;
            lazy[node] += d;
            return;
        }

        // Partial Overlap
        pushDown(node);

        int m = (lo + hi) / 2;

        updateRange(node * 2,
                lo,
                m,
                l,
                r,
                d);

        updateRange(node * 2 + 1,
                m + 1,
                hi,
                l,
                r,
                d);

        tree[node] = Math.max(
                tree[node * 2],
                tree[node * 2 + 1]
        );
    }

    long queryMax(int node,
                  int lo,
                  int hi,
                  int l,
                  int r) {

        // No Overlap
        if (r < lo || hi < l)
            return Long.MIN_VALUE;

        // Complete Overlap
        if (l <= lo && hi <= r)
            return tree[node];

        // Partial Overlap
        pushDown(node);

        int m = (lo + hi) / 2;

        long left = queryMax(
                node * 2,
                lo,
                m,
                l,
                r);

        long right = queryMax(
                node * 2 + 1,
                m + 1,
                hi,
                l,
                r);

        return Math.max(left, right);
    }

    public static void main(String[] args) {

        int n = 16;

        long[] arr = new long[n];
        Arrays.fill(arr, 5);

        SegTreeLazy st = new SegTreeLazy(n);

        st.build(1, 0, n - 1, arr);

        // update [3,9] += 6
        st.updateRange(1, 0, n - 1, 3, 9, 6);

        // update [7,14] += 4
        st.updateRange(1, 0, n - 1, 7, 14, 4);

        System.out.println(
                "Max in [0,15] = "
                        + st.queryMax(1, 0, n - 1, 0, 15));

        // update [1,5] += 7
        st.updateRange(1, 0, n - 1, 1, 5, 7);

        System.out.println(
                "Max in [4,12] = "
                        + st.queryMax(1, 0, n - 1, 4, 12));
    }
}