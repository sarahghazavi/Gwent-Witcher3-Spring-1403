package client.controller;

import javax.imageio.ImageIO;
import javax.imageio.stream.FileImageOutputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class FramesToVideo {
    public static void convertFramesToVideo(String folderPath, String outputFile, int frameRate) {
        List<BufferedImage> frames = new ArrayList<>();
        File folder = new File(folderPath);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".png"));
        if (files == null || files.length == 0) {
            System.out.println("No image files found in the folder.");
            return;
        }
        for (File file : files) {
            try {
                BufferedImage frame = ImageIO.read(file);
                frames.add(frame);
            } catch (IOException e) {
                System.out.println("convertFrames : FrameToVideo ");
            }
        }
        // Create the video file
        try (ImageOutputStream output = new FileImageOutputStream(new File(outputFile))) {
            javax.imageio.plugins.jpeg.JPEGImageWriteParam jpegParams = new javax.imageio.plugins.jpeg.JPEGImageWriteParam(null);
            jpegParams.setCompressionMode(javax.imageio.plugins.jpeg.JPEGImageWriteParam.MODE_EXPLICIT);
            jpegParams.setCompressionQuality(1.0f);

            javax.imageio.ImageWriter writer = ImageIO.getImageWritersByFormatName("JPEG").next();
            writer.setOutput(output);

            for (BufferedImage frame : frames) {
                writer.write(null, new javax.imageio.IIOImage(frame, null, null), jpegParams);
                Thread.sleep(1000 / (frameRate * 8L));
            }
            //delete .png files
            writer.dispose();
            for (int i = files.length - 1; i >= 0; i--)
                Files.deleteIfExists(files[i].toPath());
        } catch (IOException | InterruptedException e) {
            System.out.println("Convert Frame 2");
        }
    }
}