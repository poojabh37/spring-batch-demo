package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "CUSTOMER_INFO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer {

    @Id
    @Column(name = "CUSTOMER_ID")
    private int id;

    @Column(name = "CUSTOMER_FIRST_NAME")
    private String firstName;

    @Column(name = "CUSTOMER_LAST_NAME")
    private String lastName;

    @Column(name = "CUSTOMER_EMAIL")
    private String email;

    @Column(name = "CUSTOMER_GENDER")
    private String gender;

    @Column(name = "CUSTOMER_CONTACT")
    private String contactNo;

    @Column(name = "CUSTOMER_COUNTRY")
    private String country;

    @Column(name = "CUSTOMER_DOB")
    private String dob;
}