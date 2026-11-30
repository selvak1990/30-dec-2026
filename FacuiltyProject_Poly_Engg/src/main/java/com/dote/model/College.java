package com.dote.model;
public class College
{
private String code;
private String name;
private String url;

public College(String code, String name, String url) 
{
    this.code = code;
    this.name = name;
    this.url = url;
}

public String code() { return code; }
public String name() { return name; }
public String url()  { return url; }

public String safeFileName() 
{
    return code + "_" + name.replaceAll("[^a-zA-Z0-9]", "_") + ".xlsx";

}
}
