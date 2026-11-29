package Lab04;

public class StackAsList<T> implements Stack<T> {

    // Encapsulated Node helper class
    private static class Node<T> {
        private T data;
        private Node<T> next;

        public Node(T data, Node<T> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
//    private int count;

    public StackAsList() {
        this.top = null;
//        this.count = 0;
    }

    @Override
    public void push(T element) {
        top = new Node<>(element, top);
//        count++;
    }

    @Override
    public T pop() {
        if (isEmpty()) {
            return null;
        }
        T element = top.data;
        top = top.next;
//        count--;
        return element;
    }

    @Override
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return top.data;
    }

    @Override
    public boolean isEmpty() {

        return top == null;
    }

    @Override
    public int size() {
        return 0; //count;
    }
}