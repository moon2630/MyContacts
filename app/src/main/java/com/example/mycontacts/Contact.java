package com.example.mycontacts;

public class Contact {
    private int id;
    private String name;
    private String surname;
    private String phoneNumber;
    private String company;
    private String email;
    private String address;
    private String birthday;
    private String note;
    private String imagePath;
    private String saveDate;
    private String emoji;
    private boolean isFavorite;

    private String countryCode;

    private String countryName;

    public Contact(int id, String name, String surname, String phoneNumber, String company, String email, String address, String birthday, String note, String imagePath, String saveDate, String emoji, boolean isFavorite, String countryCode, String countryName) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.company = company;
        this.email = email;
        this.address = address;
        this.birthday = birthday;
        this.note = note;
        this.imagePath = imagePath;
        this.saveDate = saveDate;
        this.emoji = emoji;
        this.isFavorite = isFavorite;
        this.countryCode = countryCode;
        this.countryName = countryName;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }
    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getBirthday() { return birthday; }
    public void setBirthday(String birthday) { this.birthday = birthday; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getSaveDate() { return saveDate; }
    public void setSaveDate(String saveDate) { this.saveDate = saveDate; }
    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }

    // Method to get full name for display
    public String getFullName() {
        String fullName = name != null ? name.trim() : "";
        if (surname != null && !surname.trim().isEmpty()) {
            fullName = fullName.isEmpty() ? surname.trim() : fullName + " " + surname.trim();
        }
        return fullName.isEmpty() ? "?" : fullName;
    }
}