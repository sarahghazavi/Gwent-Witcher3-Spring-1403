package client.controller;

import client.Client;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.imageio.ImageIO;

public class ScreenRecord {
    private static final int FRAME_RATE = 30;
    private static final int TIMEOUT_MILLIS = 1000 / FRAME_RATE;
    private Robot robot;
    private volatile boolean isRecording;
    private Thread recordingThread;

    public void startScreenRecording() {
        if (recordingThread == null || !recordingThread.isAlive()) {
            isRecording = true;
            recordingThread = new Thread(() -> {
                while (isRecording) {
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    Rectangle screenRect = new Rectangle(screenSize);
                    int frameNumber = 0;

                    try {
                        File videoDirectory = new File("src/main/resources/Players/" +
                                Client.getRunningClient().getUsername() + "/Videos");
                        if (!videoDirectory.exists() && !videoDirectory.mkdir())
                            return;
                        File[] files = videoDirectory.listFiles((dir, name) -> name.endsWith(".png"));
                        if (files != null)
                            for (int i = files.length - 1; i >= 0; i--)
                                Files.deleteIfExists(files[i].toPath());

                        while (isRecording) {
                            BufferedImage image = robot.createScreenCapture(screenRect);
                            ImageIO.write(image, "PNG", new File(videoDirectory,
                                    "frame_" + frameNumber + ".png"));
                            frameNumber++;
                            Thread.sleep(TIMEOUT_MILLIS);
                        }
                    } catch (IOException | InterruptedException e) {
                        System.out.println("startRecording : ScreenRecord");
                    }
                }
            });
            recordingThread.start();
        }
    }

    public void stopScreenRecording() {
        isRecording = false;
        try {
            if (recordingThread != null)
                recordingThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        int gameID;
        File directory = new File("src/main/resources/Games");
        File[] files = directory.listFiles();
        if (files != null) {
            gameID = files.length - 1;
            FramesToVideo.convertFramesToVideo("src/main/resources/Players/" +
                    Client.getRunningClient().getUsername() + "/Videos", "src/main/resources/Players/" +
                    Client.getRunningClient().getUsername() +
                    "/Videos/" + gameID + ".mp4", FRAME_RATE);
        }
    }

    public ScreenRecord() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
}