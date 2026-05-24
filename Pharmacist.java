package models;

public class Pharmacist extends User {

    public Pharmacist(String username, String password) {
        super(username, password);
    }

    @Override
    public void menu() {
        System.out.println("Pharmacist Menu");
    }
}