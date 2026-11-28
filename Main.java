public class Main {
    public static void main(String[] args) {
        Card[] myCards = new Card[5];
        myCards[0] = new Card(4, "Hearts");
        myCards[2] = new Card(14, "Hearts");
        myCards[1] = new Card(6, "Hearts");
        myCards[4] = new Card(7, "Hearts");
        myCards[3] = new Card(8, "Hearts");
        
        Hand myHand = new Hand(myCards, "John");
        for (Card card : myHand.getCards()) {
            System.out.println(card);
        }

        myHand.calculateHand();
        System.out.println(myHand.getHandType());
    }
}
