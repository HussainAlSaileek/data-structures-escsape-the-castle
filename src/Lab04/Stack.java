package Lab04;

public interface Stack<T> {
    void push(T item);
    T pop();
    T peek();
    boolean isEmpty();
    int size();
    default int getCAPACITY(){return  0;}
}