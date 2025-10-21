package com.kshitiz.telnetclient;

import static com.kshitiz.telnetclient.MainActivity.resultTextView;

import android.os.Handler;
import android.os.Looper;

public class LoadingTask {
    private final Handler handler;
    private Runnable runnable;
    private boolean isRunning = false;
    public static String outputLine = ".";
    private String outputLinePrev;

    public LoadingTask() {
        handler = new Handler(Looper.getMainLooper()); // Handler associated with the main thread
    }

    // Start the repeating task
    public void start() {
//        refresh();

        resultTextView.setText("");
        if (!isRunning) {
            isRunning = true;
            runnable = new Runnable() {
                @Override
                public void run() {
                    // Code to execute repeatedly
                    if (!resultTextView.getText().toString().contains("................................")) {
                        if (!outputLine.equals(outputLinePrev)) resultTextView.append(outputLine);
                        outputLinePrev = outputLine;
                    } else
                        resultTextView.setText("");

                    // Schedule the Runnable to execute again after 500 milliseconds
                    if (isRunning) {
                        handler.postDelayed(this, 1);
                    }
                }
            };
            handler.postDelayed(runnable, 1); // Initial delay of 500 milliseconds
        }
    }

    public void refresh() {
        resultTextView.setText("");
        if (!isRunning) {
            isRunning = true;
            runnable = new Runnable() {
                @Override
                public void run() {
                    if (!resultTextView.getText().toString().equals("..."))
                        resultTextView.append(".");
                    else resultTextView.setText("");
                    if (isRunning) {
                        handler.postDelayed(this, 50);
                    }
                }
            };
            handler.postDelayed(runnable, 50); // Initial delay of 500 milliseconds
        }
    }

    // Stop the repeating task
    public void stop() {
        if (isRunning) {
            isRunning = false;
            handler.removeCallbacks(runnable); // Remove any pending Runnable callbacks
        }
    }
}
