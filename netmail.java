
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import javax.net.ssl.*;

public class netmail {

    static BufferedReader br;
    static BufferedWriter bw;

    // Read server response
    static String readResponse() throws IOException {

        String line;
        StringBuilder response = new StringBuilder();

        do {
            line = br.readLine();

            if (line == null) {
                throw new IOException("Server disconnected");
            }

            System.out.println("SERVER: " + line);
            response.append(line).append("\n");

        } while (line.length() >= 4 && line.charAt(3) == '-');

        return response.toString();
    }

    // Send command to server
    static void sendCommand(String command) throws IOException {

        System.out.println("CLIENT: " + command);

        bw.write(command + "\r\n");
        bw.flush();

        readResponse();
    }

    public static void main(String[] args) {

        // Email information
        String user = "your-email@gmail.com";
        String pass = "your-new-app-password";
        String receiver = "receiver@gmail.com";

        try {

            // Connect to Gmail SMTP Server
            SSLSocket socket = (SSLSocket)
                SSLSocketFactory.getDefault()
                .createSocket("smtp.gmail.com", 465);

            br = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            bw = new BufferedWriter(
                new OutputStreamWriter(
                    socket.getOutputStream(),
                    StandardCharsets.UTF_8
                )
            );

            // Step 1: Server Greeting
            readResponse();

            // Step 2: EHLO
            sendCommand("EHLO localhost");

            // Step 3: Authentication
            sendCommand("AUTH LOGIN");

            String username = Base64.getEncoder()
                .encodeToString(
                    user.getBytes(StandardCharsets.UTF_8)
                );

            String password = Base64.getEncoder()
                .encodeToString(
                    pass.getBytes(StandardCharsets.UTF_8)
                );

            sendCommand(username);
            sendCommand(password);

            // Step 4: Sender Email
            sendCommand("MAIL FROM:<" + user + ">");

            // Step 5: Receiver Email
            sendCommand("RCPT TO:<" + receiver + ">");

            // Step 6: Send Email Data
            sendCommand("DATA");

            bw.write("From: " + user + "\r\n");
            bw.write("To: " + receiver + "\r\n");

            bw.write("Subject: Test Email - "
                + LocalDateTime.now() + "\r\n");

            bw.write("\r\n");

            bw.write("Hello! This is a test email from Java SMTP.\r\n");
            bw.write("Student ID: YOUR_ID\r\n");
            bw.write("Name: YOUR_NAME\r\n");

            // End of message
            bw.write(".\r\n");
            bw.flush();

            readResponse();

            // Step 7: Terminate Connection
            sendCommand("QUIT");

            socket.close();

            System.out.println("Email sent successfully!");

        } catch (Exception e) {

            System.out.println("ERROR: " + e.getMessage());

        }
    }
}
