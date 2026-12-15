package com.echo.model;

public class Item {
    private final int id;
    private final String name, type, category, location, status;

    public Item(int id, String name, String type, String category, String location, String status) {
        this.id=id; this.name=name; this.type=type; this.category=category; this.location=location; this.status=status;
    }
    public int getId(){return id;}
    public String getName(){return name;}
    public String getType(){return type;}
    public String getCategory(){return category;}
    public String getLocation(){return location;}
    public String getStatus(){return status;}
}
