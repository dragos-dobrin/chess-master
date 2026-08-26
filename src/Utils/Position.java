package Utils;

public class Position implements Comparable {
    public char x;
    public int y;

    public Position(char x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean equals(Object obj) {
        if (obj instanceof Position) {
            Position compPosition = (Position)obj;
            return x == compPosition.x && y == compPosition.y;
        }
        System.out.println("Position needs to be compared to another position");
        return false;
    }

    public String toString() {
        String posString = "";
        posString += x + "" + y;
        return posString;
    }

    public int compareTo(Object o) {
        Position pos = (Position)o;
        if (y == pos.y) {
            return x - pos.x;
        }
        return y - pos.y;
    }
}
