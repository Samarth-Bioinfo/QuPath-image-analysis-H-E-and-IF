

/**
 * H&E workflow: tissue, cells and granulomas
 * Modified by: Samarth Pimparkar - stain vectors estimated on my WT slide
 */

//------SETTINGS------
def tissueClassifier = "tissue_th"
def granulomaClassifier = "granuloma_pc"
def minTissueArea = 1000000 // um^2: ignores small tissue fragments
def minGranulomaArea = 160000 // um^2: ignores small false positives
//--------------------

// Start clean: removes ALL objects on this image (never run on a training entry)
removeAllObjects()

// Set image type
setImageType('BRIGHTFIELD_H_E')

// Set stain vectors (estimated once on the WT slide, used for all slides)
setColorDeconvolutionStains('{"Name" : "H&E estimated", "Stain 1" : "Hematoxylin", "Values 1" : "0.3239454243449327 0.9185686390058486 0.2264752027947528", "Stain 2" : "Eosin", "Values 2" : "0.14490607163563285 0.9554599288267708 0.25709639205844764", "Background" : " 220 220 220"}');

// Create tissue annotation (threshold)
createAnnotationsFromPixelClassifier(tissueClassifier, minTissueArea, 0.0, "SPLIT")

// Run cell detection in tissue
selectObjectsByClassification("Tissue")
runPlugin('qupath.imagej.detect.cells.WatershedCellDetection', '{"detectionImageBrightfield":"Hematoxylin OD","requestedPixelSizeMicrons":0.5,"backgroundRadiusMicrons":8.0,"backgroundByReconstruction":true,"medianRadiusMicrons":0.0,"sigmaMicrons":2.0,"minAreaMicrons":10.0,"maxAreaMicrons":400.0,"threshold":0.15,"maxBackground":2.0,"watershedPostProcess":true,"cellExpansionMicrons":5.0,"includeNuclei":true,"smoothBoundaries":true,"makeMeasurements":true}')

// Create granuloma annotations (pixel classifier)
selectObjectsByClassification("Tissue")
createAnnotationsFromPixelClassifier(granulomaClassifier, minGranulomaArea, 0.0, "SPLIT")

fireHierarchyUpdate()