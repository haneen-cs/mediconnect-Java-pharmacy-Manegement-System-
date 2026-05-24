package models;

public class Customer extends User {

    public Customer(String username, String password) {
        super(username, password);
    }

    @Override
    public void menu() {
        System.out.println("Customer Menu");
    }
}