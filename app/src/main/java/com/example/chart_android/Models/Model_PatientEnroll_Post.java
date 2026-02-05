package com.example.chart_android.Models;

public class Model_PatientEnroll_Post {

    public Model_PatientEnroll_Post(int page, int limit) {
        this.page = page;
        this.limit = limit;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int page;
    public int limit;

}
