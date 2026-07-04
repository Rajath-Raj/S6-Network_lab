import java.util.Scanner;

class CRC {

    static String xorOperation(String a, String b) {
        String result = "";

        for (int i = 1; i < b.length(); i++) {
            if (a.charAt(i) == b.charAt(i))
                result += "0";
            else
                result += "1";
        }

        return result;
    }

    static String performDivision(String data, String generator) {

        int genLength = generator.length();

        String temp = data.substring(0, genLength);

        int currentIndex = genLength;

        while (currentIndex < data.length()) {

            if (temp.charAt(0) == '1') {
                temp = xorOperation(generator, temp) + data.charAt(currentIndex);
            } else {
                String zeros = "0".repeat(genLength);
                temp = xorOperation(zeros, temp) + data.charAt(currentIndex);
            }

            currentIndex++;
        }

        if (temp.charAt(0) == '1') {
            temp = xorOperation(generator, temp);
        } else {
            String zeros = "0".repeat(genLength);
            temp = xorOperation(zeros, temp);
        }

        return temp;
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Data bits: ");
        String data = sc.nextLine();

        System.out.print("Enter Genera  tor bits: ");
        String generator = sc.nextLine();

        String appendedData = data + "0".repeat(generator.length() - 1);

        String remainder = performDivision(appendedData, generator);

        String transmittedData = data + remainder;

        System.out.println("CRC Remainder: " + remainder);
        System.out.println("Transmitted Data: " + transmittedData);

        sc.close();
    }
}