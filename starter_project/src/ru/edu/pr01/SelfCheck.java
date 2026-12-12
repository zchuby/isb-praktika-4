package ru.edu.pr01;
public class SelfCheck {
    public static void main(String[] args) {
        boolean ok = false;
        try { ok = (OrderCalculator.calculateBase(10,1500.0) == 15000.0 && OrderCalculator.applyDiscount(1000.0,10.0) == 900.0 && OrderCalculator.isValid(10,1000.0,10.0) && !OrderCalculator.isValid(0,1000.0,10.0)); } catch (Exception e) { System.out.println("FAIL exception " + e.getMessage()); }
        System.out.println(ok ? "PASS" : "FAIL  complete TODO methods");
    }
}
