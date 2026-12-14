package com.genapp.config;

import com.genapp.entity.*;
import com.genapp.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataSeeder implements ApplicationRunner {
    public static final String DEFAULT_PASS_HASH = "5732fec825535eeafb8fac50fee3a8aa";

    private final CustomerRepository customerRepo;
    private final CustomerSecureRepository customerSecureRepo;
    private final PolicyRepository policyRepo;
    private final MotorRepository motorRepo;
    private final EndowmentRepository endowmentRepo;
    private final HouseRepository houseRepo;
    private final CommercialRepository commercialRepo;

    public DataSeeder(
            CustomerRepository customerRepo,
            CustomerSecureRepository customerSecureRepo,
            PolicyRepository policyRepo,
            MotorRepository motorRepo,
            EndowmentRepository endowmentRepo,
            HouseRepository houseRepo,
            CommercialRepository commercialRepo) {
        this.customerRepo = customerRepo;
        this.customerSecureRepo = customerSecureRepo;
        this.policyRepo = policyRepo;
        this.motorRepo = motorRepo;
        this.endowmentRepo = endowmentRepo;
        this.houseRepo = houseRepo;
        this.commercialRepo = commercialRepo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (customerRepo.count() > 0) {
            return;
        }

        seedCustomer(1, "Andrew", "Pandy", "1950-07-11", "", "34", "PI101OO", "01962 811234", "07799 123456", "A.Pandy@beebhouse.com");
        seedCustomer(2, "Scott", "Tracey", "1965-09-30", "Tracey Island", "1", "TB14TV", "001 911911", "", "REFROOM@TBHOLDINGS.COM");
        seedCustomer(3, "John", "Noakes", "1934-03-06", "", "70", "HX116BP", "0207 325656", "09008 329855", "Noaksey@beebhouse.com");
        seedCustomer(4, "Louis", "Pug", "1969-09-06", "Picnic Basket", "21", "PP159DD", "0208 344344", "", "");
        seedCustomer(5, "Graham", "Cuthbert", "1967-01-03", "", "55", "TR68BK", "0208 344344", "01101 499787", "A.Cut@CG.co.uk");
        seedCustomer(6, "Brian", "Cant", "1933-07-12", "", "58", "IP221PL", "01855 122134", "", "CANT@beebhouse.com");
        seedCustomer(7, "Troy", "Tempest", "1964-10-04", "The Ray", "48", "ST106RY", "", "", "TROYT@BUSCOMM.COM");
        seedCustomer(8, "Johnny", "Morris", "1961-06-20", "", "72", "BS83HA", "0345 245245", "0345 245245", "JM@ZOOLAND.CO.UK");
        seedCustomer(9, "Micky", "Murphy", "1966-01-03", "", "51", "CA316RN", "", "", "");
        seedCustomer(10, "Susan", "Stranks", "1938-12-02", "", "68", "W1A4WW", "0207 845845", "", "");

        // Motor policies: 1 (cust 2), 2 (cust 10), 3 (cust 5)
        seedPolicy(1, 2, "2011-05-11", "2012-05-10", "M", "2011-05-11 17:12:17.000000");
        seedMotor(1, "FORD", "KA", 8500, "LL60LOO", "ORANGE", (short) 1000, "1999-07-19", 450, 0);

        seedPolicy(2, 10, "2011-10-31", "2012-10-30", "M", "2011-10-31 10:22:46.000000");
        seedMotor(2, "VOLKSWAGEN", "BEETLE", 600, "A567WWR", "PURPLE", (short) 1200, "1968-10-31", 700, 1);

        seedPolicy(3, 5, "2011-09-08", "2012-09-07", "M", "2011-09-08 13:14:45.000000");
        seedMotor(3, "DENNIS", "ENGINE", 23500, "FIRE1", "RED", (short) 5000, "1973-05-13", 2850, 12);

        // Endowment policies: 4 (cust 8), 5 (cust 3)
        seedPolicy(4, 8, "2011-08-05", "2012-08-04", "E", "2011-08-05 10:45:19.000000");
        seedEndowment(4, "Y", "Y", "N", "LIONTMR", (short) 5, 12500, "J. MORRIS");

        seedPolicy(5, 3, "2011-10-01", "2012-09-30", "E", "2011-10-01 09:31:22.000000");
        seedEndowment(5, "N", "N", "N", "SHEPPA", (short) 10, 50000, "Shep");

        // House policies: 6 (cust 4), 7 (cust 6 - fixed from db2cre.jcl quirk), 8 (cust 9)
        seedPolicy(6, 4, "2011-09-01", "2011-12-31", "H", "2011-09-01 22:32:42.000000");
        seedHouse(6, "HOUSE", (short) 5, 1500000, "", "5", "SO211UP");

        seedPolicy(7, 6, "2011-10-05", "2012-10-04", "H", "2011-10-09 16:50:00.000000");
        seedHouse(7, "FARM", (short) 8, 3750000, "HOME FARM", "4", "SO529ED");

        seedPolicy(8, 9, "2011-08-12", "2012-08-11", "H", "2011-08-12 11:11:01.000000");
        seedHouse(8, "FLAT", (short) 1, 260000, "", "12b", "E15WW");

        // Commercial policies: 9 (cust 5), 10 (cust 1)
        seedPolicy(9, 5, "2011-09-23", "2012-09-22", "C", "2011-09-23 17:00:44.000000");
        seedCommercial(9, "2011-07-17 13:13:09.000000", "2011-08-01", "2011-07-30",
                "TURF MOOR", "BB104BX", "53.78847", "-2.230325", "Burnley Football Club", "STADIUM",
                (short) 1, 44000, (short) 2, 25000, (short) 3, 15000, (short) 4, 6000, (short) 1, "ACTIVE");

        seedPolicy(10, 1, "2011-08-22", "2012-08-21", "C", "2011-08-22 12:13:01.000000");
        seedCommercial(10, "2011-08-23 10:44:34.000000", "2011-08-25", "2011-08-24",
                "HURSLEY PARK", "SO212JN", "51.026701", "-1.398903", "IBM", "OFFICES",
                (short) 3, 8000, (short) 3, 25000, (short) 5, 2000, (short) 4, 5000, (short) 1, "ACTIVE");
    }

    private void seedCustomer(int num, String first, String last, String dob,
                              String houseName, String houseNumber, String postcode,
                              String phoneHome, String phoneMobile, String email) {
        CustomerEntity c = new CustomerEntity();
        c.setCustomerNumber(num);
        c.setFirstName(first);
        c.setLastName(last);
        c.setDateOfBirth(LocalDate.parse(dob));
        c.setHouseName(houseName);
        c.setHouseNumber(houseNumber);
        c.setPostcode(postcode);
        c.setPhoneHome(phoneHome);
        c.setPhoneMobile(phoneMobile);
        c.setEmailAddress(email);
        customerRepo.save(c);

        CustomerSecureEntity sec = new CustomerSecureEntity();
        sec.setCustomerNumber(num);
        sec.setCustomerPass(DEFAULT_PASS_HASH);
        sec.setStateIndicator("N");
        sec.setPassChanges(0);
        customerSecureRepo.save(sec);
    }

    private void seedPolicy(int policyNum, int custNum, String issue, String expiry, String type, String lastChanged) {
        PolicyEntity p = new PolicyEntity();
        p.setPolicyNumber(policyNum);
        p.setCustomerNumber(custNum);
        p.setIssueDate(LocalDate.parse(issue));
        p.setExpiryDate(LocalDate.parse(expiry));
        p.setPolicyType(type);
        p.setLastChanged(lastChanged);
        p.setBrokerId(0);
        p.setBrokersReference("");
        p.setPayment(0);
        p.setCommission((short) 0);
        policyRepo.save(p);
    }

    private void seedMotor(int policyNum, String make, String model, int value, String reg,
                           String colour, short cc, String yom, int premium, int accidents) {
        MotorEntity m = new MotorEntity();
        m.setPolicyNumber(policyNum);
        m.setMake(make);
        m.setModel(model);
        m.setValue(value);
        m.setRegNumber(reg);
        m.setColour(colour);
        m.setCc(cc);
        m.setYearOfManufacture(LocalDate.parse(yom));
        m.setPremium(premium);
        m.setAccidents(accidents);
        motorRepo.save(m);
    }

    private void seedEndowment(int policyNum, String withProfits, String equities, String managedFund,
                               String fundName, short term, int sumAssured, String lifeAssured) {
        EndowmentEntity e = new EndowmentEntity();
        e.setPolicyNumber(policyNum);
        e.setWithProfits(withProfits);
        e.setEquities(equities);
        e.setManagedFund(managedFund);
        e.setFundName(fundName);
        e.setTerm(term);
        e.setSumAssured(sumAssured);
        e.setLifeAssured(lifeAssured);
        endowmentRepo.save(e);
    }

    private void seedHouse(int policyNum, String propertyType, short bedrooms, int value,
                           String houseName, String houseNumber, String postcode) {
        HouseEntity h = new HouseEntity();
        h.setPolicyNumber(policyNum);
        h.setPropertyType(propertyType);
        h.setBedrooms(bedrooms);
        h.setValue(value);
        h.setHouseName(houseName);
        h.setHouseNumber(houseNumber);
        h.setPostcode(postcode);
        houseRepo.save(h);
    }

    private void seedCommercial(int policyNum, String reqDate, String start, String renewal,
                                String address, String zipcode, String lat, String lon,
                                String customer, String propType,
                                short firePeril, int firePrem, short crimePeril, int crimePrem,
                                short floodPeril, int floodPrem, short weatherPeril, int weatherPrem,
                                short status, String rejReason) {
        CommercialEntity c = new CommercialEntity();
        c.setPolicyNumber(policyNum);
        c.setRequestDate(reqDate);
        c.setStartDate(LocalDate.parse(start));
        c.setRenewalDate(LocalDate.parse(renewal));
        c.setAddress(address);
        c.setZipcode(zipcode);
        c.setLatitudeN(lat);
        c.setLongitudeW(lon);
        c.setCustomer(customer);
        c.setPropertyType(propType);
        c.setFirePeril(firePeril);
        c.setFirePremium(firePrem);
        c.setCrimePeril(crimePeril);
        c.setCrimePremium(crimePrem);
        c.setFloodPeril(floodPeril);
        c.setFloodPremium(floodPrem);
        c.setWeatherPeril(weatherPeril);
        c.setWeatherPremium(weatherPrem);
        c.setStatus(status);
        c.setRejectionReason(rejReason);
        commercialRepo.save(c);
    }
}
