package com.genapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "commercial")
public class CommercialEntity {
    @Id
    @Column(name = "policynumber")
    private Integer policyNumber;

    @Column(name = "requestdate", length = 26)
    private String requestDate;

    @Column(name = "startdate")
    private LocalDate startDate;

    @Column(name = "renewaldate")
    private LocalDate renewalDate;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "zipcode", length = 8)
    private String zipcode;

    @Column(name = "latituden", length = 11)
    private String latitudeN;

    @Column(name = "longitudew", length = 11)
    private String longitudeW;

    @Column(name = "customer", length = 255)
    private String customer;

    @Column(name = "propertytype", length = 255)
    private String propertyType;

    @Column(name = "fireperil")
    private Short firePeril;

    @Column(name = "firepremium")
    private Integer firePremium;

    @Column(name = "crimeperil")
    private Short crimePeril;

    @Column(name = "crimepremium")
    private Integer crimePremium;

    @Column(name = "floodperil")
    private Short floodPeril;

    @Column(name = "floodpremium")
    private Integer floodPremium;

    @Column(name = "weatherperil")
    private Short weatherPeril;

    @Column(name = "weatherpremium")
    private Integer weatherPremium;

    @Column(name = "status")
    private Short status;

    @Column(name = "rejectionreason", length = 255)
    private String rejectionReason;

    public Integer getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(Integer policyNumber) { this.policyNumber = policyNumber; }
    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getRenewalDate() { return renewalDate; }
    public void setRenewalDate(LocalDate renewalDate) { this.renewalDate = renewalDate; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getZipcode() { return zipcode; }
    public void setZipcode(String zipcode) { this.zipcode = zipcode; }
    public String getLatitudeN() { return latitudeN; }
    public void setLatitudeN(String latitudeN) { this.latitudeN = latitudeN; }
    public String getLongitudeW() { return longitudeW; }
    public void setLongitudeW(String longitudeW) { this.longitudeW = longitudeW; }
    public String getCustomer() { return customer; }
    public void setCustomer(String customer) { this.customer = customer; }
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }
    public Short getFirePeril() { return firePeril; }
    public void setFirePeril(Short firePeril) { this.firePeril = firePeril; }
    public Integer getFirePremium() { return firePremium; }
    public void setFirePremium(Integer firePremium) { this.firePremium = firePremium; }
    public Short getCrimePeril() { return crimePeril; }
    public void setCrimePeril(Short crimePeril) { this.crimePeril = crimePeril; }
    public Integer getCrimePremium() { return crimePremium; }
    public void setCrimePremium(Integer crimePremium) { this.crimePremium = crimePremium; }
    public Short getFloodPeril() { return floodPeril; }
    public void setFloodPeril(Short floodPeril) { this.floodPeril = floodPeril; }
    public Integer getFloodPremium() { return floodPremium; }
    public void setFloodPremium(Integer floodPremium) { this.floodPremium = floodPremium; }
    public Short getWeatherPeril() { return weatherPeril; }
    public void setWeatherPeril(Short weatherPeril) { this.weatherPeril = weatherPeril; }
    public Integer getWeatherPremium() { return weatherPremium; }
    public void setWeatherPremium(Integer weatherPremium) { this.weatherPremium = weatherPremium; }
    public Short getStatus() { return status; }
    public void setStatus(Short status) { this.status = status; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
