package com.dote.model;
public class Faculty
{
private String id;
private String name;
private String department;
private String completion;
private String status;
private String statusType;

public Faculty (String id, String name, String department,
               String completion, String status, String statusType) {
    this.id = id;
    this.name = name;
    this.department = department;
    this.completion = completion;
    this.status = status;
    this.statusType = statusType;
}

public String[] toRow() {
    return new String[]{id, name, department, completion, status, statusType};
}
}
