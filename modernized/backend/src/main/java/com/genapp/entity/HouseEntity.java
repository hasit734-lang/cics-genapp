package com.genapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "house")
public class HouseEntity {
    @Id
    @Column(name = "policynumber")
    private Integer policyNumber;

    @Column(name = "propertytype", length = 15)
    private String propertyType;

    @Column(name = "bedrooms")
    private Short bedrooms;

    @Column(name = "insured_value")
    private Integer value;

    @Column(name = "housename", length = 20)
    private String houseName;

    @Column(name = "housenumber", length = 4)
    private String houseNumber;

    @Column(name = "postcode", length = 8)
    private String postcode;

    public Integer getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(Integer policyNumber) { this.policyNumber = policyNumber; }
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }
    public Short getBedrooms() { return bedrooms; }
    public void setBedrooms(Short bedrooms) { this.bedrooms = bedrooms; }
    public Integer getValue() { return value; }
    public void setValue(Integer value) { this.value = value; }
    public String getHouseName() { return houseName; }
    public void setHouseName(String houseName) { this.houseName = houseName; }
    public String getHouseNumber() { return houseNumber; }
    public void setHouseNumber(String houseNumber) { this.houseNumber = houseNumber; }
    public String getPostcode() { return postcode; }
    public void setPostcode(String postcode) { this.postcode = postcode; }
}
