import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameAvailabilityChecker {

    // username -> userId
    private final ConcurrentHashMap<String, Integer> userMap;

    // username -> attempt frequency
    private final ConcurrentHashMap<String, AtomicInteger> attemptCount;

    public UsernameAvailabilityChecker() {
        userMap = new ConcurrentHashMap<>();
        attemptCount = new ConcurrentHashMap<>();
    }

    // Register a user (simulate existing users)
    public void registerUser(String username, int userId) {
        userMap.put(username.toLowerCase(), userId);
    }

    // Check availability in O(1)
    public boolean checkAvailability(String username) {
        username = username.toLowerCase();

        // Track attempt frequency
        attemptCount.putIfAbsent(username, new AtomicInteger(0));
        attemptCount.get(username).incrementAndGet();

        return !userMap.containsKey(username);
    }

    // Suggest alternatives if username is taken
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        username = username.toLowerCase();

        if (!userMap.containsKey(username)) {
            suggestions.add(username);
            return suggestions;
        }

        int suffix = 1;

        while (suggestions.size() < 5) {
            String suggestion = username + suffix;
            if (!userMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
            suffix++;
        }

        // Try replacing underscore with dot
        if (username.contains("_")) {
            String dotVersion = username.replace("_", ".");
            if (!userMap.containsKey(dotVersion)) {
                suggestions.add(dotVersion);
            }
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {
        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, AtomicInteger> entry : attemptCount.entrySet()) {
            if (entry.getValue().get() > max) {
                max = entry.getValue().get();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + max + " attempts)";
    }

    // Simple main method to test
    public static void main(String[] args) {
        UsernameAvailabilityChecker checker = new UsernameAvailabilityChecker();

        // Existing users
        checker.registerUser("john_doe", 1);
        checker.registerUser("admin", 2);

        System.out.println(checker.checkAvailability("john_doe"));   // false
        System.out.println(checker.checkAvailability("jane_smith")); // true

        System.out.println(checker.suggestAlternatives("john_doe"));

        // Simulate multiple attempts
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");

        System.out.println("Most attempted: " + checker.getMostAttempted());
    }
}
