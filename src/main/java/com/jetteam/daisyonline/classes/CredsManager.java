package com.jetteam.daisyonline.classes;


/***/
public final class CredsManager {
    /* Variables */
    private String namespace, address, username, password;

    /** Constructor */
    public CredsManager(String name, String address, String username, String password) {
        this.namespace = name;
        this.address = address;
        this.username = username;
        this.password = password;
    }

    public boolean isNonStandart() { return address.contains("av3715"); }

    public boolean isVAlid() {
        return address != null && username != null && password != null && address.length() != 0 && username.length() != 0;
    }

    public String getNamespace() { return namespace; }
    public void setNamespace(String namespace) { this.namespace = namespace; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
