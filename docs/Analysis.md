# Object Territories | Measure three-dimensional territories

[Use the Fiji interface](FIJI.md) | [Arguments](#arguments) | [Result object](#result-object) | [Worked example](#worked-example) | [Export CSV](#export-csv)

## Quick example

[Install the plugin](FIJI.md#install). [Download Practice.groovy](https://raw.githubusercontent.com/Jay2owe/ObjectTerritories/main/demo/Practice.groovy) with **Save link as**. Open the file in the Fiji Script Editor, select **Language > Groovy** and click **Run**. The script creates its own input and prints the row count and first row. It requires no plots.

The script defines `analyze(a, b, region)`. To change settings, edit its opening lines. This is the complete wrapper around the plugin call.

```groovy
def analyze(a, b, region) {
    def options = territories.api.ObjectTerritoriesParameters3D.builder()
        .addLabelImage(a).addLabelImage(b).regionMask(region).build()
    def result = territories.api.ObjectTerritories.analyze3D(options)
    def table = territories.output.ResultTables3D.objects(result, result.getRegions()[0])
    return [result: result, table: table]
}
```

## Arguments

These are the settings used in this example. Optional alternatives are marked separately.

| Input or setting | Meaning |
| --- | --- |
| `a, b` | Aligned, individually labelled stacks. Labels can repeat across channels. |
| `region` | Same-sized mask. Positive voxels mark the analysis region. Use a separate region image. |
| `analyze3D(options)` | Partition the mask between objects. For a single plane use the 2D API with a drawn region. |

## Result object

`run.table` is an ImageJ ResultsTable ready for export. It has **8 rows** in this run. `run.result` holds the plugin output, including details outside the table. The following names apply to `r = run.result` unless stated otherwise. Optional outputs may be empty or unavailable.

| Member | Meaning |
| --- | --- |
| `getObjects()` | Detected objects across channels. |
| `getRegions()` | One result per mask region. Use getRegionName() to identify it. |
| `getTerritories(), getInteractions(), getDensityResults()` | Call these on a region for the assigned spaces, neighbouring objects and density results. |
| `getWarnings()` | Conditions that affect interpretation. |
| `closeGeneratedImages()` | Release generated images after use. |

## Accessing results

Insert these lines immediately after `def run = analyze(a, b, region)` in [the script](../demo/Practice.groovy). Row indices start at zero. Use the exact column heading, including spaces and units.

```groovy
def r = run.result
def first = r.getRegions()[0]
println first.getRegionName()
println r.getObjects().size()
println run.table.getHeadings()
if (run.table.size()) {
    println run.table.getValue("Label", 0)
}
```

## Worked example

Four source and four target objects share one mask. Compare Object_Volume with Territory_Volume to distinguish the object itself from its assigned space. Neighbor_Count counts adjacent territories.

Selected columns from the practice CSV. For longer tables the first two rows and last row are shown.

| Type | Label | Object_Volume | Territory_Volume | Neighbor_Count |
| --- | --- | --- | --- | --- |
| Source | 1 | 192 | 2720 | 2 |
| Source | 2 | 192 | 2560 | 3 |
| Target | 4 | 192 | 2400 | 2 |

To inspect all rows, uncomment `table.show("Measurements")` in the script.

## Export CSV

Insert this after the analysis call. The temporary filename prevents overwriting earlier results. The printed path identifies the saved file.

```groovy
def csv = File.createTempFile("measurements-", ".csv", new File(System.getProperty("user.home")))
run.table.saveAs(csv.path)
println csv.path
```

## Use your own data

Save the downloaded script in your home folder. In a **new** Groovy script, load its method without running the practice input. Replace the example paths or window titles with your own.

```groovy
def script = new GroovyShell(this.class.classLoader).parse(new File(System.getProperty("user.home"), "Practice.groovy"))
def a = ij.WindowManager.getImage("Source")
def b = ij.WindowManager.getImage("Target")
def region = ij.WindowManager.getImage("Region")
def run = script.analyze(a, b, region)
def r = run.result
println run.table.size()
r.closeGeneratedImages()
```

## Troubleshooting

If the mask splits into unexpected regions, inspect its labels and dimensions.
