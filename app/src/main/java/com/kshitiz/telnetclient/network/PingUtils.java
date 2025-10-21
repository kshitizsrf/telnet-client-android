package com.kshitiz.telnetclient.network;

import static com.kshitiz.telnetclient.LoadingTask.outputLine;

import java.io.IOException;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class PingUtils {

    /**
     * Executes the ping command and returns the output.
     *
     * @param address The address to ping.
     * @param count   The number of ping requests to send.
     * @return The output of the ping command.
     */
    public static String ping(String address, int count) {
        StringBuilder output = new StringBuilder();
        Process process = null;

        try {
            // Construct the ping command
            String command = "ping -c " + count + " " + address;
            // Execute the command
            process = Runtime.getRuntime().exec(command);

            // Read the output from the process
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                outputLine = line + '\n';
            }

            // Wait for the process to complete
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            output.append("Error executing ping command");
        } finally {
            if (process != null) {
                process.destroy();
            }
        }

        return output.toString();
    }
}
