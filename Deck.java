import java.util.Random;

/*
    The purpose of this program to create a deck and deal cards
    to player's hands. Hands are also created here.

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/28/2026
*/

public class Deck {
    private Card[] cards = new Card[52];

    public Deck() {
        String suit = "";
        int index = 0;
        for (int i = 1; i <= 4; i++) {
            switch (i) {
                case 1 -> suit = "Hearts";
                case 2 -> suit = "Diamonds";
                case 3 -> suit = "Clubs";
                case 4 -> suit = "Spades";
            }
            for (int v = 2; v < 15; v++) {
                cards[index] = new Card(v, suit);
                index++;
            }
        }
    }

    public void resetDeck() {
        String suit = "";
        int index = 0;
        for (int i = 1; i <= 4; i++) {
            switch (i) {
                case 1 -> suit = "Hearts";
                case 2 -> suit = "Diamonds";
                case 3 -> suit = "Clubs";
                case 4 -> suit = "Spades";
            }
            for (int v = 2; v < 15; v++) {
                cards[index] = new Card(v, suit);
                index++;
            }
        }
    }

    // This method recieves the indexes which the player wants to redraw, and returns the new hand
    public Hand reDrawHand(int[] cardIndexes, Hand h) {
        Card[] handCards = h.getCards();
        for (int i : cardIndexes) {
            while (true) { 
                Random r = new Random();
                int deckIndex = r.nextInt(53);
                if (cards[deckIndex] != null) {
                    handCards[i] = cards[deckIndex];
                    cards[deckIndex] = null;
                    break;
                }
            }
        }
        Hand newHand = new Hand(handCards, h.getOwner());
        newHand.calculateHand();
        return newHand;
    }

    public Hand dealHand(String owner) {
        Card[] handCards = new Card[5];
        int index = 0;

        // Gets random cards from the deck and puts it in the hand.
        while (index < 5) {
            Random r = new Random();
            int deckIndex = r.nextInt(53);
            if (cards[deckIndex] != null) {
                handCards[index] = cards[deckIndex];
                cards[deckIndex] = null;
                index++;
            }
        }
        Hand h = new Hand(handCards, owner);
        h.calculateHand();
        return h;
    }

    public Card[] getCards() {
        return cards;
    }
}
