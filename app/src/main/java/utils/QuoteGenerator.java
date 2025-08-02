package utils;


import java.util.Random;

public class QuoteGenerator {
    private static final String[] MOTIVATIONAL_QUOTES = {
            "The secret of getting ahead is getting started.",
            "Don't watch the clock; do what it does. Keep going.",
            "Believe you can and you're halfway there.",
            "It always seems impossible until it's done.",
            "You are never too old to set another goal or to dream a new dream.",
            "The future depends on what you do today.",
            "You don't have to be great to start, but you have to start to be great.",
            "What you do today can improve all your tomorrows.",
            "Start where you are. Use what you have. Do what you can.",
            "Small steps every day lead to big results."
    };

    public static String getRandomQuote() {
        Random random = new Random();
        return MOTIVATIONAL_QUOTES[random.nextInt(MOTIVATIONAL_QUOTES.length)];
    }
}