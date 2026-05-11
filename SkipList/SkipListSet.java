// John Vea 
// COP 3503C
// SkipList Project

import java.util.*;

public class SkipListSet <T extends Comparable<T>> implements SortedSet<T>{
    SkipListSetItem head;
    SkipListSetItem tail;
    private int size = 0;
    private int listHeight = -1;
    SkipListSetItem headTop;
    private class SkipListSetItem <T extends Comparable<T>> implements Comparable<SkipListSetItem<T>>{
        private SkipListSetItem<T> next;
        private SkipListSetItem<T> previous;
        private SkipListSetItem<T> above;
        private SkipListSetItem<T> below;
        private T key;
        private int height = -1;

        SkipListSetItem(T key){
            this.key = key;
            this.next = null;
            this.previous = null;
            this.above = null;
            this.below = null;
        }

        //@Override
        public int compareTo(T value) {
            
            return this.key.compareTo(value);
        }

        //@Override
        public int compareTo(SkipListSet<T>.SkipListSetItem<T> o) {
            
            return this.key.compareTo(o.key);
        }

  
    }

    // returns a empty skiplist
    SkipListSet(){
        System.out.println("HRererere");
        int MAX = Integer.MAX_VALUE;
        int MIN = Integer.MIN_VALUE;
        this.head = new SkipListSetItem(MIN);
        this.tail = new SkipListSetItem(MAX);
        this.head.next = tail;
        this.tail.previous = head;
        this.headTop = head;
        this.listHeight = 0;
    }

    // a new SkipListSet containing all the elements from the Collection
    SkipListSet(Collection<T> c){
        addAll(c);
        
    }

    // itterates through skipList and returns the size
    @Override
    public int size() {
        int i = 0;
        SkipListSetItem<T> current = this.head;
        while(current.below != null) current = current.below;
        while(current.next != null && current.next.next != null){
            current = current.next;
            i++;
        }
        
        return i;
    }

    @Override
    public boolean isEmpty() {
        SkipListSetItem<T> current = this.head;
        while(current.below != null) current = current.below;
        if(current.next.next == null) return true;
        return false;
    }

    @Override
    public boolean contains(Object o) {
        
        SkipListSetItem<T> current = this.head;
        while(current.below != null){
            if(current.next != null && current.next.next != null && current.next.key.compareTo((T)o) == 0) return true;
            if(current.next != null && current.next.next != null && current.next.key.compareTo((T)o) < 0) current = current.next;
            else current = current.below;
            
            
        }
        while(current.next != null && current.next.next != null && current.next.key.compareTo((T)o) <= 0){
            if(current.next.key.compareTo((T)o) == 0) return true;
            else current = current.next;
        }
        //if(current.next.key.compareTo((T)o) == 0) return true;
        return false;
    }

    @Override
    public Iterator<T> iterator() {
        SkipListSetItem current = this.head;
        Collection result = new ArrayList<T>();
        current = current.next;
        while((current.next.next != null)){
            result.add(current.key);
            current = current.next;
        }
        Iterator<T> iterator = result.iterator();
        return iterator;
    }

    @Override
    public Object[] toArray() {
        
        SkipListSetItem current = this.head;
        while(current.below != null) current = current.below;
        current = current.next;
        int index = 0;
        
        Object[] array = new Object[size];
        array[index] = current.key;
        index++;
        current = current.next;
        while(index < this.size){
            array[index] = current.key;
            current = current.next;
            index++;
        }
        return array;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        SkipListSetItem current = this.head;
        //while(current.below != null) current = current.below;
        current = current.next;
        if (a.length >= size) {
            // Copy the elements from the list to the provided array
            for (int i = 0; i < size; i++) {
                a[i] = (T)current.key;
                current = current.next;
            }

            // If the provided array is larger than the number of elements, set the next element to null
            if (a.length > size) {
                a[size] = null;
            }

            return a;
        } else {
            // If the provided array is not big enough, create a new array of type T[]
            return (T[])Arrays.copyOf(this.toArray(), size, (Class<? extends T[]>) a.getClass());
        }
    }

    // method used to find item to delete or where to add item
    private SkipListSetItem findItem(T o){
        SkipListSetItem<T> current = this.head;
        
        while(current.below != null){
            if(current.next != null && current.next.next != null && current.next.key.compareTo(o) <= 0) current = current.next;
            else current = current.below;
        }
        while(current.next != null && current.next.next != null && current.next.key.compareTo(o) <= 0)current = current.next;
        return current;
        

    }

    // add method adds items to the list by calling the find item method to know where to place the item
    @Override
    public boolean add(T e) {
        this.size++;
        SkipListSetItem<T> current = this.head;
        SkipListSetItem<T> item = new SkipListSetItem(e);
        if(this.size == 1) {
            while(current.below != null) current = current.below;
            item.next = current.next;
            current.next.previous = item;
            current.next = item;
            item.previous = current;
            item.height++;
            Random rand = new Random();
            while(rand.nextInt(2) == 1  && this.listHeight < this.size-1){
                addLevel(item);
                
                SkipListSetItem connectingLevel = item;
                while (connectingLevel.previous != null && connectingLevel.above == null) {
                    connectingLevel = connectingLevel.previous;
                }
                
                item.above = new SkipListSetItem(e);
                item.above.below = item;
                item.above.previous = connectingLevel.above;
                item.above.next = connectingLevel.next;
                connectingLevel.next.previous = item.above;
                connectingLevel.next = item.above;
                item.height++;
                item.above.height = item.height;
                item = item.above;
            }
            addLevel(item);
            
            
            if(item.below != null){
                item = item.below;
                while(item.below != null){
                    item.height = item.above.height;
                    item =item.below;
                }
                item.height = item.above.height;
            }
            return true;
        }

        current = findItem(e);
        if(current.previous != null && current.key.compareTo((T)e) == 0)return true;

        while (current.below != null) {
            current = current.below;
        }
        item.previous = current;
        item.next = current.next;
        current.next.previous = item;
        current.next = item;
        item.height++;
        
        
        Random rand = new Random();
        while (rand.nextInt(2) == 1 && this.listHeight < this.size-1) {
            addLevel(item);

            SkipListSetItem connectingLevel = item;
            while (connectingLevel.above == null) {
                
                connectingLevel = connectingLevel.previous;
            }
            connectingLevel = connectingLevel.above;
            item.above = new SkipListSetItem(e);
            item.above.below = item;
            item.above.previous = connectingLevel;
            item.above.next = connectingLevel.next;
            connectingLevel.next = item.above;
            item.above.next.previous = item.above;

            item.height++;
            item.above.height = item.height;
            item = item.above;
        }

        while (item.below != null) {
            item = item.below;
            while (item.below != null) {
                item.height = item.above.height;
                item = item.below;
            }
            item.height = item.above.height;
        }
        return true;

    }


    // remove method calls the find item method which returns the item to remove, then removes it
    @Override
    public boolean remove(Object o) {
        SkipListSetItem<T> current;
        current = findItem((T)o);

        // if the find method returns head or tail of the skip list
        if(current.previous == null) return false;
        if(current.next == null) return false;
        
            while (current.below != null) {
                current = current.below;
            }
                while(current.above != null){
                    current.previous.next = current.next;
                    current.next.previous = current.previous;
                    current = current.above;
                }
                current.previous.next = current.next;
                current.next.previous = current.previous;
                current = null;
                this.size--;
                return true;
        
    }

    private void addLevel(SkipListSetItem current){
        SkipListSetItem<T> newHead;
        SkipListSetItem<T> newTail;
        newHead = new SkipListSetItem(Integer.MIN_VALUE);
        newTail = new SkipListSetItem(Integer.MAX_VALUE);
        
        if(current.height == this.listHeight){
            this.listHeight++;
            this.head.above = newHead;
            newHead.below = this.head;
            this.tail.above = newTail;
            newTail.below = this.tail;
            newHead.height = listHeight;
            this.head.height = listHeight;
            this.tail.height = listHeight;
            newTail.height = listHeight;
            newHead.next = newTail;
            newTail.previous = newHead;

            this.head = newHead;
            this.tail = newTail;
            
        }

    }

    @Override
    public boolean containsAll(Collection<?> c) {
        boolean found = true;
        for(Iterator iterator = c.iterator(); iterator.hasNext();) {
            found = contains(iterator.next());
            if(found == false) return false;
            
        }
        return found;
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        boolean success = false;
        for(T e : c) {
            success = add(e);

        }
        return success;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean containAll = true;
        Iterator iterator = this.iterator();
        
        while(iterator.hasNext()){
            T lookFor = (T)iterator.next();
            Iterator iterator2 = c.iterator();
            if(!c.contains((Object)lookFor)){
                
                remove(lookFor);
                containAll = false;  
            }
        }
        return containAll;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean success = true;
        Iterator<?> iterator = c.iterator();
        while(iterator.hasNext()) {
            success = remove(iterator.next());
            if(success == false){
                return false;
            }
        }
        return success;
        
    }

    @Override
    public void clear() {
        while(this.head.below != null) this.head = this.head.below;
        while(this.tail.below != null) this.tail = this.tail.below;
        this.head.next = this.tail;
        this.tail.previous = this.head;
        this.listHeight = -1;
        this.size = 0;
    }

    @Override
    public int hashCode() {
        int result = this.head.next.key.hashCode() + size;
        result *= -1;
        result = (41 % 3) * result + (this.head != null ? this.head.hashCode() : 0);
        return result;
    }

    public boolean equals(Collection<?> c) {
        return (this == c) ? true : false;
    }


    

    // can return null
    @Override
    public Comparator<? super T> comparator() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'comparator'");
    }

    // can simply throw UnsupportedOperationException() and do nothing else
    @Override
    public SortedSet<T> subSet(T fromElement, T toElement) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'subSet'");
    }

    // can simply throw UnsupportedOperationException() and do nothing else
    @Override
    public SortedSet<T> headSet(T toElement) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'headSet'");
    }

    // can simply throw UnsupportedOperationException() and do nothing else
    @Override
    public SortedSet<T> tailSet(T fromElement) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'tailSet'");
    }




    @Override
    public T first() {
        SkipListSetItem current = this.head;
        while(current.below != null){
            current = current.below;
        }
        return (T)current.next.key;
    }

    @Override
    public T last() {
        SkipListSetItem current = this.tail;
        while(current.below != null){
            current = current.below;
        }
        return (T) current.previous.key;
    }

    /*public void printList(){
        SkipListSetItem current = this.head;
        SkipListSetItem currentHead = this.head;
        while(current.below != null){
            while(current != null){
                System.out.print(current.key.toString() + " ");
                current = current.next;
            }
            currentHead = currentHead.below;
            current = currentHead;
            System.out.println();
        }
        while(current != null){
            System.out.print(current.key.toString() + " ");
            current = current.next;
        }
    }*/

    public SkipListSet<T> duplicate(){
        SkipListSetItem current = this.head;
        SkipListSet duplicateSkipList = new SkipListSet<>();
        while(current.below != null) current = current.below;
        current = current.next;
        while(current.next != null){
            duplicateSkipList.add(current.key);
            current = current.next;
        }
        return duplicateSkipList;
    }


    // rebalances the list starting from the head
    public void reBalance(){
        SkipListSetItem currentLevel1 = this.head;
        SkipListSetItem connectingLevel = this.head;
        Random rand = new Random();

        
        while (currentLevel1.below != null) {
            currentLevel1 = currentLevel1.below;
        }
        currentLevel1 = currentLevel1.next;

        while (currentLevel1.next != null && currentLevel1.next.next != null) {
            SkipListSetItem current = currentLevel1;

            while (current.above != null) {
                current = current.above;
            }

            while (rand.nextInt(2) == 1 && this.listHeight <= this.size) {
                addLevel(current);
                connectingLevel = current;

                while (connectingLevel.previous != null && connectingLevel.above == null) {
                    connectingLevel = connectingLevel.previous;
                }

                current.above = new SkipListSetItem(current.key);
                current.above.below = current;
                current.above.previous = connectingLevel.above;
                current.above.next = connectingLevel.above.next;
                connectingLevel.above.next = current.above;
                current.above.next.previous = current.above;

                current.height++;
                current.above.height = current.height;
                current = current.above;
            }

            while (current.below != null) {
                current = current.below;
                while (current.below != null) {
                    current.height = current.above.height;
                    current = current.below;
                }
                current.height = current.above.height;
            }

            if (currentLevel1.next != null && currentLevel1.next.next == null) {
                break;
            } else if (currentLevel1.next != null && currentLevel1.next.next != null) {
                currentLevel1 = currentLevel1.next;
            }
        }
        
       
    }



    // SkipListSetIterator method
    private class SkipListSetIterator<T extends Comparable<T>> implements Iterator<T>{

        @Override
        public boolean hasNext() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'hasNext'");
        }

        @Override
        public T next() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'next'");
        }
        
        @Override
        public void remove(){
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'remove'");
        }
    }

}

