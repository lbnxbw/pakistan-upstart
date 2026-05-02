package com.pakistan.loan.model;

import java.util.List;

public class AddressBook {
    private String name;
    private List<String> phoneNumbers;
    private long lastUpdatedTimestamp;
    public AddressBook(String name, List<String> phoneNumbers, long lastUpdatedTimestamp) {
        this.name = name;
        this.phoneNumbers = phoneNumbers;
        this.lastUpdatedTimestamp = lastUpdatedTimestamp;
    }
}
