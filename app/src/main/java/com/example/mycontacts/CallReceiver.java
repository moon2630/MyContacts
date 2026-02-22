package com.example.mycontacts;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.TelephonyManager;
import android.util.Log;

public class CallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        String incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        String action = intent.getAction();

        if (action != null) {
            if (TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(action)) {
                if (state != null && incomingNumber != null && (
                        TelephonyManager.EXTRA_STATE_RINGING.equals(state) ||
                                TelephonyManager.EXTRA_STATE_OFFHOOK.equals(state) ||
                                TelephonyManager.EXTRA_STATE_IDLE.equals(state))) {
                    Log.d("CallHistory", "Call state changed: State=" + state + ", Number=" + incomingNumber);
                    Intent refreshIntent = new Intent("com.example.mycontacts.REFRESH_CALL_HISTORY");
                    context.sendBroadcast(refreshIntent);
                }
            } else if ("android.intent.action.NEW_OUTGOING_CALL".equals(action)) {
                String outgoingNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER);
                if (outgoingNumber != null) {
                    Log.d("CallHistory", "Outgoing call to: " + outgoingNumber);
                    Intent refreshIntent = new Intent("com.example.mycontacts.REFRESH_CALL_HISTORY");
                    context.sendBroadcast(refreshIntent);
                }
            }
        }
    }
}
