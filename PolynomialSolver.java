import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;

public class PolynomialSolver {

    public static void main(String[] args) {
        try {
            // Parse JSON
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(new FileReader("input.json"));

            JSONObject keysObject = (JSONObject) jsonObject.get("keys");
            int n = Integer.parseInt(keysObject.get("n").toString());
            int k = Integer.parseInt(keysObject.get("k").toString());

            // Collect all integer keys (ignoring "keys" field)
            List<Integer> keyList = new ArrayList<>();
            for (Object key : jsonObject.keySet()) {
                if (!key.equals("keys")) {
                    keyList.add(Integer.parseInt((String) key));
                }
            }

            // Sort keys numerically and take first k
            Collections.sort(keyList);
            List<BigInteger> x = new ArrayList<>();
            List<BigInteger> y = new ArrayList<>();

            for (int i = 0; i < k; i++) {
                String keyStr = String.valueOf(keyList.get(i));
                JSONObject point = (JSONObject) jsonObject.get(keyStr);

                int base = Integer.parseInt(point.get("base").toString());
                String valueStr = point.get("value").toString();

                BigInteger xVal = new BigInteger(keyStr);
                BigInteger yVal = new BigInteger(valueStr, base);

                x.add(xVal);
                y.add(yVal);
            }

            BigInteger secret = lagrangeInterpolationAtZero(x, y);
            System.out.println("The secret (f(0)) is: " + secret);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static BigInteger lagrangeInterpolationAtZero(List<BigInteger> x, List<BigInteger> y) {
        BigInteger result = BigInteger.ZERO;
        int k = x.size();

        for (int j = 0; j < k; j++) {
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int m = 0; m < k; m++) {
                if (m != j) {
                    numerator = numerator.multiply(x.get(m).negate()); // (0 - x_m)
                    denominator = denominator.multiply(x.get(j).subtract(x.get(m))); // (x_j - x_m)
                }
            }

            BigInteger term = y.get(j).multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }
}
