package com.example.chart_android.Models;

public class Model_DoctorList {
    public String doctorName;
    public String speciality;
    public String address;

    public Model_DoctorList(String doctorName, String speciality, String address) {
        this.doctorName = doctorName;
        this.speciality = speciality;
        this.address = address;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getSpeciality() {
        return speciality;
    }

    public void setSpeciality(String speciality) {
        this.speciality = speciality;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
