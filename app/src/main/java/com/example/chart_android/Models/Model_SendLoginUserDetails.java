package com.example.chart_android.Models;

import android.os.Parcel;
import android.os.Parcelable;

public class Model_SendLoginUserDetails implements Parcelable {

    public String user_name;
    public String password;
    public Integer access_code;

    public Model_SendLoginUserDetails(String user_name, String password, Integer access_code) {
        this.user_name = user_name;
        this.password = password;
        this.access_code = access_code;
    }

    protected Model_SendLoginUserDetails(Parcel in) {
        user_name = in.readString();
        password = in.readString();
        if (in.readByte() == 0) {
            access_code = null;
        } else {
            access_code = in.readInt();
        }
    }

    public static final Creator<Model_SendLoginUserDetails> CREATOR = new Creator<Model_SendLoginUserDetails>() {
        @Override
        public Model_SendLoginUserDetails createFromParcel(Parcel in) {
            return new Model_SendLoginUserDetails(in);
        }

        @Override
        public Model_SendLoginUserDetails[] newArray(int size) {
            return new Model_SendLoginUserDetails[size];
        }
    };

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getAccess_code() {
        return access_code;
    }

    public void setAccess_code(Integer access_code) {
        this.access_code = access_code;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(user_name);
        dest.writeString(password);
        if (access_code == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(access_code);
        }
    }
}
