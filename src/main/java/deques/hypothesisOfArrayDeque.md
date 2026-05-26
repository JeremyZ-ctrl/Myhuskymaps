By looking at the DEBUG CONSOLE, I see that there is some null appears in the Deque which should be a number after remove an element from the array.

Hypothesis_1: removeFirst or removeLast has index error in there and caused them to delete more element and change them to null.

However, I cannot find any bugs in removeFirst or removeLast, but I notice that they both called resize at the end under certain situation.

Hypothesis_2: resize has index error that miss elements in the original Deque and change them to null.

I changed line 160 and line 163 to address the bugs.
Originally, they were increment(front, size) and increment(i, size)
I change them to increment(front, data.length) and increment(i, data.length)
These are necessary changes because using size leads resize to miss elements, the
size only matters the number of numbers, while we need the whole Deque. So data.length
can copy the whole deque to the new deque because data.length is the real length of data 
in the ArrayDeque in implementors view, but not the size in client view.