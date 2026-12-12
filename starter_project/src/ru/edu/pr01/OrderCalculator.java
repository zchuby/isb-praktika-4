package ru.edu.pr01;

import java.util.Locale;
import java.util.Scanner;

public class OrderCalculator {
    public static final int MAX_QUANTITY = 10_000;
    public static final double MAX_PRICE = 5_000_000.0;
    public static final int MAX_DISCOUNT = 30;
    // вариант 4: ставка НДС 25 %
    private static final double VAT_RATE = 25.0;

    public static double calculateBase(int quantity, double price) {
        return quantity * price;
    }

    // сумма после вычитания скидки, скидка задаётся в процентах
    public static double applyDiscount(double baseAmount, double discountPercent) {
        return baseAmount - baseAmount * discountPercent / 100.0;
    }

    // НДС от переданной суммы
    public static double calculateVat(double amount, double vatRatePercent) {
        return amount * vatRatePercent / 100.0;
    }

    // текст первой сработавшей проверки или null, если данные верны
    public static String findError(int quantity, double price, double discount) {
        if (quantity < 1 || quantity > MAX_QUANTITY) return "количество должно быть от 1 до " + MAX_QUANTITY;
        if (!(price > 0) || price > MAX_PRICE) return "цена должна быть больше 0 и не больше " + money(MAX_PRICE);
        if (!(discount >= 0) || discount > MAX_DISCOUNT) return "скидка должна быть от 0 до " + MAX_DISCOUNT + " %";
        return null;
    }

    public static boolean isValid(int quantity, double price, double discount) {
        return findError(quantity, price, discount) == null;
    }

    // сумма с НДС: формула итога написана только здесь
    private static double withVat(double amount) {
        return amount + calculateVat(amount, VAT_RATE);
    }

    // расчёт по строке "количество;цена;скидка" или сообщение об ошибке
    public static String calculate(String line) {
        try {
            String[] parts = splitLine(line);
            int quantity = parseQuantity(parts[0]);
            double price = parsePrice("цена", parts[1]);
            double discount = parsePrice("скидка", parts[2]);
            String error = findError(quantity, price, discount);
            if (error != null) {
                return "Ошибка: " + error + ", расчёт не выполнен";
            }
            double base = calculateBase(quantity, price);
            double afterDiscount = applyDiscount(base, discount);
            double vat = calculateVat(afterDiscount, VAT_RATE);
            String text = "Базовая сумма: " + money(base) + " руб.";
            text = text + "\nСкидка " + money(discount) + " % = " + money(base - afterDiscount) + " руб.";
            text = text + "\nСумма после скидки: " + money(afterDiscount) + " руб.";
            text = text + "\nНДС " + money(VAT_RATE) + " % = " + money(vat) + " руб.";
            text = text + "\nИтого: " + money(withVat(afterDiscount)) + " руб.";
            return text;
        } catch (IllegalArgumentException e) {
            return "Ошибка: " + e.getMessage() + ", расчёт не выполнен";
        }
    }

    private static String[] splitLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("строка пустая, нужно 3 значения");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("нужно 3 значения, получено " + parts.length);
        }
        return parts;
    }

    private static int parseQuantity(String part) {
        String value = part.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("количество не указано");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("количество \"" + value + "\" не целое число");
        }
    }

    private static double parsePrice(String name, String part) {
        String value = part.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " не указана");
        }
        double number;
        try {
            number = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " \"" + value + "\" не число");
        }
        if (Double.isNaN(number) || Double.isInfinite(number)) {
            throw new IllegalArgumentException(name + " \"" + value + "\" не число");
        }
        return number;
    }

    // деньги выводятся в рублях с двумя знаками после запятой
    private static String money(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите количество, цену и скидку в процентах через точку с запятой");
        System.out.println("например 10;1500;10");
        String line = scanner.nextLine();
        System.out.println(calculate(line));
    }
}
