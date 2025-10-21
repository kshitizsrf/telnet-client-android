package com.kshitiz.telnetclient.network;

import static com.kshitiz.telnetclient.MainActivity.loadingTask;
import static com.kshitiz.telnetclient.MainActivity.resultTextView;

import android.os.AsyncTask;

public class PingTask extends AsyncTask<String, Void, String> {
    private final int count;

    public PingTask(int count) {
        this.count = count;
    }

    @Override
    protected String doInBackground(String... params) {
        String address = params[0];
        return PingUtils.ping(address, count);
    }

    @Override
    protected void onPostExecute(String result) {
        // Update the TextView with the ping command output
        if (resultTextView != null) {
            resultTextView.setText(result);
            resultTextView.append("\n");
        }
        loadingTask.stop();
    }
}
