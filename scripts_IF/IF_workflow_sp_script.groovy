/**
 * Multiplex IF: CD45 and PD1 classification
 * Based on the "Introduction to QuPath"
 * Modified by: Samarth Pimparkar - my InstanSeg path, CPU, my own classifiers
 */

//----SETTINGS (edit these)-----
def modelPath = "C:/Users/Samap.000/QuPath/v0.7/instanseg/downloaded/fluorescence_nuclei_and_cells-0.1.1"
def device = "cpu"
def anuclearClassifier = "anuclear_th_450"
def cd45pd1Classifier = "cd45_pd1_oc"
//--------------------

// Start clean: removes ALL objects on this image (never run on your working/training entry)
clearAllObjects()

// Set image type
setImageType('FLUORESCENCE')

// Create full image annotation (selected)
createFullImageAnnotation(true)

// Detect cells with InstanSeg (nuclei and cell outlines)
qupath.ext.instanseg.core.InstanSeg.builder()
    .modelPath(modelPath)
    .device(device)
    .inputChannels([ColorTransforms.createChannelExtractor("Hoechst"), ColorTransforms.createChannelExtractor("CD31"), ColorTransforms.createChannelExtractor("CD68"), ColorTransforms.createChannelExtractor("CD163"), ColorTransforms.createChannelExtractor("CD45"), ColorTransforms.createChannelExtractor("S100a")])
    .outputChannels()
    .tileDims(512)
    .interTilePadding(32)
    .nThreads(4)
    .makeMeasurements(false)
    .randomColors(false)
    .outputType("Default")
    .build()
    .detectObjects()

// Intensity measurements for every cell: Hoechst (ch1), PD1 (ch14), CD45 (ch16)
selectCells()
runPlugin('qupath.lib.algorithms.IntensityFeaturesPlugin', '{"pixelSizeMicrons":0.65,"region":"ROI","tileSizeMicrons":25.0,"channel1":true,"channel2":false,"channel3":false,"channel4":false,"channel5":false,"channel6":false,"channel7":false,"channel8":false,"channel9":false,"channel10":false,"channel11":false,"channel12":false,"channel13":false,"channel14":true,"channel15":false,"channel16":true,"channel17":false,"channel18":false,"channel19":false,"doMean":true,"doStdDev":true,"doMinMax":true,"doMedian":true,"doHaralick":false,"haralickMin":NaN,"haralickMax":NaN,"haralickDistance":1,"haralickBins":32}')

// Shape measurements
addShapeMeasurements("AREA", "LENGTH", "CIRCULARITY", "SOLIDITY", "MAX_DIAMETER", "MIN_DIAMETER", "NUCLEUS_CELL_RATIO")

// Remove anuclear objects (low Hoechst)
runObjectClassifier(anuclearClassifier)
selectObjectsByClassification("Anuclear", "Ignore*")   // either name, depending on how anuclear_th_450 was saved
removeSelectedObjects()

// Classify CD45 and PD1 together (composite of cd45_oc and pd1_oc)
runObjectClassifier(cd45pd1Classifier)

fireHierarchyUpdate()

// Print the number of cells in each class
println "Cells per class:"
getCellObjects().countBy { it.getPathClass()?.toString() ?: "Unclassified" }
    .sort()
    .each { cls, n -> println " ${cls}: ${n}" }