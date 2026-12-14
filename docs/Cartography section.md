# Cartography section

The chart is its own layer. It is not the checkerboard. `CheckerboardLayer` still paints the dark tiles. `CartographyLayer` paints after it and covers those tiles when a chart image is on the scene. No image means the layer draws nothing, and the checkerboard stays.

The layer does not call the service. `CartographyClient`, next to `SystemBackendAdapter`, does. `SceneSimulator.publish` calls it on every tick and stores the image with `setCartography` before `setScene`.

## What is drawn

`CartographyLayer` reads `GraphicsSceneState.getCartography()`. The image is stretched to the plot, from `(0, 0)` to the component width and height. Marks above it (grid, rings, trails, ships) paint on top. The layer id is `LayerVisibility.CARTOGRAPHY`. It starts visible. Hiding it leaves the checkerboard and does not drop the image.

## What is requested

`updateCartography` takes the plot width, the plot height, ship latitude in degrees, ship longitude in degrees, and the world range in nautical miles. The range stands in for their `coordManager.getZoomLevelRatio()`. The config word is `"T"`, the same placeholder as the old `CartoModel`.

A width or height of zero does not send. The same width, height, position, and range is not sent again. A null reply leaves the previous image in place.

```java
CartographyClient client = new CartographyClient();
Image chart = client.updateCartography(width, height, latDeg, lonDeg, worldRangeNm);
scene.setCartography(chart);
```

`CartographyRequest` holds that one call: latitude, longitude, both pixel sizes, the zoom ratio, and the config word.

## The client call

`sendCartoRequest` is the stand-in for `CartoClient.sendCartoRequest`. The old path created a `CartoClient` through `DisplayServiceProvider` when one was missing, then sent the request. That client is not in this project, so the method returns null and the checkerboard remains.

When the service is available, return the image bytes from `sendCartoRequest`. `updateCartography` wraps a non-null array in an `ImageIcon` and keeps `getImage()` for the layer.

```java
public byte[] sendCartoRequest(CartographyRequest parameters) {
    CartoClient client = DisplayServiceProvider.getCartoClient();
    if (client == null) {
        client = new CartoClient();
        DisplayServiceProvider.setCartoClient(client);
    }
    if (DisplayServiceProvider.getClientService() == null) {
        return null;
    }
    return client.sendCartoRequest(parameters);
}
```
