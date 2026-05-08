# BARRIED, JIMBOY H.
# CSP6 Face Detection Activity
## III. Evaluation Question
### Discussion: Problems That Might Affect the Evaluation of an Image

---

**1. Poor Lighting Conditions**

Lighting is one of the most critical factors in image evaluation. When an image is too dark (under-exposed), important pixel information is lost in shadows, making facial features indistinguishable. When too bright (over-exposed), highlights are blown out and contrast disappears. The Haar cascade classifier relies on contrast differences between facial regions such as the eyes being darker than the cheeks. Poor lighting collapses these contrasts, causing missed detections (false negatives) or misidentification of shadows as facial features (false positives).

---

**2. Low Image Resolution and Compression**

Low-resolution images contain fewer pixels per feature, causing edges to become blurred or pixelated. Heavily compressed images (such as low-quality JPEGs) introduce blocky distortions that alter pixel values from their true representation. Since the cascade detector has a minimum face size threshold, a face that spans too few pixels due to low resolution or long shooting distance will not be detected at all.

---

**3. Occlusion**

Occlusion occurs when part of the face is blocked by objects such as hands, sunglasses, hair, masks, or other people. The Haar cascade is trained on complete frontal faces and expects all key facial features to be visible. Even moderate occlusion such as sunglasses covering the eye region can drastically reduce detection accuracy because the characteristic eye-cheek contrast region is absent.

---

**4. Face Orientation and Pose**

Standard Haar cascade models are trained primarily on frontal faces. Faces rotated sideways (yaw), tilted up or down (pitch), or leaning (roll) deviate from the training data distribution. A face turned more than approximately 30 degrees from a frontal view may not be detected at all. Profile faces are almost entirely missed by a frontal face classifier, requiring separate profile cascade classifiers or deep learning models to handle arbitrary poses.

---

**5. Cluttered or Complex Background**

A background containing textures, patterns, or regions that superficially resemble facial features (such as a poster of a person, a window grill, or wood grain patterns) can confuse the detector and trigger false positives. High false positive rates occur when background regions pass enough stages of the cascade, wasting processing time and producing incorrect annotations on the output image.

---

**6. Motion Blur**

In webcam or video contexts, fast movement of the subject or the camera causes motion blur, which is a directional smearing of pixel values that rounds edges and reduces local contrast. Sharp edges around the eyes, nose, and mouth are key features used by the cascade classifier. Motion blur smooths these edges, reducing the signal-to-noise ratio and causing missed detections or inaccurate bounding boxes.

---

**7. Scale and Distance from Camera**

Objects appear at different scales depending on their distance from the camera. A face at a far distance occupies far fewer pixels than the same face up close. The detectMultiScale method addresses this by scanning the image at multiple scales using the scaleFactor parameter. If the scaleFactor is too large, some intermediate scales are skipped and faces of certain sizes go undetected. If it is too small, processing becomes very slow and false positives increase.

---

**8. Demographic Bias in Training Data**

Many classical face detectors were trained on datasets with limited demographic diversity. Detection rates can vary significantly across different skin tones, age groups, and ethnicities. A model that is over-represented by certain demographics in training may perform less accurately on others, since the pixel intensity patterns and facial feature proportions differ. This is both a technical and ethical concern, and dataset diversity remains an active area of research in computer vision.

---

### Summary Table

| Problem              | Effect on Detection              | Mitigation                          |
|----------------------|----------------------------------|-------------------------------------|
| Poor lighting        | False negatives, lost contrast   | Histogram equalization, good light  |
| Low resolution       | Missed small faces               | Use higher resolution images        |
| Occlusion            | Incomplete feature set           | Use deep learning models            |
| Pose variation       | Missed non-frontal faces         | Multi-view classifiers              |
| Cluttered background | False positives                  | Increase minNeighbours parameter    |
| Motion blur          | Degraded edge features           | Stabilize camera, higher frame rate |
| Scale variation      | Missed faces at extremes         | Tune scaleFactor and minSize        |
| Demographic bias     | Unequal detection rates          | Use diverse training datasets       |

---
*CSP6 - Computer Vision Activity*
