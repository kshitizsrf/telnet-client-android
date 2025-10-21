package com.kshitiz.telnetclient.network;

import static com.kshitiz.telnetclient.LoadingTask.outputLine;
import static com.kshitiz.telnetclient.MainActivity.changeButtonLayout;
import static com.kshitiz.telnetclient.MainActivity.inetAddresses;
import static com.kshitiz.telnetclient.MainActivity.loadingTask;
import static com.kshitiz.telnetclient.MainActivity.resolvedAddress;
import static com.kshitiz.telnetclient.MainActivity.resultTextView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.kshitiz.telnetclient.R;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;

@SuppressLint("StaticFieldLeak")
public class TelnetTask extends AsyncTask<Object, Void, Boolean> {

    private static final int DEFAULT_PORT = 23; // Default Telnet port

    Context context;
    Socket socket;
    StringBuilder s1;

    @Override
    protected Boolean doInBackground(Object... params) {
        String host = (String) params[0];
        int port;
        context = (Context) params[2];

        port = (!params[1].toString().isEmpty()) ? Integer.parseInt(params[1].toString()) : DEFAULT_PORT;
        try {
            InetAddress[] addresses = InetAddress.getAllByName(host);
            inetAddresses = addresses;

            for (InetAddress address : addresses) {
                boolean isIPv4 = address instanceof java.net.Inet4Address;
                boolean isIPv6 = address instanceof java.net.Inet6Address;

                // Determine the IP version
                String ipVersion = isIPv4 ? "IPv4" : (isIPv6 ? "IPv6" : "Unknown");

                s1 = new StringBuilder();
                s1.append("Host: ").append(host);
                s1.append("\nPort: ").append(port).append(port == DEFAULT_PORT ? " (Default)\n" : "\n");
                s1.append("\nDetected IP version: ").append(ipVersion).append("\n");

                // Log detected IP version
                Log.d("TelnetTask", s1.toString());

                try {
                    socket = new Socket();
                    socket.connect(new InetSocketAddress(address, port), 5000);
                    resolvedAddress = address;
                    return true;
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e("TelnetTask", "Connection failed: " + e, e);
                    s1.append(e).append('\n');
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("TelnetTask", "Exception: " + e, e);
            s1.append(e).append('\n');
            return false;
        }
    }

    @Override
    protected void onPostExecute(Boolean result) {
        if (result) {
            resultTextView.append(s1 + "\nAvailable IP: ");
            for (InetAddress inetAddress : inetAddresses) {
                resultTextView.append(inetAddress.toString() + '\n');
            }
            resultTextView.append("\nConnected to " + resolvedAddress.getHostAddress() + '\n');
            changeButtonLayout(context.getColor(R.color.red), R.string.disconnect);

        } else {
            resultTextView.setText(s1);
            resultTextView.append("\nConnection failed.\n");
        }
        loadingTask.stop();
    }

    public void disconnect() {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
                Log.e("TelnetTask", "Error closing socket: " + e, e);
            }
        }
    }
}
