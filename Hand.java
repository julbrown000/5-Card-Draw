/*
    The purpose of this program to keep track of each player's cards
    in "hands", the strength of the hand will also be evaluated here.

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/29/2026
*/

public class Hand {
    private final Card[] cards;

    private String handType;

    // Strength is based on handType used to compare hands
    private int strength;

    public Hand(Card[] cards) {
        // It's valuable to organize the cards in ascending order for checking the strength of the hand later.
        Card[] organizedCards = new Card[5];
        int lowestValueIndex = 0;
        for (int i = 1; i < 5; i++) {
            if (cards[lowestValueIndex].getValue() > cards[i].getValue()) {
                lowestValueIndex = i;
            }
        }
        organizedCards[0] = cards[lowestValueIndex];
        cards[lowestValueIndex] = new Card(0, "EMPTY");
        int nextLowestIndex = 1;

        for (int i = 0; i < 13; i++) {
            for (int v = 0; v < 5; v++) {
                if (organizedCards[0].getValue() + i == cards[v].getValue()) {
                    organizedCards[nextLowestIndex] = cards[v];
                    cards[v] = new Card(0, "EMPTY");
                    nextLowestIndex++;
                }
            }
        }

        this.cards = organizedCards;
    }

    public Card[] getCards() {
        return cards;
    }

    public String getHandType() {
        return handType;
    }

    @Override 
    public String toString() {
        String text = handType + "\n";
        int i = 0;
        for (Card card : cards) {
            i++;
            text += i + ". "  + card.toString() + "\n";
        }
        text = text.substring(0, text.length());
        return text;
    }

    public void calculateHand() {
        boolean pair = false;
        boolean twoPair = false;
        boolean threeOfAKind = false;
        boolean fullHouse = false;
        boolean fourOfAKind = false;

        boolean straight = false;
        boolean flush = false;

        for (int i = 0; i < 4; i++) {
            if (cards[i].getValue() == cards[i + 1].getValue()) {
                pair = true;
                break;
            }
        }

        // if there is no pair, theres no point in checking for twoPair - fourOfAKind.
        // if there is a pair, it's impossible for there to be a straight or a flush with only 5 cards and one deck.
        if (pair) {
            // If theres a pair that doesn't have the same value of the first one, it's a two pair.
            int pairValue = 0;
            for (int i = 0; i < 4; i++) {
                if (cards[i].getValue() == cards[i + 1].getValue()) {
                    pairValue = cards[i].getValue();
                }
            }
            for (int i = 0; i < 4; i++) {
                if (cards[i].getValue() == cards[i + 1].getValue() && cards[i].getValue() != pairValue) {
                    twoPair = true;
                }
            }

            // Same logic as a pair, but 3 numbers matching.
            for (int i = 0; i < 3; i++) {
                    if (cards[i].getValue() == cards[i + 1].getValue() && 
                        cards[i].getValue() == cards[i + 2].getValue()) {
                    threeOfAKind = true;
                }
            }

            // Same logic as a pair, but 4 numbers matching.
            if (threeOfAKind) {
                for (int i = 0; i < 2; i++) {
                        if (cards[i].getValue() == cards[i + 1].getValue() && 
                            cards[i].getValue() == cards[i + 2].getValue() && 
                            cards[i].getValue() == cards[i + 3].getValue()) {
                        fourOfAKind = true;
                    }
                }
            }

            if (threeOfAKind && twoPair) {
                fullHouse = true;
            }

        } else {
            int lowestValue = cards[0].getValue();

            // Starting with the lowest value + 1, the loop checks for a value "i" higher than the lowest.
            // If there are 5 cards each one higher than the last, it makes a straight.
            if (lowestValue + 1 == cards[1].getValue() &&
                    lowestValue + 2 == cards[2].getValue() && 
                    lowestValue + 3 == cards[3].getValue() &&
                    lowestValue + 4 == cards[4].getValue()) {
                straight = true;
            }

            // Aces are valued at 14, but can still form a Ace through 5 straight, so this has its own check.
            // Since aces are the highest value, if there is one it will always be at the last index.
            if (cards[4].getValue() == 14 && lowestValue == 2 &&
                    lowestValue + 1 == cards[1].getValue() && 
                    lowestValue + 2 == cards[2].getValue() && 
                    lowestValue + 3 == cards[3].getValue()) {
                straight = true;
            }

            // Finds the suit of the first card and checks if the rest are the same
            String suit = cards[0].getSuit();
            for (int i = 1; i < 5; i++) {
                if (!cards[i].getSuit().equals(suit)) {
                    break;
                } else if (i == 4) {
                    flush = true;
                }
            }
        }

        if (straight && flush) {
            handType = "Straight Flush";
            strength = 8;
        } else if (fourOfAKind) {
            handType = "Four of a Kind";
            strength = 7;
        } else if (fullHouse) {
            handType = "Full House";
            strength = 6;
        } else if (flush) {
            handType = "Flush";
            strength = 5;
        } else if (straight) {
            handType = "Straight";
            strength = 4;
        } else if (threeOfAKind) {
            handType = "Three of a Kind";
            strength = 3;
        } else if (twoPair) {
            handType = "Two Pair";
            strength = 2;
        } else if (pair) {
            handType = "Pair";
            strength = 1;
        } else {
            handType = "High Card";
            strength = 0;
        }
    }

    public int compareTo(Hand other) {
        if (strength > other.strength) {
            return 1;
        } else if (strength < other.strength) {
            return -1;
        } 
        return 0;
    }
}
