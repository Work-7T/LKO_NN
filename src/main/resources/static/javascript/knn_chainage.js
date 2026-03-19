const BASE_URL = `${BASE_URL_All}:8060/KanpurChainage`;
const GEOSERVER_BASE_URL  =  `${GEOSERVER_URL_All}/KNN_Summary`;



ol.proj.useGeographic();






//---------------------- header section start --------------------------//

// Grouped event listeners for similar functionality
function hideElements(elementIds) {
  elementIds.forEach(id => {
    const element = document.getElementById(id);
    if (element) { element.style.display = 'none' }
  });
}

function showElements(elementIds) {
  elementIds.forEach(id => {
    const element = document.getElementById(id);
    if (element) { element.style.display = 'block'; }
  });
}


//------------------------------------ summary tables show and hide elements -------------------------


var map, geojson, featureOverlay, overlays, style;
var selected, features, layer_name, layerControl;
var content, draw;
var selectedFeature;
// const london = fromLonLat([-0.12755, 51.507222]);

var view = new ol.View({
  projection: "EPSG:4326",
  center: [80.34265472151804, 26.43371408707257],
  zoom: 12.5,
  maxZoom: 19.5,
});

var base_maps = new ol.layer.Group({
  title: "Base maps",
  layers: [
    new ol.layer.Tile({
      title: "OSM",
      type: "base",
      visible: false,
	  source: new ol.source.XYZ({
	    url: 'https://{a-c}.tile.openstreetmap.fr/osmfr/{z}/{x}/{y}.png',
	    attributions: '© OpenStreetMap France contributors'
	  }),

    }),
    new ol.layer.Tile({
      title: "CartoDB Positron",
      type: "base",
      visible: false,
      source: new ol.source.XYZ({
        url: "https://{1-4}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}.png",
        attributions:
          '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>',
        crossOrigin: "anonymous"
      }),
    }),
    new ol.layer.Tile({
      source: new ol.source.TileJSON({
        attributions: "@MapTiler",
        url: "https://api.maptiler.com/maps/toner-v2/tiles.json?key=iVy8qXSX5hN7aJhQp2Na",
        crossOrigin: "anonymous"
      }),
      title: "Toner",
      type: "base",
      visible: false,
    }),
// Topo Imagery
    new ol.layer.Tile({
      source: new ol.source.TileJSON({
        attributions: "@MapTiler",
        url: "https://api.maptiler.com/maps/topo-v2/tiles.json?key=iVy8qXSX5hN7aJhQp2Na",
        crossOrigin: "anonymous"
      }),
      title: "Topo",
      type: "base",
      visible: false,
      maxZoom: 23,
    }),
// Backdrop imagery
    new ol.layer.Tile({
      source: new ol.source.TileJSON({
        attributions: "@MapTiler",
        url: "https://api.maptiler.com/maps/backdrop/tiles.json?key=iVy8qXSX5hN7aJhQp2Na",
        crossOrigin: "anonymous"
      }),
      title: "Backdrop",
      type: "base",
      visible: false,
    }),
//Outdoor Imagery
    new ol.layer.Tile({
      source: new ol.source.TileJSON({
        attributions: "@MapTiler",
        url: "https://api.maptiler.com/maps/outdoor-v2/tiles.json?key=iVy8qXSX5hN7aJhQp2Na",
        crossOrigin: "anonymous",
      }),
      title: "Outdoor",
      type: "base",
      visible: false,
    }),
	// Satellite Imagery
    new ol.layer.Tile({
      title: "Satellite",
      type: "base",
      visible: true,
      source: new ol.source.XYZ({
        
        attributionsCollapsible: false,
        url: "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
        crossOrigin: "anonymous",
        maxZoom: 23,
      }),
    }),
	// Labels Overlay
	        new ol.layer.Tile({
				title: "Labels (Esri Reference)",
	            type: "overlay", // not a base, sits on top
	            visible: true,
	            source: new ol.source.XYZ({
	                url: "https://services.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}",
	             
	                crossOrigin: "anonymous",
	                maxZoom: 23,
	            }),
	        }),
	
  ],
});

var overlays = new ol.layer.Group({
  title: "Overlays",
  layers: [],
});

map = new ol.Map({
  target: "map",
  view: view,
  // overlays: [overlay]
});
window.olMap = map;
map.addLayer(base_maps);
map.addLayer(overlays);

var OSM = new ol.layer.Tile({
  source: new ol.source.OSM(),
  type: "base",
  title: "OSM",
});

layerSwitcher = new ol.control.LayerSwitcher({
  activationMode: "click",
  startActive: false,
  tipLabel: "Layers", // Optional label for button
  groupSelectStyle: "children", // Can be 'children' [default], 'group' or 'none'
  collapseTipLabel: "Collapse layers",
});

map.addControl(layerSwitcher);

layerSwitcher.renderPanel();
var mouse_position = new ol.control.MousePosition({
  coordinateFormat: ol.coordinate.createStringXY(4),
  projection: 'EPSG:4326'
});

map.addControl(mouse_position);
var scale_line = new ol.control.ScaleLine({
  units: 'metric',
  bar: true,
  steps: 6,
  text: true,
  minWidth: 140,
  target: 'scale_bar'
});

map.addControl(scale_line);






/*
const locateBtn = document.getElementById("locateBtn");
let locationLayer = null;

locateBtn.addEventListener("click", function () {

  if (!navigator.geolocation) {
    alert("Geolocation not supported by this browser");
    return;
  }

  navigator.geolocation.getCurrentPosition(function(position) {

    const lat = position.coords.latitude;
    const lon = position.coords.longitude;

    const coords = [lon, lat];   // EPSG:4326 → lon,lat

    // move map to current location
    map.getView().animate({
      center: coords,
      zoom: 18,
      duration: 800
    });

    // remove previous location marker
    if (locationLayer) {
      map.removeLayer(locationLayer);
    }

    // create marker
    const marker = new ol.Feature({
      geometry: new ol.geom.Point(coords)
    });

    marker.setStyle(
      new ol.style.Style({
        image: new ol.style.Circle({
          radius: 6,
          fill: new ol.style.Fill({ color: "blue" }),
          stroke: new ol.style.Stroke({ color: "white", width: 2 })
        })
      })
    );

    locationLayer = new ol.layer.Vector({
      source: new ol.source.Vector({
        features: [marker]
      })
    });

    map.addLayer(locationLayer);

  }, function(error) {

    console.error(error);
    alert("Unable to get location. Please allow location access.");

  }, {
    enableHighAccuracy: true
  });

});
*/



let selectedRoadId = null;

//-----------------------------------Boundaries------------------------------------//
var zone_boundary = new ol.layer.Image({
  title: "Kanpur Zone Boundary",
  //  extent: [-180, -90, -180, 90],
  source: new ol.source.ImageWMS({
    url: `${GEOSERVER_BASE_URL}/wms?`,
    crossOrigin: "anonymous", //  REQUIRED
    params: {
      LAYERS: "KNN_Summary:kanpur_zone__boundary",
    },
    ratio: 1,
    serverType: "geoserver",
  }),
});
//overlays.getLayers().push(LNN_Boundary);
map.addLayer(zone_boundary);

var ward_boundary = new ol.layer.Image({
  title: "Kanpur Ward Boundary",
  //  extent: [-180, -90, -180, 90],
  source: new ol.source.ImageWMS({
    url: `${GEOSERVER_BASE_URL}/wms?`,
    crossOrigin: "anonymous", //  REQUIRED
    params: {
      LAYERS: "KNN_Summary:kanpur_ward_boundary",
    },
    ratio: 1,
    serverType: "geoserver",
  }),
});

map.addLayer(ward_boundary);


// var knp_road = new ol.layer.Image({
//   title: "Road Zone 2",
//   visible: false,   // 👈 START HIDDEN
//   source: new ol.source.ImageWMS({
//     url: `${GEOSERVER_BASE_URL}/wms?`,
//     crossOrigin: "anonymous", //  REQUIRED
//     params: {
//       LAYERS: "KNN_Summary:segmentszone2roads",
//     },
//     ratio: 1,
//     serverType: "geoserver",
//   }),
// });

// map.addLayer(knp_road);

var knp_chain = new ol.layer.Image({
  title: "Chainage Zone 2",
  visible: false,   // 👈 START HIDDEN
  source: new ol.source.ImageWMS({
    url: `${GEOSERVER_BASE_URL}/wms?`,
    crossOrigin: "anonymous", //  REQUIRED
    params: {
      LAYERS: "KNN_Summary:interpolatedpoints",
    },
    ratio: 1,
    serverType: "geoserver",
  }),
});
;
map.addLayer(knp_chain);





// Get URL parameters
const urlParams = new URLSearchParams(window.location.search);
const projectIdFromUrl = urlParams.get("project_id");
const userIdFromUrl = urlParams.get("user_id");
const zoneNumber = urlParams.get("zone");
const wardNo = urlParams.get("ward");
const title = urlParams.get("title");


const latFromUrl = urlParams.get("latitude");
const lonFromUrl = urlParams.get("longitude");

console.log("Lat:", latFromUrl);
console.log("Lon:", lonFromUrl);
console.log("Zone:", zoneNumber);
console.log("Ward:", wardNo);

// ---------- Build Dynamic CQL Filter ----------

var knp_road = null;
let baseFilter = null;
let cqlFilter = baseFilter;


if (zoneNumber && wardNo) {
  cqlFilter = `zone_no='${zoneNumber}' AND ward_no=${wardNo}`;
}
else if (zoneNumber) {
  cqlFilter = `zone_no='${zoneNumber}'`;
}
else if (wardNo) {
  cqlFilter = `ward_no=${wardNo}`;
}
else {
  console.warn("Neither zone nor ward provided.");
//alert("Neither zone nor ward provided.");
}

// ---------- If filter exists, create layer ----------
if (cqlFilter) {

  // Create WMS Layer
  knp_road = new ol.layer.Image({
    title: "Filtered Roads",
    visible: true,
    source: new ol.source.ImageWMS({
      url: `${GEOSERVER_BASE_URL}/wms`,
      crossOrigin: "anonymous",
      params: {
        LAYERS: "KNN_Summary:segmentszone2roads",
        CQL_FILTER: cqlFilter
      },
      ratio: 1,
      serverType: "geoserver",
    }),
  });

  map.addLayer(knp_road);



  if (latFromUrl && lonFromUrl) {
    const lat = parseFloat(latFromUrl);
    const lon = parseFloat(lonFromUrl);

    // Since map projection is EPSG:4326
    const coords = [lon, lat];

    map.getView().animate({
      center: coords,
      zoom: 18,
      duration: 800
    });
  }
/*if (latFromUrl && lonFromUrl && wardNo) {

  const lat = parseFloat(latFromUrl);
  const lon = parseFloat(lonFromUrl);

  const cql =
    `ward_no=${wardNo} AND INTERSECTS(the_geom,POINT(${lon} ${lat}))`;

  const spatialCheckUrl =
    `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.1.0&request=GetFeature` +
    `&typeName=Lko_Summary:ward_boundary` +
    `&outputFormat=application/json` +
    `&CQL_FILTER=${encodeURIComponent(cql)}`;

	fetch(spatialCheckUrl)
	  .then(res => res.text())
	  
    .then(data => {

      if (!data.features || data.features.length === 0) {
        alert("Location does not belong to selected ward.");
      }

    })
    .catch(err => console.error("Spatial check error:", err));
}*/
 // ---------- If Lat/Lon exists ----------
  if (latFromUrl && lonFromUrl) {

    const lat = parseFloat(latFromUrl);
    const lon = parseFloat(lonFromUrl);

    const coords = [lon, lat];

    // Create Marker
   const marker = new ol.Feature({
  geometry: new ol.geom.Point(coords)
});

marker.setStyle(
  new ol.style.Style({
    image: new ol.style.Icon({
      src: "../assets/icons/current_location.png",   // path of marker icon
      scale: 0.2,
     anchor: [0.5, 1]
    })
  })
);

    const markerLayer = new ol.layer.Vector({
      source: new ol.source.Vector({
        features: [marker]
      })
    });

    map.addLayer(markerLayer);

    // Move map to marker
    map.getView().animate({
      center: coords,
      zoom: 18,
      duration: 800
    });

  }
  else {
    // ---------- Zoom using WFS ----------
    const wfsUrl =
      `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.1.0&request=GetFeature` +
      `&typeName=KNN_Summary:segmentszone2roads` +
      `&outputFormat=application/json` +
      `&CQL_FILTER=${encodeURIComponent(cqlFilter)}`;

    fetch(wfsUrl)
      .then(res => res.json())
      .then(data => {

        if (!data.features || data.features.length === 0) {
          console.log("No features found for zoom");
          return;
        }

        const features = new ol.format.GeoJSON().readFeatures(data, {
          featureProjection: map.getView().getProjection()
        });

        const vectorSource = new ol.source.Vector({
          features: features
        });

        const extent = vectorSource.getExtent();

        if (extent && !ol.extent.isEmpty(extent)) {
          map.getView().fit(extent, {
            padding: [50, 50, 50, 50],
            duration: 800
          });
        }



      })
      .catch(err => console.error("Zoom fetch error:", err));
  }
} else {
  console.warn("No filter applied.");
}
//-------------search bar code-------------------------------//
const searchInput = document.getElementById("roadSearch");
const suggestionBox = document.getElementById("roadSuggestions");

let debounceTimer;

// :small_blue_diamond: Typing listener (for dropdown suggestions)
searchInput.addEventListener("keyup", function (e) {

  const value = this.value.trim();

  clearTimeout(debounceTimer);

  if (value.length < 2) {
    suggestionBox.innerHTML = "";
    return;
  }

  debounceTimer = setTimeout(() => {
    fetchSuggestions(value);
  }, 300);

});

// :small_blue_diamond: Enter key listener (for direct search)
searchInput.addEventListener("keydown", function (e) {

  if (e.key === "Enter") {

    const value = this.value.trim();

    if (!value) return;

    selectRoad(value);
    suggestionBox.innerHTML = "";

  }

});

function fetchSuggestions(text) {

  text = text.replace(/'/g, "''");

  const nameFilter = `road_name ILIKE '${text}%'`;

  let combinedFilter = nameFilter;

  if (cqlFilter) {
    combinedFilter = `(${cqlFilter}) AND (${nameFilter})`;
  }

  const wfsUrl =
    `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.1.0&request=GetFeature` +
    `&typeName=KNN_Summary:segmentszone2roads` +
    `&outputFormat=application/json` +
    `&maxFeatures=30` +
    `&CQL_FILTER=${encodeURIComponent(combinedFilter)}`;

  fetch(wfsUrl)
    .then(res => res.json())
    .then(data => {

      suggestionBox.innerHTML = "";

      if (!data.features) return;

      const uniqueNames = new Set();

      data.features.forEach(f => {
        const name = f.properties.road_name;
        if (name && !uniqueNames.has(name)) {
          uniqueNames.add(name);

          const div = document.createElement("div");
          div.className = "suggestion-item";
          div.innerText = name;

          div.onclick = () => selectRoad(name);

          suggestionBox.appendChild(div);
        }
      });

    })
    .catch(err => console.error("Suggestion error:", err));
}

function selectRoad(name) {

  suggestionBox.innerHTML = "";
  searchInput.value = name;

  //const filter = `road_name='${name.replace(/'/g, "''")}'`;
const filter = `road_name ILIKE '%${name.replace(/'/g, "''")}%'`;

  let finalFilter = filter;

  if (cqlFilter) {
    finalFilter = `(${cqlFilter}) AND (${filter})`;
  }

  // Update WMS
  if (knp_road) {
    knp_road.getSource().updateParams({
      CQL_FILTER: finalFilter
    });
  }

  // Zoom via WFS
  const wfsUrl =
    `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.1.0&request=GetFeature` +
    `&typeName=KNN_Summary:segmentszone2roads` +
    `&outputFormat=application/json` +
    `&CQL_FILTER=${encodeURIComponent(finalFilter)}`;

  fetch(wfsUrl)
    .then(res => res.json())
    .then(data => {

      // if (!data.features || data.features.length === 0) return;
      if (!data.features || data.features.length === 0) {

  suggestionBox.innerHTML = "";

  const div = document.createElement("div");
  div.className = "suggestion-item";
  div.innerHTML = "<h6>Road not available in selected area</h6>";
  div.style.color = "red";
  div.style.cursor = "default";

  suggestionBox.appendChild(div);

  return;
}

      const features = new ol.format.GeoJSON().readFeatures(data, {
        featureProjection: map.getView().getProjection()
      });

      const source = new ol.source.Vector({ features });

     const extent = source.getExtent();

if (extent && !ol.extent.isEmpty(extent)) {

  // Save current view before zooming
  const view = map.getView();
  previousViewState = {
    center: view.getCenter(),
    zoom: view.getZoom()
  };

  view.fit(extent, {
    padding: [40, 40, 40, 40],
    duration: 800
  });
}

    });
}
const clearBtn = document.getElementById("clearSearch");

searchInput.addEventListener("input", function () {
  clearBtn.style.display = this.value.length > 0 ? "block" : "none";
});

clearBtn.addEventListener("click", function () {

  searchInput.value = "";
  suggestionBox.innerHTML = "";
  clearBtn.style.display = "none";

  // Reset WMS filter
  if (knp_road && cqlFilter) {
    knp_road.getSource().updateParams({
      CQL_FILTER: cqlFilter
    });
  }

  // Restore previous zoom
  if (previousViewState) {
    map.getView().animate({
      center: previousViewState.center,
      zoom: previousViewState.zoom,
      duration: 800
    });

    previousViewState = null;  // reset after restore
  }

});










//------------------------------------------- Chainage Functionality -------------------------//
const patchSource = new ol.source.Vector();

const patchLayer = new ol.layer.Vector({
  source: patchSource,
  style: new ol.style.Style({
    stroke: new ol.style.Stroke({
      color: "#c8eb2d",
      width: 4
    })
  }),
  visible: false
});

map.addLayer(patchLayer);

//---------------function for cancel btn----------------//
const closeUniqueIdPanel1 = document.getElementById("closeUniqueIdPanel")

function openUniqueIdPanel() {
  document.getElementById("uniqueIdPanel").classList.remove("hidden");

  const panel = document.getElementById("uniqueIdPanel");
  panel.style.display = 'block';  // Show the panel

  // Populate the panel with the selected road's road ID
  document.getElementById("road").value = selectedRoadId;
  document.getElementById("zoneNo").value = selectedZone1;
  document.getElementById("wardNo").value = selectedWard1;
  document.getElementById("RoadName").value = selectedRoadName;

}
//---------------close all panels and reset UI----------------//
function closeUniqueIdPanel() {
  document.getElementById("uniqueIdPanel").classList.add("hidden");

  document.getElementById("startPoint").innerHTML = "";
  document.getElementById("endPoint").innerHTML = "";

  selectedRoadId = null;
  selectedRoadName = null;
  selectedZone1 = null;
  selectedWard1 = null;

  hideChainageForRoad();
  patchSource.clear();
  patchLayer.setVisible(false);

  hidePatchTable();
  document.getElementById("viewChainageSection").classList.add("hidden");
  document.getElementById("viewpatch-select").classList.add("hidden");
  document.getElementById("senddata").classList.add("hidden");
  document.getElementById("previewBtn").classList.add("hidden");
}

// function closeChainage() {
//   section.classList.add("hidden");
// }
closeUniqueIdPanel1.addEventListener("click", () => {
  closeUniqueIdPanel();
  // closeChainage();
  resetRoadSelectionUI();

});
//--------------------------- Road Click Handling with zoom-------------------------//
async function zoomToRoadExtent(roadId) {
  const view = map.getView();
  const projection = view.getProjection().getCode();

  const wfsUrl =
    `${GEOSERVER_BASE_URL}/ows?` +
    new URLSearchParams({
      service: "WFS",
      version: "2.0.0",
      request: "GetFeature",
      typeName: "KNN_Summary:segmentszone2roads",
      outputFormat: "application/json",
      srsName: projection,
      cql_filter: `road_id='${roadId}'`
    });

  try {
    const res = await fetch(wfsUrl);
    const geojson = await res.json();

    if (!geojson.features || geojson.features.length === 0) return;

    const format = new ol.format.GeoJSON();
    let extent = ol.extent.createEmpty();

    geojson.features.forEach(f => {
      const geom = format.readGeometry(f.geometry);
      ol.extent.extend(extent, geom.getExtent());
    });

    view.fit(extent, {
      padding: [80, 80, 80, 80],
      duration: 700,
      maxZoom: 18
    });

  } catch (err) {
    console.error("Zoom to road extent failed:", err);
  }
}


// Map click handler to handle feature selection
map.on("singleclick", async function (evt) {
  // Check visibility of required layers and if the "Show Roads" button is toggled on
  if (
    !zone_boundary.getVisible() ||
    !ward_boundary.getVisible() ||
    !knp_road.getVisible() // Check if roads are visible before performing any action
  ) {
    return;
  }

  // Reset the road selection UI before processing the new selection
  resetRoadSelectionUI();
  loadPatchesByRoad();
  document.getElementById("viewpatch-select").classList.add("hidden");
  // Get the current map view for resolution and projection
  const view = map.getView();
  const resolution = view.getResolution();
  const projection = view.getProjection().getCode();

  // Build the URL for querying the road feature information
  const url = knp_road.getSource().getFeatureInfoUrl(
    evt.coordinate,  // Coordinates of the click event
    resolution,
    projection,
    {
      INFO_FORMAT: "application/json",
      QUERY_LAYERS: "KNN_Summary:segmentszone2roads",
      FEATURE_COUNT: 1  // Only fetch 1 feature
    }
  );

  if (!url) return;  // If no URL is returned, exit early

  try {
    // Fetch the feature info using the URL
    const res = await fetch(url);
    const data = await res.json();

    // Check if features are available in the response
    if (!data.features || data.features.length === 0) {
      return;  // No features, so nothing to do
    }

    // Extract road details from the feature properties
    const feature = data.features[0];
    selectedRoadId = feature.properties.road_id || feature.properties.gid;
    selectedRoadName = feature.properties.road_name || feature.properties.gid;
    selectedZone1 = feature.properties.zone_no || feature.properties.gid;
    selectedWard1 = feature.properties.ward_no || feature.properties.gid;


    // Perform actions after the road is selected
    zoomToRoadExtent(selectedRoadId);  // Zoom to the extent of the selected road
    checkRoadInPatchTable(selectedRoadId);  // Check if the road exists in the patch table

    // Optional: Display road information (can be enabled if needed)
   
    // Show chainage information for the selected road
    showChainageForSelectedRoad(selectedRoadId);

    // Open the panel with the unique road ID
    openUniqueIdPanel();

    // Load additional distance data from the database for the selected road
    loadDistancesFromDB(selectedRoadId);
updateProjectPanelRoad(selectedRoadId);
  } catch (err) {
    console.error("Road click error:", err);  // Log errors if any
  }
});

// map.on("pointermove", function (evt) {

//   const viewResolution = map.getView().getResolution();

//   const url = knp_road.getSource().getFeatureInfoUrl(
//     evt.coordinate,
//     viewResolution,
//     map.getView().getProjection(),
//     {
//       INFO_FORMAT: "application/json",
//       FEATURE_COUNT: 1
//     }
//   );

//   if (url) {
//     map.getTargetElement().style.cursor = "pointer";
//   } else {
//     map.getTargetElement().style.cursor = "";
//   }

// });










//--------------- Reset UI function to clear filters and hide elements ----------------//
function resetRoadFilterUI() {
  const source = RoadLayer.getSource();
  source.updateParams({
    CQL_FILTER: null
  });
  source.updateParams({
    STYLES: "CUS-SLD"
  });
  //  FORCE WMS REFRESH
  source.changed();
  ClassSelect.value = "";
  ValueSelect.style.display = "none";
  ValueSelect.disabled = true;
  ValueSelect.innerHTML = `<option value="">-- Select Value --</option>`;
}
//------------------- Chainage display handling -------------------------//
function showChainageForSelectedRoad(roadId) {
  const source = knp_chain.getSource();
  source.updateParams({
    CQL_FILTER: `road_id = '${roadId}'`,
    STYLES: "knp_chain_label"   //  labels ON
  });
  knp_chain.setVisible(true);
  source.changed();
}
function hideChainageForRoad() {
  const source = knp_chain.getSource();
  source.updateParams({
    CQL_FILTER: null,
    STYLES: "knp_chain_plain"   // labels OFF
  });
  knp_chain.setVisible(false);
}
//-------------------- Load distances for dropdowns from DB -------------------------//
async function loadDistancesFromDB(roadId) {
  const startSelect = document.getElementById("startPoint");
  const endSelect = document.getElementById("endPoint");
  startSelect.innerHTML = `<option value="">-Select Start-</option>`;
  endSelect.innerHTML = `<option value="">-Select End-</option>`;
  try {
    const res = await fetch(`${BASE_URL}/chainage/${roadId}`);
    const data = await res.json();
    if (!data || data.length === 0) {
      alert("No chainage data found for this road");
      return;
    }
    const startLabel = document.createElement("option");
    startLabel.value = 0;
    startLabel.textContent = "Start";
    startSelect.appendChild(startLabel);
    data.forEach(row => {
      const opt1 = document.createElement("option");
      opt1.value = row.distance;
      opt1.textContent = row.distance;
      const opt2 = opt1.cloneNode(true);
      startSelect.appendChild(opt1);
      endSelect.appendChild(opt2);
    });
    const lastDistance = Number(data[data.length - 1].distance);
    const endLabel = document.createElement("option");
    endLabel.value = lastDistance + 10;
    endLabel.textContent = "End";
    endSelect.appendChild(endLabel);
  } catch (err) {
    console.error("Error loading distances:", err);
  }
}
//--
function getSessionId() {
  let sessionId = sessionStorage.getItem("patch_session_id");

  if (!sessionId) {
    sessionId = crypto.randomUUID();
    sessionStorage.setItem("patch_session_id", sessionId);
  }

  return sessionId;
}


// document.getElementById("submitUniqueId").addEventListener("click", async () => {
//   const startSelect = document.getElementById("startPoint");
//   const endSelect = document.getElementById("endPoint");
//   const startPoint = startSelect.value;
//   const endPoint = endSelect.value;

//   if (!startPoint || !endPoint) {
//     alert("Select start and end points");
//     return;
//   }

//   // Generate or retrieve session ID (use your existing method to get session ID)
//   const session_id = getSessionId();

//   const payload = {
//     road_id: selectedRoadId,
//     startPoint,
//     endPoint,
//     project_id: projectIdFromUrl,
//     user_id: userIdFromUrl,
//     session_id
//   };

//   console.log("PATCH PAYLOAD:", payload); // Log the payload before making the request

//   try {
//     // Step 1: Create patch via POST request
//     const res = await fetch("${BASE_URL}/create-patch", {
//       method: "POST",
//       headers: { "Content-Type": "application/json" },
//       body: JSON.stringify(payload)
//     });

//     const data = await res.json();

//     if (!res.ok) throw new Error(data.error);

//     alert(
//       `Patch created!\nPatch ID: ${data.patch_id}\nSegments: ${data.segments_inserted}\nClick on Chainage Road to view Patchs`
//     );

//     // Store extracted data for sending to demo URL later
//     const roadId = selectedRoadId;  // Assuming selectedRoadId is already defined
//     const patchId = data.patch_id;  // From the response
//     const segments = data.segments_inserted; // Assuming segments inserted data is returned
//     const projectId = projectIdFromUrl; // From the URL

//     // Log the extracted data for demonstration purposes
//     console.log("Extracted Data:", { roadId, patchId, segments, projectId });

//     // Store the data for the demo URL sending
//     window.demoData = { roadId, patchId, segments, projectId };

//     // Preview button functionality
//     document.getElementById("previewPatch").addEventListener("click", function () {
//       // Show preview modal
//       showPreviewModal(roadId, patchId, segments, projectId);
//     });

//     // Fetch session data after patch creation (optional)
//     const sessionRes = await fetch(
//       `${BASE_URL}/session-patches-grouped?project_id=${projectIdFromUrl}&session_id=${session_id}`
//     );

//     const sessionData = await sessionRes.json();
//     console.log("SESSION PATCH DATA:", sessionData.patches);

//   } catch (err) {
//     console.error(err);
//     alert("Patch creation failed");
//   }
// });

document.getElementById("submitUniqueId").addEventListener("click", async () => {
  const startSelect = document.getElementById("startPoint");
  const endSelect = document.getElementById("endPoint");
  const startPoint = startSelect.value;
  const endPoint = endSelect.value;
  
  
  document.getElementById("viewChainageSection").style.display = "block";
  if (!startPoint || !endPoint) {
    alert("Select start and end points");
    return;
  }

  // const session_id = getSessionId();
  const payload = {
    roadId: selectedRoadId,
    startPoint: Number(startPoint),
    endPoint: Number(endPoint)
  };


  try {
    const res = await fetch(`${BASE_URL}/create-patch`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    const data = await res.json();

    if (!res.ok) throw new Error(data.error);

    alert(
      `Patch created!\nPatch ID: ${data.patch_id}\nSegments: ${data.segments_inserted}\n Click on Chainage Road to view Patchs`
    );

	await checkRoadInPatchTable(selectedRoadId);
	const chainageYes = document.querySelector('input[name="viewChainage"][value="yes"]');

	if (chainageYes && chainageYes.checked) {

	  // reload patch list
	  await loadPatchesByRoad(selectedRoadId);

	  // reload geometry
	  const resGeo = await fetch(`${BASE_URL}/patch/geometry/${selectedRoadId}`);
	  const geojson = await resGeo.json();

	  const format = new ol.format.GeoJSON();
	  allPatchFeatures = format.readFeatures(geojson, {
	    featureProjection: map.getView().getProjection()
	  });

	  patchSource.clear();
	  patchSource.addFeatures(allPatchFeatures);
	  patchLayer.setVisible(true);

	  // refresh table
	  showPatchTable(selectedRoadId);
	}

  } catch (err) {
    console.error(err);
    alert("Patch creation failed");
  }
});


/*document.getElementById("submitUniqueId").addEventListener("click", async () => {

  const startSelect = document.getElementById("startPoint");
  const endSelect = document.getElementById("endPoint");
  const startPoint = startSelect.value;
  const endPoint = endSelect.value;

  document.getElementById("viewChainageSection").style.display = "block";

  if (!startPoint || !endPoint) {
    alert("Select start and end points");
    return;
  }

  // 🔹 Get project_id and user_id from URL
  const params = new URLSearchParams(window.location.search);
  const project_id = params.get("project_id");
  const user_id = params.get("user_id");

  // 🔹 Build payload including project_id
  const payload = {
    roadId: selectedRoadId,
    startPoint: Number(startPoint),
    endPoint: Number(endPoint),
    project_id: Number(project_id),   // ✅ ADDED
    user_id: Number(user_id)          // ✅ ADDED
  };

  console.log("CREATE PATCH PAYLOAD:", payload);

  try {
    const res = await fetch(`${BASE_URL}/create-patch`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    const data = await res.json();

    if (!res.ok) throw new Error(data.error);

    alert(
      `Patch created!\nPatch ID: ${data.patch_id}\nSegments: ${data.segments_inserted}`
    );

  } catch (err) {
    console.error(err);
    alert("Patch creation failed");
  }

});
*/

/*document.getElementById("senddata").addEventListener("click", async () => {

  try {

    const params = new URLSearchParams(window.location.search);
    const project_id = params.get("project_id");
    const user_id = params.get("user_id");

    const selectedPatchIds = Array.from(
      document.querySelectorAll(".patchCheckbox:checked")
    ).map(cb => cb.value);

    if (selectedPatchIds.length === 0) {
      alert("Please select at least one patch");
      return;
    }

    // STEP 1: Map patches
    const mapResponse = await fetch(
      "${BASE_URL}/map-project-patches",
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          projectId: Number(project_id),
          userId: Number(user_id),
          patchIds: selectedPatchIds
        })
      }
    );

    if (!mapResponse.ok) {
      const errorText = await mapResponse.text();
      throw new Error("Mapping failed: " + errorText);
    }

    // STEP 2: Fetch grouped patches
    const response = await fetch(
      "${BASE_URL}/grouped-patches-by-selection",
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          projectId: Number(project_id),
          patchIds: selectedPatchIds
        })
      }
    );

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }

    const groupedData = await response.json();
    console.log("FINAL GROUPED PATCHES:", groupedData.patches);
    if (!groupedData.patches || groupedData.patches.length === 0) {
      alert("No patches found");
      return;
    }

    // Prepare payload
    const payload = {
      project_id,
      user_id,
      total_patches: groupedData.total_patches,
      patches: groupedData.patches
    };

    // STEP 3: Show confirmation modal
    const modal = document.getElementById("confirmationModal");
    modal.style.display = "flex";

    // YES button
    document.getElementById("confirmDownloadBtn").onclick = async () => {

      modal.style.display = "none";

      try {
        // STEP 4: Send JSON payload
        await fetch("https://eowpkbwc2pvgxw5.m.pipedream.net", {
          method: "POST",
          mode: "no-cors",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });

        // STEP 5: Send image
        exportVisibleMap1();

        console.log("Data and image sent successfully");

      } catch (sendError) {
        console.error("Send failed:", sendError);
      }
    };

    // NO button
    document.getElementById("cancelDownloadBtn").onclick = () => {
      modal.style.display = "none";
    };

  } catch (err) {
    console.error(err);
    alert("Failed to process request");
  }

});*/


/*async function generateMapImage() {
  return new Promise((resolve, reject) => {

    const map = window.olMap;
    if (!map) return reject("Map not initialized");

    map.renderSync();

    setTimeout(() => {
      const viewport = map.getViewport();
      const canvases = viewport.querySelectorAll("canvas");

      if (!canvases.length) return reject("No map canvas found");

      const size = map.getSize();
      const exportCanvas = document.createElement("canvas");
      exportCanvas.width = size[0];
      exportCanvas.height = size[1];

      const ctx = exportCanvas.getContext("2d");

      try {
        canvases.forEach((canvas) => {
          if (canvas.width === 0 || canvas.height === 0) return;
          const parentOpacity = canvas.parentNode?.style?.opacity;
          ctx.globalAlpha = parentOpacity ? Number(parentOpacity) : 1;
          ctx.drawImage(canvas, 0, 0);
        });

        ctx.globalAlpha = 1;

        exportCanvas.toBlob((blob) => {
          const base64 = exportCanvas.toDataURL("image/png");
          resolve({ blob, base64 });
        }, "image/png");

      } catch (err) {
        reject(err);
      }

    }, 300); // slightly safer delay
  });
}

*/



async function generateMapImage() {
  return new Promise((resolve, reject) => {

    const map = window.olMap;
    if (!map) return reject("Map not initialized");

    map.renderSync();

    setTimeout(() => {
      const viewport = map.getViewport();
      const canvases = viewport.querySelectorAll("canvas");

      if (!canvases.length) return reject("No map canvas found");

      const size = map.getSize();
      const exportCanvas = document.createElement("canvas");
      exportCanvas.width = size[0];
      exportCanvas.height = size[1];

      const ctx = exportCanvas.getContext("2d");

      try {
        canvases.forEach((canvas) => {
          if (canvas.width === 0 || canvas.height === 0) return;

          const opacity = canvas.parentNode?.style?.opacity;
          ctx.globalAlpha = opacity ? Number(opacity) : 1;

          const transform = canvas.style.transform;

          if (transform) {
            const matrix = transform
              .match(/^matrix\((.+)\)$/)[1]
              .split(",")
              .map(Number);

            ctx.setTransform(
              matrix[0],
              matrix[1],
              matrix[2],
              matrix[3],
              matrix[4],
              matrix[5]
            );
          } else {
            ctx.setTransform(1, 0, 0, 1, 0, 0);
          }

          ctx.drawImage(canvas, 0, 0);
        });

        ctx.setTransform(1, 0, 0, 1, 0, 0);
        ctx.globalAlpha = 1;

        exportCanvas.toBlob((blob) => {
          const base64 = exportCanvas.toDataURL("image/png");
          resolve({ blob, base64 });
        }, "image/png");

      } catch (err) {
        reject(err);
      }

    }, 300);
  });
}




// document.addEventListener("DOMContentLoaded", function () {

//   const previewBtn = document.getElementById("previewBtn");
//   const previewModal = document.getElementById("previewModal");
//   const previewDetails = document.getElementById("previewDetails");
//   const previewImage = document.getElementById("previewImage");
//   const closePreviewBtn = document.getElementById("closePreviewBtn");

//   previewBtn.addEventListener("click", async function () {

//     try {

//       const params = new URLSearchParams(window.location.search);
//       const project_id = params.get("project_id");
//       const user_id = params.get("user_id");

//       const selectedPatchIds = Array.from(
//         document.querySelectorAll(".patchCheckbox:checked")
//       ).map(cb => cb.value);

//       if (selectedPatchIds.length === 0) {
//         alert("Select at least one patch");
//         return;
//       }

//       const road_id = window.selectedRoadId || "N/A";

//       // Generate map image
//       const { base64 } = await generateMapImage();
//       console.log("Base64 length:", base64?.length);


//       // Fill text details
//       previewDetails.innerHTML = `
//   <div class="preview-row">
//     <span class="preview-label">Project ID</span>
//     <span class="preview-value">${project_id}</span>
//   </div>
//   <div class="preview-row">
//     <span class="preview-label">User ID</span>
//     <span class="preview-value">${user_id}</span>
//   </div>
//   <div class="preview-row">
//     <span class="preview-label">Road ID</span>
//     <span class="preview-value">${road_id}</span>
//   </div>
//   <div class="preview-row">
//     <span class="preview-label">Patch IDs</span>
//     <span class="preview-value">${selectedPatchIds.join(", ")}</span>
//   </div>
// `;


//       // Set image preview
//       previewImage.src = base64;

//       previewImage.onload = () => {
//         console.log("Image loaded. Width:", previewImage.naturalWidth);
//       };

//       previewImage.onerror = () => {
//         console.error("Image failed to load.");
//       };


//       // Show modal
//       previewModal.style.display = "flex";

//     } catch (err) {
//       console.error("Preview failed:", err);
//     }

//   });

//   closePreviewBtn.addEventListener("click", function () {
//     previewModal.style.display = "none";
//   });

// });

document.addEventListener("DOMContentLoaded", function () {

  const sendBtn = document.getElementById("senddata");
  const modal = document.getElementById("previewModal");
  const previewDetails = document.getElementById("previewDetails");
  const previewImage = document.getElementById("previewImage");

	const confirmBtn = document.getElementById("confirmSendBtn");
  const cancelBtn = document.getElementById("cancelSendBtn");

  let finalPayload = null;   // store payload globally for confirm step
  let finalImageBlob = null;

  sendBtn.addEventListener("click", async function () {

    try {

      const params = new URLSearchParams(window.location.search);
      const project_id = params.get("project_id");
      const user_id = params.get("user_id");

      const selectedPatchIds = Array.from(
        document.querySelectorAll(".patchCheckbox:checked")
      ).map(cb => cb.value);

      if (selectedPatchIds.length === 0) {
        alert("Please select at least one patch");
        return;
      }

      // 1️⃣ Map patches
      const mapResponse = await fetch(
        `${BASE_URL}/map-project-patches`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            projectId: Number(project_id),
            userId: Number(user_id),
            patchIds: selectedPatchIds
          })
        }
      );

      if (!mapResponse.ok) {
        throw new Error(await mapResponse.text());
      }

      // 2️⃣ Fetch grouped data
      const response = await fetch(
        `${BASE_URL}/grouped-patches-by-selection`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            projectId: Number(project_id),
            patchIds: selectedPatchIds
          })
        }
      );

      if (!response.ok) {
        throw new Error(await response.text());
      }

      const groupedData = await response.json();

      if (!groupedData.patches || groupedData.patches.length === 0) {
        alert("No patches found");
        return;
      }

      // 3️⃣ Generate Map Image
      const { blob, base64 } = await generateMapImage();

      finalImageBlob = blob;

      // 4️⃣ Prepare payload
      finalPayload = {
        project_id,
        user_id,
       // total_patches: groupedData.total_patches,
        patches: groupedData.patches
      };

      // 5️⃣ Fill Preview
     const roadId = groupedData.patches.length > 0
  ? groupedData.patches[0].roadId
  : "N/A";

const patchIds = groupedData.patches
  .map(p => p.patchId)
  .join(", ");

previewDetails.innerHTML = `
  <div class="preview-row">
    <span class="preview-label">Project ID</span>
    <span class="preview-value">${project_id}</span>
  </div>

  <div class="preview-row">
    <span class="preview-label">User ID</span>
    <span class="preview-value">${user_id}</span>
  </div>

  <div class="preview-row">
    <span class="preview-label">Road ID</span>
    <span class="preview-value">${roadId}</span>
  </div>

  <div class="preview-row">
    <span class="preview-label">Patch ID</span>
    <span class="preview-value">[${patchIds}]</span>
  </div>
`;


      previewImage.src = base64;

      // 6️⃣ Show Modal
      modal.style.display = "flex";

    } catch (err) {
      console.error("Process failed:", err);
      alert("Something went wrong");
    }

  });

  // YES → Send
 /* confirmBtn.addEventListener("click", async function () {

    modal.style.display = "none";

    try {

      // Send JSON
      await fetch("https://kmc.igilesolutions.com/api/v1/writedata", {
        method: "POST",
       //mode: "no-cors",
		headers: {
		        "Content-Type": "application/json",
		        "X-API-KEY": "pk_pn7yHi33jKu5szrtbiiBzbkRy71Uu9eyB66XAJWsp53H4VZ4"  // Your API Key
		      },
        body: JSON.stringify(finalPayload)
      });

      // Send Image
      const formData = new FormData();
      formData.append("file", finalImageBlob, "kanpur_map.png");
	  formData.append("project_id", finalPayload.project_id);
	  //formData.append("patches", JSON.stringify(finalPayload.patches));

      await fetch("https://kmc.igilesolutions.com/api/v1/writedata", {
        method: "POST",
       //mode: "no-cors",
		headers: {
				"Accept": "application/json",
				//"Content-Type": "application/json",
		        "X-API-KEY": "pk_pn7yHi33jKu5szrtbiiBzbkRy71Uu9eyB66XAJWsp53H4VZ4"  // Your API Key
		      },
        body: formData
      });

   //   console.log("Data + Image sent successfully",formData);
	  console.log("Data sent:", finalPayload);
    } catch (err) {
      console.error("Send failed:", err);
    }

  });*/

 

  confirmBtn.addEventListener("click", async function () {

    modal.style.display = "none";

    try {

      const res1 = await fetch("https://kmc.igilesolutions.com/api/v1/writedata", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "X-API-KEY": "pk_pn7yHi33jKu5szrtbiiBzbkRy71Uu9eyB66XAJWsp53H4VZ4"
        },
        body: JSON.stringify(finalPayload)
      });

      console.log("JSON response status:", res1.status);

      const formData = new FormData();
      formData.append("file", finalImageBlob, "kanpur_map.png");
      formData.append("project_id", finalPayload.project_id);

      const res2 = await fetch("https://kmc.igilesolutions.com/api/v1/writedata", {
        method: "POST",
        headers: {
          "Accept": "application/json",
          "X-API-KEY": "pk_pn7yHi33jKu5szrtbiiBzbkRy71Uu9eyB66XAJWsp53H4VZ4"
        },
        body: formData
      });

      console.log("Image response status:", res2.status);

	  if (res1.ok && res2.ok) {

	   

	    document.getElementById("successPopup").style.display = "block";

	  }

    } catch (err) {
      console.error("Send failed:", err);
    }

  });

// CANCEL
 cancelBtn.addEventListener("click", function () {
   modal.style.display = "none";
 });
 document.getElementById("popupOkBtn").addEventListener("click", function(){
   document.getElementById("successPopup").style.display = "none";
 });
});




/*
//--------------final code for sending payload to kmc url----------------------//
document.getElementById("submitUniqueId").addEventListener("click", async () => {
  const startSelect = document.getElementById("startPoint");
  const endSelect = document.getElementById("endPoint");
  const startPoint = startSelect.value;
  const endPoint = endSelect.value;

  if (!startPoint || !endPoint) {
    alert("Select start and end points");
    return;
  }

  // Generate or retrieve session ID (use your existing method to get session ID)
  const session_id = getSessionId();

  const payload = {
    road_id: selectedRoadId,
    startPoint,
    endPoint,
    project_id: projectIdFromUrl,
    user_id: userIdFromUrl,
    session_id
  };

  console.log("PATCH PAYLOAD:", payload); // Log the payload before making the request

  try {
    // Step 1: Create patch via POST request to your backend
    const res = await fetch("${BASE_URL}/create-patch", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    const data = await res.json();

    if (!res.ok) throw new Error(data.error);

    alert(
      `Patch created!\nPatch ID: ${data.patch_id}\nSegments: ${data.segments_inserted}`
    );

    // Step 2: Extract values from the response
    const roadId = selectedRoadId;  // Assuming selectedRoadId is already defined
    const patchId = data.patch_id;  // From the response
    const segments = data.segments_inserted; // Assuming segments inserted data is returned
    const projectId = projectIdFromUrl; // From the URL

    // Log the extracted data for demonstration purposes
    console.log("Extracted Data:", { roadId, patchId, segments, projectId });

    // Step 3: Send the data to the demo URL
    const demoUrl = "https://kmc.igilesolutions.com/api/v1/writedata";  // Replace with the demo URL

    const demoPayload = {
      name: "raghav",  // Example name
      payload: `Road ID: ${roadId}, Patch ID: ${patchId}, Segments: ${segments}, projectId:${projectId}`  // Example payload data
    };

    // Send the data to the demo URL with API Key
    const demoRes = await fetch(demoUrl, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-API-KEY": "pk_QBbEyU3Pl8ItwsIzpqAgLVGiVnA3dyAHL2qkkWs2mMkvsv7l"  // Your API Key
      },
      body: JSON.stringify(demoPayload)
    });

    const demoData = await demoRes.json();

    if (demoRes.ok) {
      console.log("Data sent to demo URL successfully:", demoData);
      alert("Patch data sent to demo URL successfully!");
    } else {
      throw new Error(demoData.error || "Error sending data to demo URL");
    }

    // Fetch session data after patch creation (optional)
    const sessionRes = await fetch(
      `${BASE_URL}/session-patches-grouped?project_id=${projectIdFromUrl}&session_id=${session_id}`
    );

    const sessionData = await sessionRes.json();
    console.log("SESSION PATCH DATA:", sessionData.patches);

  } catch (err) {
    console.error(err);
    alert("Patch creation or demo URL data sending failed");
  }
});
*/

async function checkRoadInPatchTable(roadId) {
  try {
    const res = await fetch(`${BASE_URL}/check-road-patch/${roadId}`);
    const data = await res.json();
    const section = document.getElementById("viewChainageSection");
    if (data.exists) {
      section.classList.remove("hidden");
    } else {
      section.classList.add("hidden");
    }
  } catch (err) {
    console.error("Patch check failed:", err);
  }
}

// Start and End marker sources
var startMarkerSource = new ol.source.Vector();
var endMarkerSource = new ol.source.Vector();


var startMarkerLayer = new ol.layer.Vector({
  source: startMarkerSource,
  style: new ol.style.Style({
    image: new ol.style.Circle({
      radius: 8,
      fill: new ol.style.Fill({
        color: "green"
      }),
      stroke: new ol.style.Stroke({
        color: "black",
        width: 2
      })
    }),

    // ADD THIS BLOCK
    text: new ol.style.Text({
      text: "START",
      offsetY: -18,
      font: "bold 13px Arial",
      fill: new ol.style.Fill({ color: "#000" }),
      stroke: new ol.style.Stroke({ color: "#fff", width: 3 })
    })

  }),
  zIndex: 1000
});
var endMarkerLayer = new ol.layer.Vector({
  source: endMarkerSource,
  style: new ol.style.Style({
    image: new ol.style.Circle({
      radius: 8,
      fill: new ol.style.Fill({
        color: "red"
      }),
      stroke: new ol.style.Stroke({
        color: "black",
        width: 2
      })
    }),

    // ADD THIS BLOCK
    text: new ol.style.Text({
      text: "END",
      offsetY: -18,
      font: "bold 13px Arial",
      fill: new ol.style.Fill({ color: "#000" }),
      stroke: new ol.style.Stroke({ color: "#fff", width: 3 })
    })

  }),
  zIndex: 1000
});
map.addLayer(startMarkerLayer);
map.addLayer(endMarkerLayer);

//--------- Updated event listener to check if a road is selected before proceeding with chainage display logic ---------//
document.querySelectorAll('input[name="viewChainage"]').forEach(radio => {
  radio.addEventListener("change", async (e) => {
    if (e.target.value === "yes") {
      // hideChainageForRoad(selectedRoadId);
      document.getElementById("senddata").style.display = "block";
     // document.getElementById("previewBtn").style.display = "block";
      showPatchTable(selectedRoadId);
      loadPatchesByRoad(selectedRoadId);
      const res = await fetch(`${BASE_URL}/patch/geometry/${selectedRoadId}`);
      const geojson = await res.json();
      const format = new ol.format.GeoJSON();

      allPatchFeatures = format.readFeatures(geojson, {
        featureProjection: map.getView().getProjection()
      });
      patchSource.clear();
      patchSource.addFeatures(allPatchFeatures);
	  
	  patchSource.on('change', function () {

	    startMarkerSource.clear();
	    endMarkerSource.clear();

	    const features = patchSource.getFeatures();
	    if (!features || features.length === 0) return;

	    const patchGroups = {};

	    // Group features by patch id
	    features.forEach(function (f) {

	      const patchId = f.get("patch_id"); // change if your field name is different

	      if (!patchGroups[patchId]) {
	        patchGroups[patchId] = [];
	      }

	      patchGroups[patchId].push(f);

	    });





	    Object.values(patchGroups).forEach(function (patchFeatures) {

	      const startCandidates = {};
	      const endCandidates = {};

	      patchFeatures.forEach(function (f) {

	        const geom = f.getGeometry();
	        if (!geom) return;

	        if (geom.getType() === "LineString") {

	          const coords = geom.getCoordinates();
	          const start = coords[0].join(",");
	          const end = coords[coords.length - 1].join(",");

	          startCandidates[start] = (startCandidates[start] || 0) + 1;
	          endCandidates[end] = (endCandidates[end] || 0) + 1;

	        }

	        else if (geom.getType() === "MultiLineString") {

	          const segments = geom.getCoordinates();

	          segments.forEach(function (seg) {

	            const start = seg[0].join(",");
	            const end = seg[seg.length - 1].join(",");

	            startCandidates[start] = (startCandidates[start] || 0) + 1;
	            endCandidates[end] = (endCandidates[end] || 0) + 1;

	          });

	        }

	      });

	      let startCoord = null;
	      let endCoord = null;

	      Object.keys(startCandidates).forEach(function (coord) {
	        if (!endCandidates[coord]) {
	          startCoord = coord.split(",").map(Number);
	        }
	      });

	      Object.keys(endCandidates).forEach(function (coord) {
	        if (!startCandidates[coord]) {
	          endCoord = coord.split(",").map(Number);
	        }
	      });

	      if (startCoord) {
	        startMarkerSource.addFeature(
	          new ol.Feature({
	            geometry: new ol.geom.Point(startCoord)
	          })
	        );
	      }

	      if (endCoord) {
	        endMarkerSource.addFeature(
	          new ol.Feature({
	            geometry: new ol.geom.Point(endCoord)
	          })
	        );
	      }

	    });

	  });
	  
      patchLayer.setVisible(true);
    } else {
      hidePatchTable();
      hidepatchselect();
      showChainageForSelectedRoad(selectedRoadId);
      patchSource.clear();
      patchLayer.setVisible(false);
      allPatchFeatures = [];
      // closeUpdatePatchPanel();
    }
  });
});

// async function showPatchTable(roadId, patchId = null) {
//   const tableDiv = document.getElementById("ChainageTable");
//   tableDiv.style.display = "block";
//   const url = patchId ? `${BASE_URL}/segments-by-road/${roadId}?patchId=${patchId}` : `${BASE_URL}/segments-by-road/${roadId}`;
//   const res = await fetch(url);
//   const data = await res.json();
//   if (!data.length) {
//     tableDiv.innerHTML = "<p>No data</p>";
//     return;
//   }
//   const cols = Object.keys(data[0]);
//   let html = "<table border='1'><thead><tr>";
//   cols.forEach(c => html += `<th>${c}</th>`);
//   html += "</tr></thead><tbody>";
//   data.forEach(row => {
//     html += "<tr>";
//     cols.forEach(c => html += `<td>${row[c]}</td>`);
//     html += "</tr>";
//   });
//   html += "</tbody></table>";
//   tableDiv.innerHTML = html;
//   //disablePatchTableEdit();

// }
async function showPatchTable(roadId, patchId = null) {
  const tableDiv = document.getElementById("ChainageTable");
  tableDiv.style.display = "block";

  let url = `${BASE_URL}/segments-by-road/${roadId}`;

  if (patchId && Array.isArray(patchId) && patchId.length > 0) {
    url += `?patchId=${patchId.join(",")}`;
  }

  const res = await fetch(url);
  const data = await res.json();

  if (!data.length) {
    tableDiv.innerHTML = "<p>No data</p>";
    return;
  }

  const cols = Object.keys(data[0]);



  const formatHeader = str => str.split("_").map(word => word.charAt(0).toUpperCase() + word.slice(1)).join(" ");

  let html = "<table class='chainage-table'><thead><tr>";

  cols.forEach(c => html += `<th>${formatHeader(c)}</th>`);
  html += "</tr></thead><tbody>";

  data.forEach(row => {
    html += "<tr>";
    cols.forEach(c => html += `<td>${row[c] ?? ""}</td>`);
    html += "</tr>";
  });

  html += "</tbody></table>";
  tableDiv.innerHTML = html;
}

function showpatchselect() {
  document.getElementById("viewpatch-select").classList.remove("hidden");
}
function hidepatchselect() {
  document.getElementById("viewpatch-select").classList.add("hidden");
}

async function loadPatchesByRoad(roadId) {
  const panel = document.getElementById("viewpatch-select");

  panel.innerHTML = "<strong>Select Patch:</strong><br>";
  panel.classList.remove("hidden");

  if (!roadId) return;

  try {
    const response = await fetch(`${BASE_URL}/patches-by-road/${roadId}`);
    const patches = await response.json();

    if (!patches.length) {
      panel.innerHTML += "<em>No patches found</em>";
      return;
    }

    //  ALL option (Radio)
    const allLabel = document.createElement("label");
    const allRadio = document.createElement("input");

    allRadio.type = "radio";
    allRadio.name = "patchAllRadio";
    allRadio.checked = true;

    allRadio.addEventListener("change", () => {
      // Uncheck all checkboxes
      document.querySelectorAll(".patchCheckbox").forEach(cb => cb.checked = false);

      showAllPatches();
      showPatchTable(selectedRoadId);
    });

    allLabel.appendChild(allRadio);
    allLabel.append(" All");
    panel.appendChild(allLabel);
    panel.appendChild(document.createElement("br"));

    //  Patch checkboxes
    patches.forEach(p => {
      const label = document.createElement("label");

      const checkbox = document.createElement("input");
      checkbox.type = "checkbox";
      checkbox.value = p.patch_id;
      checkbox.className = "patchCheckbox";

      checkbox.addEventListener("change", updateSelectedPatches);

      label.appendChild(checkbox);
      label.append(" " + p.patch_id);

      panel.appendChild(label);
      panel.appendChild(document.createElement("br"));
    });

  } catch (err) {
    console.error("Failed to load patches:", err);
  }
}
function updateSelectedPatches() {

  const selectedIds = Array.from(
    document.querySelectorAll(".patchCheckbox:checked")
  ).map(cb => cb.value);

  const allRadio = document.querySelector('input[name="patchAllRadio"]');

  // If any checkbox selected → uncheck ALL
  if (selectedIds.length > 0 && allRadio) {
    allRadio.checked = false;
  }

  patchSource.clear();

  if (selectedIds.length === 0) {
    patchLayer.setVisible(false);
    hidePatchTable();
    return;
  }

  const filtered = allPatchFeatures.filter(f =>
    selectedIds.includes(String(f.get("patch_id")))
  );

  patchSource.addFeatures(filtered);
  patchLayer.setVisible(true);

  const extent = patchSource.getExtent();
    if (extent && !isNaN(extent[0])) {
      map.getView().fit(extent, {
        padding: [80, 80, 80, 80],
        duration: 600,
        maxZoom: 20
      });
    }



  showPatchTable(selectedRoadId, selectedIds);
}
function resetPatchPanel() {
  const panel = document.getElementById("viewpatch-select");
  panel.innerHTML = "";
  panel.classList.add("hidden");
  // reset patch radios
  document.querySelectorAll('input[name="viewChainage"]').forEach(r => {
    r.checked = false;
  });
}
function showAllPatches() {
  patchSource.clear();
  patchSource.addFeatures(allPatchFeatures);
  patchLayer.setVisible(true);
}
function showSinglePatch(patchId) {
  patchSource.clear();
  const filtered = allPatchFeatures.filter(f =>
    f.get("patch_id") === patchId
  );
  patchSource.addFeatures(filtered);
  patchLayer.setVisible(true);
}








function hidePatchTable() {
  const tableDiv = document.getElementById("ChainageTable");
  if (!tableDiv) return;   // 👈 prevents crash
  tableDiv.style.display = "none";
  tableDiv.innerHTML = "";
}

function resetRoadSelectionUI() {
  hidePatchTable();
  document.querySelectorAll('input[name="viewChainage"]').forEach(r => {
    r.checked = false;
  });
  // Hide patch geometry
  patchSource.clear();
  patchLayer.setVisible(false);
}






// document.addEventListener("DOMContentLoaded", function () {
//   const viewChainageSection = document.getElementById("viewChainageSection");
//   const downloadBtnContainer = document.getElementById("downloadBtnContainer");
//   const downloadBtn = document.getElementById("downloadBtn");
//   const confirmationModal = document.getElementById("confirmationModal");
//   const confirmDownloadBtn = document.getElementById("confirmDownloadBtn");
//   const cancelDownloadBtn = document.getElementById("cancelDownloadBtn");

//   // When "Yes" is selected, show the download button
//   const radioYes = document.querySelector('input[name="viewChainage"][value="yes"]');
//   radioYes.addEventListener("change", function () {
//     if (this.checked) {
//       downloadBtnContainer.style.display = "block"; // Show the download button
//     }
//   });

//   // When "Download" button is clicked, show the confirmation modal
//   downloadBtn.addEventListener("click", function () {
//     confirmationModal.style.display = "flex";
//   });

//   // When "Yes" is clicked in the modal, trigger the download action (replace with actual download logic)
//   confirmDownloadBtn.addEventListener("click", function () {
//     alert("Downloading image...");

//     // Hide the modal
//     confirmationModal.style.display = "none";
//   });

//   // When "No" is clicked in the modal, hide the modal
//   cancelDownloadBtn.addEventListener("click", function () {
//     confirmationModal.style.display = "none";
//   });
// });




//----------------------Map Export Functionallity-----------------------//

// async function exportVisibleMap1() {
//   const map = window.olMap;

//   if (!map) {
//     alert("Map not initialized");
//     return;
//   }

//   // Force render
//   map.renderSync();

//   setTimeout(() => {
//     const viewport = map.getViewport();
//     const canvases = viewport.querySelectorAll("canvas");

//     if (!canvases.length) {
//       alert("No map canvas found");
//       return;
//     }

//     const size = map.getSize();
//     const exportCanvas = document.createElement("canvas");
//     exportCanvas.width = size[0];
//     exportCanvas.height = size[1];

//     const ctx = exportCanvas.getContext("2d");

//     try {
//       canvases.forEach((canvas) => {
//         if (canvas.width === 0 || canvas.height === 0) return;

//         const parentOpacity = canvas.parentNode?.style?.opacity;
//         ctx.globalAlpha = parentOpacity ? Number(parentOpacity) : 1;

//         ctx.drawImage(canvas, 0, 0);
//       });

//       ctx.globalAlpha = 1;

//       // === INFO BOX (TOP RIGHT) ===
//       if (window.selectedRoadId && window.selectedRoadName) {
//         const padding = 15;
//         const lineHeight = 24;
//         const boxPadding = 10;

//         ctx.font = "bold 22px Arial, sans-serif";
//         ctx.textAlign = "left";
//         ctx.textBaseline = "top";

//         const lines = [
//           `Road ID: ${selectedRoadId}`,
//           `Name: ${selectedRoadName}`,
//           `Zone: ${selectedZone1}`,
//           `Ward: ${selectedWard1}`
//         ];

//         const widths = lines.map(t => ctx.measureText(t).width);
//         const boxWidth = Math.max(...widths) + boxPadding * 2;
//         const boxHeight = lines.length * lineHeight + boxPadding * 2;

//         const x = size[0] - boxWidth - padding;
//         const y = padding;

//         ctx.fillStyle = "rgba(0,0,0,0.65)";
//         ctx.strokeStyle = "#FFFFFF";
//         ctx.lineWidth = 2;

//         ctx.fillRect(x, y, boxWidth, boxHeight);
//         ctx.strokeRect(x, y, boxWidth, boxHeight);

//         ctx.fillStyle = "#FFFFFF";
//         lines.forEach((line, i) => {
//           ctx.fillText(line, x + boxPadding, y + boxPadding + i * lineHeight);
//         });
//       }

//       // === DOWNLOAD ===

//       exportCanvas.toBlob(async (blob) => {
//         try {
//           const formData = new FormData();
//           formData.append("file", blob, "kanpur_map.png");
//           formData.append("road_id", selectedRoadId);
//           formData.append("road_name", selectedRoadName);
//           formData.append("zone", selectedZone1);
//           formData.append("ward", selectedWard1);

//           await fetch(
//             "https://eowpkbwc2pvgxw5.m.pipedream.net",
//             {
//               method: "POST",
//               mode: "no-cors", //  required for webhook.site
//               body: formData //  browser sets headers automatically
//             }
//           );

//           console.log(" PNG sent successfully");
//         } catch (err) {
//           console.error(" Failed to send PNG", err);
//         }
//       }, "image/png");
//       // document.body.removeChild(link);

//       console.log(" Map export successful");

//     } catch (err) {
//       console.error(" Map export failed:", err);
//       alert(
//         "Map export failed.\n\n" +
//         "Most likely reason:\n" +
//         "• WMS layer without CORS headers\n" +
//         "• crossOrigin not enabled\n\n" +
//         "Check console for details."
//       );
//     }

//     map.renderSync();
//   }, 150);
// }

// Button binding
// document
//   .getElementById("downloadBtn")
//   .addEventListener("click", exportVisibleMap1);














// function openUpdatePatchPanel() {
//   document.getElementById("updatePatchPanel").classList.remove("hidden");
//   document.querySelectorAll('input[name="updatePatchChoice"]').forEach(r => r.checked = false);
// }
// function closeUpdatePatchPanel() {
//   document.getElementById("updatePatchPanel").classList.add("hidden");
// }





// document.querySelectorAll('input[name="updatePatchChoice"]').forEach(radio => {
//   radio.addEventListener("change", e => {

//     if (e.target.value === "yes") {
//       console.log("User chose YES → update patch");
//       const selectedPatch = document.querySelector('input[name="patchRadio"]:checked')?.value;
//       openPatchUpdateForm(selectedRoadId, selectedPatch);
//       // enablePatchTableEdit();     // 🔓 activate table
//        closeUpdatePatchPanel();    // hide choice panel
//     }

//     if (e.target.value === "no") {
//       // disablePatchTableEdit();    // 🔒 keep table locked
//       closeUpdatePatchPanel();
//       closeUpdatePatchForm();
//     }

//   });
// });


//-------------------------update form handling-------------------------//
// async function openPatchUpdateForm(roadId, patchId) {
//   const form = document.getElementById("updatePatchForm");
//   const grid = document.getElementById("patchSegmentGrid");

//   form.classList.remove("hidden");
//   grid.innerHTML = "Loading...";

//   try {
//     const res = await fetch(
//       `${BASE_URL}/segments/${roadId}/${patchId}`
//     );

//     if (!res.ok) {
//       throw new Error("HTTP error " + res.status);
//     }

//     const result = await res.json();

//     // 🔑 backend returns { exists, data }
//     if (!result.exists || !Array.isArray(result.data) || result.data.length === 0) {
//       grid.innerHTML = "<em>No segments found for this patch</em>";
//       return;
//     }

//     const data = result.data;
//     const columns = Object.keys(data[0]);

//     const table = document.createElement("table");


//     // ---------- HEADER ----------
//     const thead = document.createElement("thead");
//     const headerRow = document.createElement("tr");

//     columns.forEach(col => {
//       const th = document.createElement("th");
//       th.textContent = col;

//       headerRow.appendChild(th);
//     });

//     thead.appendChild(headerRow);
//     table.appendChild(thead);

//     // ---------- BODY ----------
//     const tbody = document.createElement("tbody");

//     data.forEach(row => {
//       const tr = document.createElement("tr");

//       columns.forEach(col => {
//         const td = document.createElement("td");
//         td.style.border = "1px solid #ccc";
//         td.style.padding = "4px";

//         if (col === "segment_id") {
//           td.innerHTML = `<strong>${row[col]}</strong>`;
//         } else {
//           const input = document.createElement("input");
//           input.type = "text";
//           input.value = row[col] ?? "";
//           input.style.width = "100px";

//           // future update support
//           input.dataset.segmentId = row.segment_id;
//           input.dataset.field = col;

//           td.appendChild(input);
//         }

//         tr.appendChild(td);
//       });

//       tbody.appendChild(tr);
//     });

//     table.appendChild(tbody);

//     grid.innerHTML = "";
//     grid.appendChild(table);

//   } catch (err) {
//     console.error("Failed to load patch segments:", err);
//     grid.innerHTML = "<em>Error loading patch segments</em>";
//   }
// }
// document.getElementById("cancelPatchUpdate").addEventListener("click", () => {
//   const form = document.getElementById("updatePatchForm");
//   const grid = document.getElementById("patchSegmentGrid");

//   // hide form
//   form.classList.add("hidden");

//   // clear grid to avoid stale data
//   grid.innerHTML = "";

//   // OPTIONAL: remove any selection / highlight on map
//   // clearHighlightedSegments();
// });

// function closeUpdatePatchForm() {
//   document.getElementById("updatePatchForm").classList.add("hidden");
// }

//---------------form handling code is end------------------------//
/*
$(document)
    .ready(
        function () {
           
            $("#apipanel").hide();
            $("#previewBtn").click(
                function () {
                    $("#apipanel").toggle();
                }
            );
           
        });*/
function updateProjectPanelRoad(roadId) {

  const roadCell = document.querySelector(".roadId-cell");

  if (roadCell) {
    roadCell.innerText = roadId || "-";
  }
}

/*document.addEventListener("DOMContentLoaded", async function () {

  const urlParams = new URLSearchParams(window.location.search);
  const projectId = urlParams.get("project_id");

  if (!projectId) {
    console.warn("No project_id found in URL");
    return;
  }

  console.log("Project ID from URL:", projectId);

  try {

    const response = await fetch(
      "https://kmc.igilesolutions.com/api/v1/getdata",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "X-API-KEY": "pk_QBbEyU3Pl8ItwsIzpqAgLVGiVnA3dyAHL2qkkWs2mMkvsv7l"
        },
        body: JSON.stringify({
          project_id: projectId
        })
      }
    );

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error("API Error: " + errorText);
    }

    const result = await response.json();

    if (!result.success) {
      throw new Error(result.message || "API returned success: false");
    }

    const panel = document.getElementById("apipanel");
    const data = result.data;

    if (!data || Object.keys(data).length === 0) {
      panel.innerHTML = "<p>No data available</p>";
      return;
    }

 let html = `
  <div class="project-card">
    <div class="card-header">
      Project Overview<hr>
    </div>

    <div class="table-wrapper">
      <table class="project-table" style="background-color: transparent;color: #f5f0f0;width:auto;">
       <tbody>
 

`;
//<tr > when show road id then use this code below the <tbody>
  // <td class="table-key">Road Id</td>
  // <td class="table-value roadId-cell">${selectedRoadId || "-"}</td>
// </tr>
Object.entries(data).forEach(([key, value]) => {

  const formattedKey = key
    .replace(/_/g, " ")
    .replace(/\b\w/g, c => c.toUpperCase());

  html += `
    <tr>
      <td class="table-key">${formattedKey}</td>
      <td class="table-value">${value ?? "-"}</td>
    </tr>
  `;
});

html += `
        </tbody>
      </table>
    </div>
  </div>
`;



panel.innerHTML = html;


  } catch (err) {
    console.error("API fetch failed:", err);
    document.getElementById("apipanel").innerHTML =
      `<div style="color:red;">Failed to load data</div>`;
  }

});*/







function Project_Info() {
    window.open('https://lookerstudio.google.com/reporting/f5e7018a-ed45-4cb2-8eae-bf1e01cc8eb8', '_blank'); // Open Google in a new tab
}


const uidPanel = document.getElementById("uniqueIdPanel");
const minBtn = document.getElementById("uidMinBtn");
const maxBtn = document.getElementById("uidMaxBtn");

minBtn.addEventListener("click", () => {
  uidPanel.classList.add("minimized");
  minBtn.classList.add("hidden");
  maxBtn.classList.remove("hidden");
});

maxBtn.addEventListener("click", () => {
  uidPanel.classList.remove("minimized");
  uidPanel.classList.remove("maximized");
  maxBtn.classList.add("hidden");
  minBtn.classList.remove("hidden");
});

/* Double click header = fullscreen */
//document.querySelector(".uid-header").addEventListener("dblclick", () => {
  //uidPanel.classList.toggle("maximized");
//});


// Logout functionality
		    $("#logoutButton").click(async function () {
		        if (!confirm("Are you sure you want to logout?")) return;
		        try {
		            await fetch(`${API_BASE_URL}/logout`, {
		                method: "POST",
		                credentials: "include"
		            });
		            // Clear any non-sensitive UI values
		            sessionStorage.clear();
		            window.location.href = "/login/Login2.html";
		        } catch (error) {
		            console.error("Logout failed", error);
		            window.location.href = "/login/Login2.html";
		        }
		    });
			
			
			document.querySelector('.back-icon').addEventListener('click', function() {
			    window.location.href = 'https://kmc.igilesolutions.com/guest-projects?page=6';
			});
