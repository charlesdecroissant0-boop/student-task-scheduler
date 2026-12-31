/**
 * PrimeChecker: A simple program that checks whether a number is prime.
 *
 * A prime number is a natural number greater than 1 that has no positive
 * divisors other than 1 and itself.
 */
public class PrimeChecker {

    /**
     * Returns true if the given number is prime, false otherwise.
     *
     * @param number the number to test
     * @return true if prime, false if not
     */
    public static boolean isPrime(int number) {
        // Numbers less than 2 are not prime
        if (number < 2) {
            return false;
        }

        // Check divisors from 2 up to the square root of the number.
        // If any divisor divides the number evenly, it is not prime.
        int limit = (int) Math.sqrt(number);
        for (int i = 2; i <= limit; i++) {
            if (number % i == 0) {
                return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {
        int[] testNumbers = {2, 3, 4, 17, 18, 29, 97, 100};

        for (int n : testNumbers) {
            if (isPrime(n)) {
                System.out.println(n + " is prime.");
            } else {
                System.out.println(n + " is not prime.");
            }
        }
    }
}
