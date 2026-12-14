def analyze(a, b, region) {
    def options = territories.api.ObjectTerritoriesParameters3D.builder()
        .addLabelImage(a).addLabelImage(b).regionMask(region).build()
    def result = territories.api.ObjectTerritories.analyze3D(options)
    def table = territories.output.ResultTables3D.objects(result, result.getRegions()[0])
    return [result: result, table: table]
}

def stack = { title, shift, multiplier ->
    def pixels = new ij.ImageStack(64, 64)
    for (int z = 1; z <= 5; z++) {
        def plane = new ij.process.ShortProcessor(64, 64)
        if (z >= 2 && z <= 4) {
            for (int id = 1; id <= 4; id++) {
                int x = 12 + 32 * ((id - 1) % 2) + shift
                int y = 12 + 32 * ((id - 1) >> 1)
                plane.setValue(id * multiplier)
                plane.setRoi(x, y, 8, 8)
                plane.fill()
                plane.resetRoi()
            }
        }
        pixels.addSlice(plane)
    }
    new ij.ImagePlus(title, pixels)
}
def a = stack("Source", 0, 1)
def b = stack("Target", 2, 1)
def region = ij.IJ.createImage("Region", "8-bit white", 64, 64, 5)

def run = analyze(a, b, region)
def result = run.result
def table = run.table
println table.size()
if (table.size()) println table.getRowAsString(0)
// Uncomment to display or export. Choose an unused filename.
// table.show("Measurements")
// table.saveAs(new File(System.getProperty("user.home"), "measurements.csv").path)
result.closeGeneratedImages()
def output = System.getProperty("practice.csv")
if (output) table.saveAs(output)
return table
