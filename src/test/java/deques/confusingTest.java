package deques;

public class confusingTest {
    public static void main(String[] args) {
        LinkedDeque<Integer> dq = new LinkedDeque<>();
        //front <-> back

        dq.addFirst(1);
        //front <-> 1 <-> back

        dq.addLast(2);
        //front <-> 1 <-> 2 <-> back

        dq.addFirst(3);
        //front <-> 3 <-> 1 <-> 2 <-> back

        dq.removeLast();
        //front <-> 3 <-> 1 <-> back

        dq.addLast(4);
        //front <-> 3 <-> 1 <-> 4 <-> back

        dq.removeFirst();
        //front <-> 1 <-> 4 <-> back

        dq.addFirst(5);
        //front <-> 5 <-> 1 <-> 4 <-> back
    }
}

/*
Initially, the deque is empty, with front and back sentinel nodes pointing to each other.

For addFirst(1), a new node containing 1 is inserted between front and back sentinel. The front.next and back.prev pointers are updated to new node which contains 1, and size increases by 1.

For addLast(2), a new node containing 2 is inserted before the back sentinel. The back.prev and node(1).next pointers are updated to the new node contains 2.

For addFirst(3), a new node containing 3 is inserted right after the front sentinel. 

For removeLast(), the last node(2) is removed. The method returns 2. The back.prev pointer is updated to the node(1), and node(1).next pointer is updated to back.

For addLast(4), a new node containing 4 is inserted before the back sentinel.  

For removeFirst(), the first node (3) is removed. The method returns 3. The front.next pointer is updated to node(1), and the node(1).prev pointer is updated to front.

For addFirst(5), a new node containing 5 is inserted after the front sentinel.

*/