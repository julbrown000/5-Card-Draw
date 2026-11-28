public class Main {
    public static void main(String[] args) {
        Deck myDeck = new Deck();
        
        Hand myHand = myDeck.dealHand("John");
        System.out.println(myHand);
        
        int[] redraw = {1, 3, 2};
        myHand = myDeck.reDrawHand(redraw, myHand);
        System.out.println(myHand);
    }
}
