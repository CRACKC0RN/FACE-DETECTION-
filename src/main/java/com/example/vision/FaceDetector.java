package com.example.vision;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import org.opencv.highgui.HighGui;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
public class FaceDetector {
    private static final String CASCADE_RESOURCE = "/cascades/haarcascade_frontalface_default.xml";
    private static final String OUTPUT_DIR = "captured/";
    private static final Scalar GREEN = new Scalar(0, 255, 0);
    private static final int THICKNESS = 3;
    static { nu.pattern.OpenCV.loadLocally(); }
    public static void main(String[] args) {
        String cascadePath = resolveCascadePath();
        new File(OUTPUT_DIR).mkdirs();
        Scanner scanner = new Scanner(System.in);
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║      OpenCV Face Detector - CSP6     ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  [1] Detect from a still image       ║");
        System.out.println("║  [2] Detect from webcam (live)       ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("Enter choice (1 or 2): ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                System.out.print("Enter image file path: ");
                String imagePath = scanner.nextLine().trim();
                detectFromImage(imagePath, cascadePath);
                break;
            case "2":
                detectFromWebcam(cascadePath);
                break;
            default:
                System.out.println("Invalid choice. Exiting.");
        }
        scanner.close();
    }
    private static void detectFromImage(String imagePath, String cascadePath) {
        Mat image = Imgcodecs.imread(imagePath);
        if (image.empty()) { System.err.println("[ERROR] Cannot load image: " + imagePath); return; }
        System.out.println("[INFO] Image loaded: " + image.width() + "x" + image.height());
        int count = detectAndDraw(image, cascadePath);
        System.out.println("[INFO] Faces detected: " + count);
        HighGui.imshow("Face Detection - Still Image (press any key to close)", image);
        HighGui.waitKey(0);
        HighGui.destroyAllWindows();
        String saved = saveImage(image, "image");
        System.out.println("[INFO] Saved to: " + saved);
    }
    private static void detectFromWebcam(String cascadePath) {
        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) { System.err.println("[ERROR] Cannot open webcam."); return; }
        System.out.println("[INFO] Webcam open - press S to save, Q/ESC to quit.");
        Mat frame = new Mat();
        int saveNum = 0;
        while (true) {
            if (!camera.read(frame) || frame.empty()) continue;
            Mat display = frame.clone();
            int count = detectAndDraw(display, cascadePath);
            Imgproc.putText(display, "Faces: " + count, new Point(10, 35), Imgproc.FONT_HERSHEY_SIMPLEX, 1.0, GREEN, 2);
            HighGui.imshow("Face Detection - Webcam (S=save Q=quit)", display);
            int key = HighGui.waitKey(30);
            if (key == 'q' || key == 'Q' || key == 27) { System.out.println("[INFO] Exiting."); break; }
            else if (key == 's' || key == 'S') { saveNum++; System.out.println("[INFO] Saved: " + saveImage(display, "webcam_" + saveNum)); }
        }
        camera.release();
        HighGui.destroyAllWindows();
    }
    private static int detectAndDraw(Mat mat, String cascadePath) {
        CascadeClassifier detector = new CascadeClassifier(cascadePath);
        if (detector.empty()) { System.err.println("[ERROR] Could not load cascade."); return 0; }
        Mat grey = new Mat();
        Imgproc.cvtColor(mat, grey, Imgproc.COLOR_BGR2GRAY);
        Imgproc.equalizeHist(grey, grey);
        MatOfRect faces = new MatOfRect();
        detector.detectMultiScale(grey, faces, 1.1, 4, 0, new Size(30, 30), new Size());
        for (Rect r : faces.toArray()) {
            Imgproc.rectangle(mat, new Point(r.x, r.y), new Point(r.x + r.width, r.y + r.height), GREEN, THICKNESS);
            Imgproc.putText(mat, r.width + "x" + r.height, new Point(r.x, r.y - 10), Imgproc.FONT_HERSHEY_SIMPLEX, 0.6, GREEN, 2);
        }
        int count = faces.toArray().length;
        grey.release(); faces.release();
        return count;
    }
    private static String saveImage(Mat mat, String tag) {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String path = OUTPUT_DIR + "face_detected_" + tag + "_" + ts + ".png";
        Imgcodecs.imwrite(path, mat);
        return path;
    }
    private static String resolveCascadePath() {
        try {
            java.io.InputStream is = FaceDetector.class.getResourceAsStream(CASCADE_RESOURCE);
            if (is == null) { System.err.println("[ERROR] Cascade XML not found!"); System.exit(1); }
            File tmp = File.createTempFile("haarcascade", ".xml");
            tmp.deleteOnExit();
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp)) {
                byte[] buf = new byte[4096]; int n;
                while ((n = is.read(buf)) != -1) fos.write(buf, 0, n);
            }
            return tmp.getAbsolutePath();
        } catch (Exception e) { throw new RuntimeException("Failed to resolve cascade path", e); }
    }
}