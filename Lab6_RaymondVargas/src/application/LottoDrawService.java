package application;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Hashtable;

public class LottoDrawService {

    private static final int MIN_ALLOWED = 0;
    private static final int MAX_ALLOWED = 100;
    private final SecureRandom secureRandom = new SecureRandom();

    public String validateInputs(int min, int max, int quantity) {
        if (min < MIN_ALLOWED || max > MAX_ALLOWED) {
            return "Minimum and maximum numbers must be between 0 and 100.";
        }
        if (min > max) {
            return "Minimum number cannot be greater than maximum number.";
        }
        int rangeSize = max - min + 1;
        if (quantity <= 0 || quantity > rangeSize) {
            return "Quantity of balls must be between 1 and " + rangeSize + " for this range.";
        }
        return null;
    }

    public String generateSortedRun(int min, int max, int quantity) {
        Hashtable<Integer, Boolean> pickedTable = new Hashtable<>();
        int[] drawn = new int[quantity];
        int bound = max - min + 1;
        int index = 0;

        while (index < quantity) {
            int candidate = secureRandom.nextInt(bound) + min;
            if (!pickedTable.containsKey(candidate)) {
                pickedTable.put(candidate, Boolean.TRUE);
                drawn[index++] = candidate;
            }
        }

        Arrays.sort(drawn);

        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < drawn.length; i++) {
            if (i > 0) {
                formatted.append(", ");
            }
            formatted.append(drawn[i]);
        }
        return formatted.toString();
    }
}