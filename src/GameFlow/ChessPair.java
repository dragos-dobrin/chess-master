package GameFlow;

import Utils.Position;

public class ChessPair<K,V> implements Comparable<ChessPair<K,V>> {
    private K key;
    private V value;

    public ChessPair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    void setKey(K key) {
        this.key = key;
    }

    void setValue(V value) {
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public String toString() {
        return key + " - " + value;
    }

    @Override
    public int compareTo(ChessPair<K,V> chessPair) {
        Position pos1 = (Position)this.getKey();
        Position pos2 = (Position)chessPair.getKey();

        return pos1.compareTo(pos2);

    }
}
