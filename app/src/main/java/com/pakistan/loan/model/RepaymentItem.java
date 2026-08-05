package com.pakistan.loan.model;

public class RepaymentItem {
    private int period;
    private String totalAmount;
    private String principal;
    private String interest;

    public RepaymentItem(int period, String totalAmount, String principal, String interest) {
        this.period = period;
        this.totalAmount = totalAmount;
        this.principal = principal;
        this.interest = interest;
    }

    public int getPeriod() { return period; }
    public String getTotalAmount() { return totalAmount; }
    public String getPrincipal() { return principal; }
    public String getInterest() { return interest; }
}