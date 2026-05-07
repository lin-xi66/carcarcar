package com.carrental.backend.vo;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BranchVO {

    private static final Pattern CITY_PATTERN     = Pattern.compile("^([^市]+市)");
    private static final Pattern DISTRICT_PATTERN = Pattern.compile("市(.{1,6}?(?:新区|区|县|镇))");

    private final Integer id;
    private final String  location;
    private final String  city;
    private final String  district;
    private final Double  lat;
    private final Double  lng;

    public BranchVO(Integer id, String location, Double lat, Double lng) {
        this.id       = id;
        this.location = location;
        this.lat      = lat;
        this.lng      = lng;
        this.city     = parseCity(location);
        this.district = parseDistrict(location);
    }

    private static String parseCity(String loc) {
        if (loc == null) return "未知城市";
        Matcher m = CITY_PATTERN.matcher(loc);
        return m.find() ? m.group(1) : loc;
    }

    private static String parseDistrict(String loc) {
        if (loc == null) return "其他";
        Matcher m = DISTRICT_PATTERN.matcher(loc);
        return m.find() ? m.group(1) : "其他";
    }

    public Integer getId()       { return id; }
    public String  getLocation() { return location; }
    public String  getCity()     { return city; }
    public String  getDistrict() { return district; }
    public Double  getLat()      { return lat; }
    public Double  getLng()      { return lng; }
}
