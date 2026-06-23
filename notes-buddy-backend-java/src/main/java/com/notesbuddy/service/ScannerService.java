package com.notesbuddy.service;

import jakarta.annotation.PostConstruct;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ScannerService {

    @Value("${notesbuddy.clamav.host}")
    private String clamavHost;

    @Value("${notesbuddy.clamav.port}")
    private int clamavPort;

    @PostConstruct
    void init() {
        initializeScanner(5);
    }

    private void initializeScanner(int retries) {
        try (Socket testSocket = new Socket(clamavHost, clamavPort)) {
            log.info("ClamAV connected via TCP socket");
        } catch (Exception e) {
            if (retries > 0) {
                log.warn("ClamAV not ready. Retrying in 10s... ({})", retries);
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                initializeScanner(retries - 1);
            } else {
                log.error("Failed to connect to ClamAV after retries");
            }
        }
    }

    public void scanBuffer(byte[] fileBuffer, String fileName) {
        try (Socket socket = new Socket(clamavHost, clamavPort);
             OutputStream out = new BufferedOutputStream(socket.getOutputStream());
             InputStream in = socket.getInputStream()) {

            log.info("Scanning file: {}...", fileName);

            // Send INSTREAM command
            out.write("zINSTREAM\0".getBytes());
            out.flush();

            // Send file in chunks
            byte[] buffer = new byte[8192];
            try (ByteArrayInputStream bis = new ByteArrayInputStream(fileBuffer)) {
                int len;
                while ((len = bis.read(buffer)) > 0) {
                    byte[] chunkSize = Integer.toString(len).getBytes();
                    out.write(chunkSize);
                    out.write(' ');
                    out.write(buffer, 0, len);
                    out.flush();
                }
            }

            // Send zero-length chunk to signal end
            out.write("0\0".getBytes());
            out.flush();

            // Read response: "stream: OK" or "stream: <virus> FOUND"
            StringBuilder response = new StringBuilder();
            int read;
            while ((read = in.read()) != -1) {
                response.append((char) read);
            }

            String result = response.toString().trim();
            if (result.contains("FOUND")) {
                log.error("MALWARE DETECTED in {}: {}", fileName, result);
                throw new SecurityException("File rejected: Security threat detected.");
            }

            log.info("File {} is clean.", fileName);
        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            log.error("Scan failed for {}", fileName, e);
            throw new RuntimeException("Security scan failed to process");
        }
    }
}
