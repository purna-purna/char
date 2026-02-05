package com.example.chart_android.BroadCast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

public class OTPBroadCastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // Get Bundle object contained in the SMS intent passed in
        Bundle bundle = intent.getExtras();
        SmsMessage[] smsMsg = null;
        String smsStr = "";
        String smsBody = "";
        if (bundle != null) {
            // Get the SMS message
            Object[] pdus = (Object[]) bundle.get("pdus");
            smsMsg = new SmsMessage[pdus.length];
            for (int i = 0; i < smsMsg.length; i++) {
                smsMsg[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
                smsStr = smsMsg[i].getMessageBody().toString();

                smsBody = smsMsg[i].getOriginatingAddress();

                    String str[] = smsBody.split("-", 0);

                    String Sender = smsMsg[i].getOriginatingAddress();
                    //Check here sender is yours
                    Intent smsIntent = new Intent("otp");
                    smsIntent.putExtra("message", smsStr);
                    smsIntent.putExtra("Sender", Sender);
                    //smsIntent.putExtra("body_name", str[1]);
                    LocalBroadcastManager.getInstance(context).sendBroadcast(smsIntent);
            }
        }
    }

}
