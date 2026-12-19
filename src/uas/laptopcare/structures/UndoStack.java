package uas.laptopcare.structures;
import uas.laptopcare.model.*;
public class UndoStack<T> {
    private final Object[] data;
    private int top = -1;
    public UndoStack(int kapasitas) { data = new Object[kapasitas]; }
    public boolean push(T x) { if (isFull()) return false; data[++top] = x; return true; }
    @SuppressWarnings("unchecked")
    public T peek() { return isEmpty() ? null : (T) data[top]; }
    public T pop() { T x = peek(); if (!isEmpty()) data[top--] = null; return x; }
    public boolean isEmpty() { return top == -1; }
    public boolean isFull() { return top == data.length - 1; }
    public void clear() { while (!isEmpty()) pop(); }
}
