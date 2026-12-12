/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.list;

/**
 *
 * @author ANGILI PALACIOS
 */
public class LinkedList <T> {
    private Node<T> head;
    private int size;
    
    public LinkedList(){
        head = null;
        size= 0;
    }
    public void add(T data){
        Node<T> node = new Node<T>(data);
        if (head== null) {
            head= node;         
        }else{
            Node<T> current = head;
            while(current.getNext() != null){
                current = current.getNext();
            }
            current.setNext(node);
        }
        size++;
    }
    public void addFirst(T data) {
        Node<T> node = new Node<T>(data);
        node.setNext(head);
        head = node;
        size++;
    }
    public boolean remove (T data){
        if(head==null){
            return false;
        }
        if(head.getData().equals(data)){
            head = head.getNext();
            size--;
            return true;
        }
        Node<T> current = head;
        while(current.getNext() != null){
            if(current.getNext().getData().equals(data)){
                current.setNext(current.getNext().getNext());
                size--;
                return true;
            }
            current = current.getNext();
        }
        return false;
    }
    public T removeFirst(){
        if(head == null){
            return null;
        }
        T data = head.getData();
        head = head.getNext();
        size--;
        return data;
    }
    public T search(T data){
        Node<T> current = head;
        while(current != null){
            if(current.getData().equals(data)){
                return current.getData();
            }
            current =current.getNext();
        }
        return null;
    }
    public T get(int index){
       if(index<0 || index >= size ){
           return null;
       } 
       Node<T> current = head;
       int i = 0;
       while(i < index){
           current = current.getNext();
           i++;
       }
       return current.getData();
    }
    public String show(){
        String text ="";
        Node<T> current = head;
        while(current != null){
            text = text + current.getData();
            if(current.getNext() != null){
                text = text +"\n";
            }
            current = current.getNext();
        }
        return text;
    }
    
    public void clear(){
        head = null;
        size = 0;
    }
    public int size(){
        return size;
    }
    public boolean isEmpty(){
        return head == null;
    }
}