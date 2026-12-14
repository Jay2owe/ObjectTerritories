# Object Territories

Map neighbouring objects and their territories.

[Run in Fiji](#run-in-fiji) | [Read and save results](#read-and-save-results) | [Worked example](#worked-example) | [Automation](#automation) | [Numerical results and CSV](Analysis.md)

## Install

Download the plugin JAR from [Releases](https://github.com/Jay2owe/ObjectTerritories/releases/latest). Put one version in the Fiji `plugins` folder and restart Fiji. Check for **Plugins > Object Territories**.

## Prepare your data

Open one label image per object type on the same grid. For three dimensions supply the matching region mask stack.

### Practice images

To make three example stacks without downloading data, run the [practice macro](#create-practice-stacks). Use Practice A and Practice B as the label stacks. Supply a matching region mask for 3D.

## Run in Fiji

1. Open **Plugins > Object Territories**.
2. Select label images and define the region.
3. Select the territory and density outputs, choose the boundary treatment and an output folder, then run.

![Label image and region controls](../docs/images/object-territories-dialog.png)

Label image and region controls.

## Settings

Bandwidth changes density smoothing. Edge treatment affects boundary cells. Keep the random seed and permutation count with any interaction test.

## Read and save results

Open Maps for territory labels, Objects for individual measurements and Interactions for observed and expected type pairs. A positive z score indicates an excess relative to the simulated mean when variation is nonzero. Density contains continuous maps.

## Worked example

Place two equal objects symmetrically in a rectangular region. Inspect the boundary between them near the midpoint. Compare with a more heavily smoothed density map.

### Example output

Four source and four target objects share one mask. Compare Object_Volume with Territory_Volume to distinguish the object itself from its assigned space. Neighbor_Count counts adjacent territories.

| Type | Label | Object_Volume | Territory_Volume | Neighbor_Count |
| --- | --- | --- | --- | --- |
| Source | 1 | 192 | 2720 | 2 |
| Source | 2 | 192 | 2560 | 3 |
| Target | 4 | 192 | 2400 | 2 |

[Reproduce this table with the practice script](Analysis.md#worked-example).

## Automation

[Run a self-contained Groovy example and export measurements](Analysis.md).

Open **Plugins > New > Macro** in Fiji. Replace the label titles, region path and output path with your own. Paste the command and choose **Run**.

```java
run("Object Territories",
    "mode=both label1=[A.tif] label2=[B.tif] regions=[C:/data/region.roi] " +
    "region_mode=independent edge_cells=include_flagged density_weighting=both " +
    "boundary=corrected bandwidth=auto permutations=1000 seed=12345 " +
    "output=[C:/results/sample-01] hide_results");
```

### Create practice stacks

Open **Plugins > New > Macro** and run this block separately. It creates two label images and one raw signal. Use the window names in your analysis.

```java
// Run in Fiji with no project required. Creates three new images, leaving existing images alone.
newImage("Practice A", "16-bit black", 64, 64, 5);
a = getImageID();
newImage("Practice B", "16-bit black", 64, 64, 5);
b = getImageID();
newImage("Practice signal", "16-bit black", 64, 64, 5);
signal = getImageID();
for (z=2; z<=4; z++) {
    for (id=1; id<=4; id++) {
        x = 16 + 32*((id-1)%2);
        y = 16 + 32*floor((id-1)/2);
        selectImage(a);
        setSlice(z);
        square(x-4,y-4,id);
        selectImage(b);
        setSlice(z);
        square(x-2,y-4,id);
        selectImage(signal);
        setSlice(z);
        square(x-4,y-4,50*id);
    }
}
ids = newArray(a,b,signal);
for (i=0; i<ids.length; i++) {
    selectImage(ids[i]);
    setSlice(3);
    resetMinAndMax();
}
function square(left,top,value) {
    for (yy=top; yy<top+8; yy++)
        for (xx=left; xx<left+8; xx++)
            setPixel(xx,yy,value);
}
```

## Troubleshooting

If a region disappears, check the region mask dimensions and edge exclusions.

## Command reference

- **Plugins > Object Territories**
- **Plugins > Object Territories Batch...**
