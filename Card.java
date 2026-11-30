/*
    The purpose of this program is to create the basic Card object
    which will be used by the rest of the program

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/28/2026
*/

public class Card {

    // 2-10 values are the number of the card.
    // value 11 is jack, 12 is queen, 13 is king, 14 is ace.
    private final int value;
    private final String suit;

    public Card(int value, String suit) {
        this.value = value;
        this.suit = suit;
    }

    public String getSuit() {
        return suit;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        String name = "";
        switch (value) {
            case 11 -> name += "Jack";
            case 12 -> name += "Queen";
            case 13 -> name += "King";
            case 14 -> name += "Ace";
            default -> name += Integer.toString(value);
        }
        name += " of " + suit;
        return name;
    }
}
