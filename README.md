# Image Analysis with QuPath: H&E and multiplex immunofluorescence

This repository is rewritten as a step-by-step guide you can follow in QuPath on your own images.

It has three parts. Part 1 goes through QuPath itself: projects, image types, viewing brightfield and fluorescence images, colour deconvolution, drawing annotations and measuring. Parts 2 and 3 are complete workflows, one on H&E whole slide images and one on a multiplex immunofluorescence (IF) image. Each is done by hand first, with the exact settings used in the course, and then automated with a Groovy script.


---

## Contents

- [Getting started](#getting-started)
- [Part 1: Introduction to QuPath](#part-1-introduction-to-qupath)
- [Part 2: H&E, granuloma burden in mouse liver](#part-2-he-granuloma-burden-in-mouse-liver)
- [Part 3: Multiplex IF, PD1+ leukocytes in lung](#part-3-multiplex-if-pd1-leukocytes-in-lung)
- [Credits](#credits)
- [References](#references)

---

## Getting started

**Software.** Download **QuPath** from [qupath.github.io](https://qupath.github.io) (v0.7 was used here) and install it. Part 3 also uses **InstanSeg**, a pre-trained deep-learning model for detecting cells (**Extensions > InstanSeg**; if it isn't listed, install it from **Extensions > Manage extensions**).

**Data.** The workshop images are not stored here: whole slide images are several gigabytes each, far beyond what GitHub allows. The workflows work the same way on your own images of the same type:

| Part | Image | Details |
|---|---|---|
| 2 | Mouse liver, H&E, WT and KO | Olympus `.vsi` whole slide image, 20x, 0.345 µm per pixel, about 66,000 × 50,000 pixels |
| 3 | Human lung, multiplex IF | `.ome.tif`, 19 channels (including Hoechst, CD45, PD1, CD31, CD68), 0.325 µm per pixel |

---

## Part 1: Introduction to QuPath

QuPath (**Qu**antitative **Path**ology) is free, open-source software built for viewing and analysing whole slide images. Where Fiji works on one image held in memory, QuPath is designed for huge 2D slides and for analysing many of them in the same way.

### 1.1 Create a project

QuPath always works inside a **project**: a folder that groups your images and keeps everything about them together, including annotations, classifiers, measurements and scripts. The project stores your analysis, not copies of the images; it links to the original files.

**Note: keep each analysis in its own project folder.** Always create a new, empty folder for every new analysis (e.g. `my_intro_proj`, `he_proj`, `if_proj`), placed next to or inside your image folder, and create the QuPath project there. Never start a new analysis inside an existing project folder, and never put images inside a project folder. QuPath does not copy your images: a project only stores links to the image files plus your annotations, classifiers and results, so the original images are never changed. To keep a clean starting point within a project, right-click an image > **Duplicate image(s)** and untick **Also duplicate data files**: the copy points to the same image file but starts without any annotations.




**Steps**

1. Make a new, **empty** folder on your computer, e.g. `qupath_he_proj`. QuPath refuses a folder that already contains files.
2. Open QuPath, click **Create project** (or **File > Project... > Create project**) and select that folder.
3. Click **Add images** (or drag image files onto the QuPath window).
4. In the **Import images** window, set **Set image type** to **Auto-estimate** (you will check it in 1.2) and click **Import**.
5. The images appear in the **Project** tab on the left. Double-click one to open it.

<br>

![QuPath project](images/intro_01_project.png)
*A new project: images listed on the left, the open image in the viewer.*

**Note:** if you move the image files after adding them, QuPath asks you to locate them again when you open the project. Keep images and project in a stable place.

### 1.2 Check the image type and metadata

QuPath treats an image differently depending on its **type**, so this is the first thing to check for every image.

**Steps**

1. Open the **Image** tab (top left, next to Project).
2. Check **Image type**. Double-click it to change it:
   - **Brightfield (H&E)** for H&E-stained slides (Part 2)
   - **Brightfield (H-DAB)** for immunohistochemistry with DAB
   - **Fluorescence** for fluorescence and multiplex IF (Part 3)
3. Check **Pixel width** and **Pixel height** (in µm), **Magnification** and the image dimensions. These come from the file's metadata. If the pixel size is missing, every area and distance will be wrong, so check it before measuring anything.

<br>

![Image tab](images/intro_02_image_tab.png)
*The Image tab: image type, pixel size, dimensions and stain vectors.*

**Why it matters:** the image type decides which tools you get. For a brightfield image, QuPath separates the stains (1.4); for a fluorescence image, it treats each channel as a separate marker (1.5).

### 1.3 Navigate a whole slide image

A whole slide image can be tens of thousands of pixels in each direction. QuPath can open it because these formats (`.vsi`, `.svs`, `.ndpi`, `.czi`, OME-TIFF...) are **pyramidal**: the image is stored at several resolutions, and QuPath only reads the tiles at the resolution you are looking at.

**Steps**

1. **Zoom** with the mouse wheel, and **pan** by dragging with the Move tool (hand icon, shortcut `M`).
2. The small **overview** in the top right of the viewer shows where you are on the slide. Click it to jump.
3. The **magnification** is shown at the top of the window. Double-click it to type a value, e.g. `20`.
4. Move the mouse over the image: the **bottom-right corner** shows the cursor position and the pixel value(s) underneath.

This is also why many QuPath commands ask for a **resolution** or **requested pixel size**: running at a lower resolution is much faster and often good enough. In Part 2, tissue detection runs at about 5.5 µm per pixel instead of the full 0.345 µm.

### 1.4 Brightfield images and colour deconvolution (H&E)

In a brightfield image each pixel is **RGB**: three numbers for red, green and blue. Haematoxylin (purple, nuclei) and eosin (pink, cytoplasm and matrix) are mixed together in those three numbers. **Colour deconvolution** estimates how much of each stain is in every pixel, using **stain vectors** that describe the colour of each pure stain on your slides. Default vectors are a starting point, but staining and scanning vary, so you estimate them for your own images.

**Steps**

1. Open an H&E image with image type **Brightfield (H&E)**.
2. **View > Brightness/Contrast** (`Shift+C`). Besides Red, Green and Blue, the channel list shows **Hematoxylin**, **Eosin** and **Residual**: the deconvolved stains. Select **Hematoxylin** and only the nuclei are shown, in greyscale; select **Eosin** and you see the pink component.



![Colour deconvolution](images/intro_03_deconvolution.png)
*The same region in RGB (left) and as the deconvolved Hematoxylin channel (right).*


3. To set the stain vectors for your slides, select the **Rectangle** tool and draw a box over an area that contains purple nuclei, pink tissue **and** some empty background.
4. **Analyze > Preprocessing > Estimate stain vectors**. QuPath shows the current and estimated vectors and the background value. Click **Auto** and then **OK**, and give the stains a name when asked.
5. The new vectors are now saved with the image and shown in the Image tab. Commands that use the stains, such as cell detection on *Hematoxylin OD*, now use them.


![Estimate stain vectors](images/intro_04_stain_vectors.png)
*Estimating stain vectors from a region containing both stains and background.*

**Note:** like brightness/contrast in Fiji, changing the display in the Brightness/Contrast window never changes the pixel values. Stain vectors do change how the stains are calculated, so set them once, carefully, and use the same ones for every slide in an experiment.

**Why estimate stain vectors?** A brightfield image only stores red, green and blue, so QuPath needs to be told what colour each stain is on your slides before it can separate them. Estimating stain vectors measures those colours directly from your slide, so that QuPath can split the image accurately into its stains, and every later step that relies on them (cell detection, pixel classifiers, DAB measurements) works on clean stain channels. Do it **once per experiment** for brightfield stains: **H&E** (Hematoxylin and Eosin) and **antibody staining with DAB** (Hematoxylin and DAB, image type Brightfield (H-DAB)). **Fluorescence** images don't need it: each antibody is already recorded in its own channel, so there is nothing to separate.

### 1.5 Fluorescence and multiplex images

In a fluorescence image each **channel** is a separate greyscale image (Hoechst, CD45, PD1...), and QuPath colours each one with a look-up table so they can be shown together. The intensity in a channel reflects the amount of that marker.

**Steps**

1. Open a fluorescence image with image type **Fluorescence**.
2. **View > Brightness/Contrast** (`Shift+C`). Every channel is listed by its name from the file. Tick and untick channels to show or hide them. With a 19-channel image, start with just **Hoechst** (nuclei) and one marker.
3. Click a channel and adjust its **min** and **max** display sliders, or use the **Auto** button, until the signal is clear. Again, this only changes the display.
4. Tick **Show grayscale** to look at a single channel without colour.
5. To see channels side by side, open **View > Mini viewers > Show channel viewer**: one small view per channel, all following your cursor.

<br>

![Fluorescence channels](images/intro_05_channels.png)
*A multiplex image with three of its 19 channels displayed: Hoechst, CD45 and PD1.*

### 1.6 Annotations and detections

Everything QuPath finds, or that you draw, is an **object**: a region of interest plus measurements about it.

- **Annotations** usually define regions, such as tissue, a tumour or a granuloma. They are flexible: you can draw, edit and classify them.
- **Detections** usually represent cells. There can be hundreds of thousands, they are created inside an annotation, and they can be deleted but not edited.

Objects form a **hierarchy**: cells sit inside the annotation they were detected in, and annotations can sit inside other annotations. This is what lets QuPath report, for example, how many cells are in each granuloma.

**Steps**

1. Open the H&E slide and zoom in on a small area of tissue (cell detection on a whole slide takes a long time, so keep the region small).
2. Pick a drawing tool from the toolbar: **Rectangle**, **Ellipse**, **Polygon**, **Brush** or **Wand**. Draw a region on the image.
3. The annotation appears in the **Annotations** tab. To give it a class, select it, choose a class in the list on the right of the tab (e.g. *Tissue*), and click **Set selected**. To add a new class, use the **⋮** menu under the class list.
4. **Measure > Show annotation measurements**. At this point the table only shows the annotation's area and perimeter, in µm² and µm because the pixel size is known.
5. Keep the annotation **selected** (it turns yellow), then **Analyze > Cell detection > Cell detection**. Leave **Detection image** as **Hematoxylin OD** (the nuclei, separated using the stain vectors from 1.4), keep the other settings at their defaults, and click **Run**. QuPath finds the nuclei inside the annotation and draws each cell.
6. Open the **Hierarchy** tab and expand the annotation (click the arrow next to it): the detected cells are listed **under** it, as its children.
7. **Measure > Show annotation measurements** again. The table now also shows **Num Detections**, the number of cells inside the annotation, because the cells belong to it in the hierarchy.

**Note:** annotations can be hidden or shown with `A`, and detections with `D`. If an annotation seems to disappear after cell detection, it's usually just hidden under the cell outlines.

<br>

![Object hierarchy](images/intro_06_hierarchy.png)
*The Hierarchy tab: a tissue annotation containing granuloma annotations and detected cells.*

### 1.7 Classifiers

- A **pixel classifier** gives a class to every **pixel**, for example *Tissue* or *Granuloma*. The simplest is a **thresholder**, which uses one feature and one cut-off. A **machine-learning pixel classifier** learns from examples you draw, and combines several features (colour, smoothness, texture at different scales) to separate patterns a single threshold can't. Pixel classifiers can then **create objects**: annotations around everything of one class.
- An **object classifier** gives a class to each **object**, usually cells, using their measurements: for example *CD45+* or *CD45−*. It can be a single measurement with a threshold, a trained machine-learning classifier, or a combination of several classifiers.

Part 2 uses pixel classifiers; Part 3 uses object classifiers.

### 1.8 From clicks to a script

QuPath records every command you run in the **Workflow** tab (next to Annotations and Hierarchy).

**Steps**

1. Open the **Workflow** tab after doing some analysis by hand. Every command is listed, with its settings.
2. Click **Create script**. The commands open in the **Script editor** as a Groovy script, much like Fiji's macro recorder.
3. Delete steps you don't need, add comments, and **File > Save** the script in the project's `scripts` folder.
4. To run it on the open image, click **Run**. To run it on every image in the project, use **Run > Run for project** and select the images.

<br>

![Workflow tab](images/intro_07_workflow.png)
*The Workflow tab: every command you ran, ready to turn into a script.*

A few Groovy basics, enough to read the scripts in this repository:
- Lines run one at a time, in order.
- Anything after `//` is a comment and is ignored.
- `def` creates a **variable**, a named value you can reuse (text, a number, true/false, a list). Both scripts keep their settings in variables at the top, so you only need to edit one place.

---

## Part 2: H&E, granuloma burden in mouse liver

**Question:** what percentage of the liver tissue is occupied by granulomas in wild-type (WT) vs knockout (KO) mice?

**Pipeline:** stain vectors → tissue (thresholder) → granulomas (machine-learning pixel classifier) → cells (cell detection) → measurements.

### 2.1 Set up the project

1. Create a project (1.1) and add the WT and KO H&E slides.
2. Set the image type to **Brightfield (H&E)** for each image (1.2).
3. Estimate the stain vectors **once**, on one slide (1.4), and use them for all slides. Choose the slide that best represents the whole set: it should show granulomas (dark purple-blue nodules), normal liver (pink) **and** some empty glass background in the same view, and its staining should look typical, neither the palest nor the darkest. Draw the rectangle over an area that contains all three.

### 2.2 Detect the tissue with a thresholder

The slide is mostly empty glass. Tissue is darker than the bright background, so one threshold on brightness is enough to find it.

1. **Classify > Pixel classification > Create thresholder**.
2. Set:
   - **Resolution:** Low (about 5.5 µm per pixel). Tissue outlines don't need full resolution, and it's much faster.
   - **Channel:** Average channels (the mean of R, G and B, i.e. brightness)
   - **Prefilter:** Gaussian, **Smoothing sigma:** 3, so that the edge follows the tissue rather than individual pixels
   - **Threshold:** 211. Pixels darker than this are tissue.
   - **Above threshold:** Unclassified (the bright background)
   - **Below threshold:** Tissue
3. The live overlay shows what will be classified as tissue. Adjust the threshold until it covers the tissue and not the glass.
4. Enter the name `tissue_th` and click **Save**.
5. Click **Create objects**. Choose **Full image** as the parent, set **Minimum object size** to **1,000,000 µm²** (ignores small fragments and debris), tick **Split objects**, and click **OK**.



![Tissue thresholder](images/he_01_tissue_thresholder.png)
*Create thresholder: average channel, Gaussian smoothing and a threshold of 211.*

<br>

![Tissue annotation](images/he_02_tissue.png)
*The tissue annotation created from the thresholder.*

### 2.3 Detect granulomas with a machine-learning pixel classifier

A single threshold can't separate a granuloma from normal liver: both are stained with haematoxylin and eosin. Granulomas differ in how the stains are arranged (dense clusters of cells, a different texture), so we train a classifier that learns this from examples.

1. In the **Annotations** tab, make sure the classes **Granuloma** and **Ignore\*** exist (add them with the **⋮** menu if not).
2. Draw a few small annotations **inside granulomas** and set their class to **Granuloma**. Draw a few over **normal liver** (and over vessels or edges that might confuse it) and set their class to **Ignore\***. Spread them across the slide.
3. **Classify > Pixel classification > Train pixel classifier**.
4. Set:
   - **Classifier:** Random trees (RTrees)
   - **Resolution:** Low (about 5.5 µm per pixel)
   - **Features:** click **Edit** and choose:
     - **Channels:** Hematoxylin and Eosin (from colour deconvolution)
     - **Scales:** 1, 2 and 8
     - **Features:** Gaussian and Structure tensor coherence (texture)
   - **Output:** Classification
5. Click **Live prediction**. The overlay shows granulomas in colour across the slide. Where it is wrong, draw another small annotation of the correct class on that spot; the classifier updates.
6. When it looks right, name it `granuloma_pc` and click **Save**.
7. Select the **Tissue** annotation, then click **Create objects**. Choose **Current selection** as the parent, set **Minimum object size** to **160,000 µm²** (ignores small false positives), tick **Split objects**, and click **OK**. The granulomas become child annotations of the tissue.
8. Delete your training annotations (select them in the Annotations tab, **Delete**), so they don't count in the results.



![Training the granuloma classifier](images/he_03_granuloma_training.png)
*Training: Granuloma and Ignore\* example annotations, with the live prediction overlaid.*

<br>

![Granulomas](images/he_04_granulomas.png)
*Granulomas detected within the tissue.*

<br>

 **Tips for training the granuloma classifier (what worked, and what went wrong first)**

**Train on a separate duplicate entry** (e.g. `WT_training`), then apply the saved classifier to clean entries. This keeps the many training annotations away from your results, and there's nothing to clean up afterwards.
 - **Keep the Tissue annotation, and lock it.** Create the tissue annotation first (2.2) → select it → right-click > **Lock** → in the training window set **Region: Any annotation ROI**. The prediction then stays inside the tissue. Without it, empty glass is classified as granuloma (**Everywhere**), or the prediction shrinks to your training shapes only (**Any annotation ROI** with no tissue annotation).
 - **Why lock it:** unlocked annotations with a class are used as training data. An unlocked Tissue annotation becomes a third class and swamps the training (the preview turns blue). Locked annotations are left out of training and protected from being edited by accident.
 - **Lost the Tissue annotation?** No need to redo anything: **Classify > Pixel classification > Load pixel classifier** → `tissue_th` → **Create objects** (same settings) → lock it again. Saved classifiers always recreate the same result.
 - **Training examples:** at least **5 small shapes for each class**, zoomed in, each fully on one side of the boundary: Granuloma inside the dark nodules; Ignore\* on normal liver, vessels, tissue edges and debris. Training annotations must be **unlocked** and **classified**.
 - **Check the Training data pie chart:** it should be roughly half Granuloma, half Ignore\*. If one colour dominates, one large annotation is usually the cause; find it in the Annotations list (check its area) and remove it or lock it.
 - **Fix mistakes where they happen:** if the prediction colours a tissue edge or vessel as granuloma, draw a thin Ignore\* line right there and the preview updates.


### 2.4 Detect cells

Not needed for the percentage, but useful for counting cells inside each granuloma.

1. Select the **Tissue** annotation.
2. **Analyze > Cell detection > Cell detection**, with the settings used in the course:

| Setting | Value |
|---|---|
| Detection image | Hematoxylin OD |
| Requested pixel size | 0.5 µm |
| Background radius | 8 µm, with **Use opening by reconstruction** ticked |
| Median filter radius | 0 µm |
| Sigma | 2 µm |
| Minimum / maximum area | 10 / 400 µm² |
| Threshold | 0.15 |
| Max background intensity | 2 |
| Split by shape | ticked |
| Cell expansion | 5 µm, with **Include cell nucleus** ticked |
| Smooth boundaries, Make measurements | ticked |

3. Click **Run**. QuPath finds nuclei in the haematoxylin channel and expands each one by 5 µm to approximate the whole cell.

<br>

![Cell detection](images/he_05_cells.png)
*Detected cells: nucleus outline and the expanded cell boundary.*

### 2.5 Measure and export

1. **Measure > Show annotation measurements** lists every annotation with its **Area µm²**: one row for the Tissue and one for each Granuloma.
2. Calculate:

   **% granuloma = total granuloma area ÷ tissue area × 100**

3. Do the same for every slide, or export them all at once: **Measure > Export measurements**, select the images, set **Export type** to **Annotations**, choose a file name and click **Export**. Open the file in Excel and compare WT and KO.

<br>

![Annotation measurements](images/he_06_measurements.png)
*Annotation measurements: the area of the tissue and of each granuloma.*



### 2.6 Script: `he_workflow_script.groovy`

The script runs 2.1 to 2.4 automatically on each image. The settings are at the top:

```groovy
def tissueClassifier = "tissue_th"
def granulomaClassifier = "granuloma_pc"
def minTissueArea = 1000000 // um^2: ignores small tissue fragments
def minGranulomaArea = 160000 // um^2: ignores small false positives
```

and the analysis follows the steps above:




```groovy
removeAllObjects()                                       // start clean
setImageType('BRIGHTFIELD_H_E')                          // 2.1
setColorDeconvolutionStains(...)                         // 2.1: stain vectors
createAnnotationsFromPixelClassifier(tissueClassifier, minTissueArea, 0.0, "SPLIT")      // 2.2
selectObjectsByClassification("Tissue")
runPlugin('qupath.imagej.detect.cells.WatershedCellDetection', ...)                      // 2.4
selectObjectsByClassification("Tissue")
createAnnotationsFromPixelClassifier(granulomaClassifier, minGranulomaArea, 0.0, "SPLIT") // 2.3
```

**To run it**
1. Copy the classifiers into your project (see [Getting started](#getting-started)).
2. **Automate > Script editor**, then **File > Open** and select `he_workflow_script.groovy`.
3. **Run > Run for project**, select all the slides, and click **OK**.
4. Export the measurements as in 2.5.

The stain vectors are written into the script, so they only fit slides stained and scanned like the course slides. For your own slides, estimate them (1.4) and replace the `setColorDeconvolutionStains` line with the one QuPath records in your Workflow tab.

<br>

 **How to build a script from your own steps**

 1. **Do the analysis once by hand** on one slide.
 2. Open the **Workflow** tab: every command you ran is listed there, with its exact settings.
3. Click **Create script**: the list opens in the Script editor as Groovy code, one line per command.
 4. **Tidy it:**
    - delete repeated lines and attempts you didn't keep; for settings such as stain vectors, keep only the **last** line
   - add `removeAllObjects()` at the top, so every run starts clean
   - add what the recorder can't capture: `selectObjectsByClassification("...")` before steps that need a selected region, and `createAnnotationsFromPixelClassifier("...")` to create regions from your saved classifiers instead of drawing them
 5. **Save it** (**File > Save As**) in the project's `scripts` folder.
 6. **Test it** on a different slide with **Run**, and check the result by eye.
 7. **Run it on all slides** with **Run > Run for project**.

 Never run an untidied recording on many slides: repeated settings are applied in order, so if the last one isn't the one you meant, every image is analysed with the wrong value, without any error.


---

## Part 3: Multiplex IF, PD1+ leukocytes in lung

**Question:** what percentage of leukocytes (CD45+ cells) are PD1+?

**Pipeline:** cells (InstanSeg) → intensity and shape measurements → remove anuclear objects → classify CD45 and PD1 → combine the classifiers → count and map.

### 3.1 Set up the project

1. Create a project (1.1) and add the multiplex image.
2. Set the image type to **Fluorescence** (1.2).
3. Look at the channels (1.5): **Hoechst** for nuclei, **CD45** for leukocytes and **PD1**. Get a feel for what a positive cell looks like in each before classifying anything.

### 3.2 Detect cells with InstanSeg

InstanSeg is a pre-trained deep-learning model. It finds both the nucleus and the outline of each cell, without any threshold to tune.

1. **Objects > Annotations > Create full image annotation**, so there is a region to detect cells in, and keep it selected.
2. **Extensions > InstanSeg > Run InstanSeg**.
3. Choose the model **fluorescence_nuclei_and_cells**. The first time, click the download button; the model is saved on your computer (note where, as the script needs this path).
4. Set **Device** to **CPU**, or **MPS** on an Apple Silicon Mac.
5. Under input channels, select **Hoechst, CD31, CD68, CD163, CD45** and **S100a**. These outline the nuclei and the different cell types well.
6. Untick **Make measurements** (we add our own in 3.3) and click **Run**.



![InstanSeg cells](images/if_01_instanseg.png)
*Cells detected by InstanSeg: the nucleus and the cell outline for each one.*

### 3.3 Add measurements

1. **Objects > Select > Select detections > Select all detections** (or `Ctrl+Alt+D`).
2. **Analyze > Calculate features > Add intensity features**:
   - **Pixel size:** 0.65 µm
   - **Region:** ROI
   - **Channels:** at least **Hoechst**, **CD45** and **PD1** (the course also included AF1, CD31, FoxP3 and S100a)
   - **Features:** Mean, Standard deviation, Min & Max, Median
   - **OK**
3. **Analyze > Calculate features > Add shape features**: tick Area, Length, Circularity, Solidity, Max and min diameter and Nucleus/Cell area ratio, then **OK**.

Each cell now has measurements such as `ROI: 0.65 µm per pixel: CD45: Mean`. Check them with **Measure > Show detection measurements**.

### 3.4 Remove anuclear objects

Some detections have no nucleus: they are fragments, not cells. Their Hoechst signal is low, so a single measurement removes them.

1. **Classify > Object classification > Create single measurement classifier**.
2. Set:
   - **Object filter:** Detections (all)
   - **Measurement:** `ROI: 0.65 µm per pixel: Hoechst: Mean`
   - **Threshold:** 565 (the live preview shows which cells fall below it)
   - **Above threshold:** Unclassified
   - **Below threshold:** Anuclear
3. Name it `anuclear_th`, then **Save** and **Apply**.
4. **Objects > Select > Select objects by classification**, choose **Anuclear**, then press `Delete`.

<br>

![Anuclear classifier](images/if_02_anuclear.png)
*Single measurement classifier: detections with low Hoechst signal are classed as Anuclear and removed.*

### 3.5 Classify CD45+ cells

Here a single threshold is less reliable, because CD45 staining varies between cells. Instead we train a classifier by showing it examples.

1. In the Annotations tab, make sure the classes **CD45+** and **CD45-** exist.
2. Select the **Points** tool (counting). Create a point set for **CD45+** and click on 15 to 20 clearly CD45-positive cells. Create a second set for **CD45-** and click on clearly negative cells. Spread the points across the image.
3. **Classify > Object classification > Train object classifier**.
4. Set:
   - **Object filter:** Cells
   - **Classifier:** Artificial neural network (ANN_MLP)
   - **Features:** Selected measurements; click **Select** and choose the five CD45 measurements (Mean, Std.dev., Min, Max, Median)
   - **Classes:** CD45+ and CD45-
   - **Training:** Points only
5. Tick **Live update** and check the colours on the image. Add points where it's wrong.
6. Name it `cd45_oc` and click **Save**.

<br>

![CD45 classifier](images/if_03_cd45_training.png)
*Training the CD45 classifier from point examples, with live classification.*

### 3.6 Classify PD1+ cells and combine

1. Repeat 3.5 for PD1: classes **PD1** (positive) and **Ignore\*** (negative), the five PD1 measurements as features, and save it as `pd1_oc`.
2. **Classify > Object classification > Create composite classifier**. Add `pd1_oc` and `cd45_oc`, name it `cd45_pd1_oc`, and click **Save & Apply**.

Each cell now carries both labels, for example **PD1: CD45+**. A PD1-negative cell keeps only its CD45 label, because *Ignore\** is not shown.

<br>

![Classified cells](images/if_04_classified.png)
*Cells coloured by their combined CD45/PD1 class.*

### 3.7 Count and calculate

 1. Select the full-image annotation and look at the measurements at the bottom of the Annotations tab, or use **Measure > Show annotation measurements**. They include the number of cells in each class. With my classifiers:

 <br>

| Class | Cells |
|---|---|
| PD1: CD45+ | 385 |
| no PD1: CD45+ | 2,026 |
| PD1: CD45− | 133 |
| no PD1: CD45− | 7,055 |
| **Total cells** | **9,599** |

<br>

2. Calculate:

   **% PD1+ leukocytes = PD1: CD45+ ÷ (PD1: CD45+ + no PD1: CD45+) × 100 = 385 ÷ 2,411 ≈ 16.0%**

   About a quarter of all cells (2,411 of 9,599) are CD45+ leukocytes, and 16% of those are PD1+.

 

3. To save the counts for every image: **Measure > Export measurements**, **Export type: Annotations**.

4. To save the counts for every image: **Measure > Export measurements**, **Export type: Annotations**.

<br>

**Note:** the result depends on the classifier training.

![Cell counts](images/if_05_counts.png)
*The number of cells in each class, from the full-image annotation.*



### 3.8
 Script: `cd45_pd1_classification_script.groovy`

The script runs 3.2 to 3.6 automatically and prints the number of cells in each class at the end. **Edit the two settings at the top before running it:**

```groovy
def modelPath = "C:/Users/Samap.000/QuPath/v0.7/instanseg"
def device = "mps"   // "mps" for Apple Silicon Mac, "cpu" for everyone else
```

- `modelPath` is where InstanSeg saved the model on the instructor's computer. Replace it with the folder on yours (the one you noted in 3.2). On Windows, use forward slashes, e.g. `"C:/Users/you/QuPath/..."`.
- `device` must be `"cpu"` unless you're on an Apple Silicon Mac.

The rest follows the manual steps:

```groovy
clearAllObjects()
setImageType('FLUORESCENCE')
createFullImageAnnotation(true)                                   // 3.2
qupath.ext.instanseg.core.InstanSeg.builder() ... .detectObjects() // 3.2
runPlugin('qupath.lib.algorithms.IntensityFeaturesPlugin', ...)    // 3.3
addShapeMeasurements(...)                                          // 3.3
runObjectClassifier(anuclearClassifier)                            // 3.4
selectObjectsByClassification("Anuclear"); removeSelectedObjects()
runObjectClassifier(cd45pd1Classifier)                             // 3.5 and 3.6
```

**To run it:** copy the classifiers into your project, open the script in **Automate > Script editor**, and use **Run > Run for project**. The cell counts appear in the script editor's output window.


 **Only one path needs editing: the InstanSeg model.** Everything else is found automatically: images through the project, and classifiers by name from the project's `classifiers` folder.

 **Finding the InstanSeg model path**
 1. Download the model once: **Extensions > InstanSeg**, choose *fluorescence_nuclei_and_cells* and click the download button.
 2. The model is saved inside QuPath's user folder. To find that folder, go to **Edit > Preferences** and look for *QuPath user directory*. The model is in a subfolder such as `instanseg/downloaded/fluorescence_nuclei_and_cells-0.1.1` or `models/downloaded/fluorescence_nuclei_and_cells-0.1.1`.
 3. Open that folder in File Explorer (or Finder), click the address bar and copy the full path.
 4. Paste it into the script between the quotes, and replace every backslash `\` with a forward slash `/`:
    - Windows: `def modelPath = "C:/Users/yourname/QuPath/v0.7/instanseg/downloaded/fluorescence_nuclei_and_cells-0.1.1"`
  - Mac: `def modelPath = "/Users/yourname/QuPath/v0.7/models/downloaded/fluorescence_nuclei_and_cells-0.1.1"`
 5. Set `def device = "cpu"` (or `"mps"` on an Apple Silicon Mac).
**Classifiers:** copy the files from this repository's `classifiers/object_classifiers` folder into your project's `classifiers/object_classifiers` folder (create it if it doesn't exist). 
---

## Credits

The workshop was taught by Sara Salgueiro Torres (Crick Advanced Light Microscopy STP, Francis Crick Institute). The step-by-step write-up, explanations and screenshots are mine.

## References

- Bankhead, P. et al. (2017). QuPath: Open source software for digital pathology image analysis. *Scientific Reports*, 7, 16878. https://doi.org/10.1038/s41598-017-17204-5
- Goldsborough, T. et al. (2024). InstanSeg: an embedding-based instance segmentation algorithm optimized for accurate, efficient and portable cell segmentation. *arXiv*. https://doi.org/10.48550/arXiv.2408.15954
- Senft, R. A., Diaz-Rohrer, B. et al. (2023). A biologist's guide to planning and performing quantitative bioimaging experiments. *PLoS Biology*, 21(6), e3002167. https://doi.org/10.1371/journal.pbio.3002167
- QuPath documentation: https://qupath.readthedocs.io
- Image.sc forum, for questions: https://forum.image.sc/tag/qupath
