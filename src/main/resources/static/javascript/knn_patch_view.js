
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
});

var base_maps = new ol.layer.Group({
  title: "Base maps",
  layers: [
    new ol.layer.Tile({
      title: "OSM",
      type: "base",
      visible: false,
      source: new ol.source.OSM(),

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
    new ol.layer.Tile({
      title: "Satellite",
      type: "base",
      visible: true,
      source: new ol.source.XYZ({
        //  attributions: ['Powered by Esri',
        //      'Source: Esri, DigitalGlobe, GeoEye, Earthstar Geographics, CNES/Airbus DS, USDA, USGS, AeroGRID, IGN, and the GIS User Community'
        //  ],
        attributionsCollapsible: false,
        url: "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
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


//---------------------Humburger menu code (can be enabled if sidebar functionality is needed in the future)------------------//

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



var knp_road = new ol.layer.Image({
  title: "Road Zone 2",
  //visible: false,   // 👈 START HIDDEN
  source: new ol.source.ImageWMS({
    url: `${GEOSERVER_BASE_URL}/wms?`,
    crossOrigin: "anonymous", //  REQUIRED
    params: {
      LAYERS: "KNN_Summary:segmentszone2roads",
    },
    ratio: 1,
    serverType: "geoserver",
  }),
});

map.addLayer(knp_road);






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






function getProjectIdFromURL() {
  const params = new URLSearchParams(window.location.search);
  return params.get("project_id");
}


async function loadProjectPatchesFromURL() {

  const projectId = getProjectIdFromURL();

  if (!projectId) {
    console.log("No project_id in URL");
    return;
  }

  try {

    // Call external API
    const formData = new FormData();
    formData.append("project_id", projectId);

    const apiRes = await fetch(
      "https://kmc.igilesolutions.com/api/v1/getdata",
      {
        method: "POST",
        headers: {
          "X-API-KEY": "pk_pn7yHi33jKu5szrtbiiBzbkRy71Uu9eyB66XAJWsp53H4VZ4"
        },
        body: formData
      }
    );

    const apiData = await apiRes.json();

    console.log("Project API response:", apiData);

    if (!apiData.success || !apiData.data || !apiData.data.patches) {
      console.warn("No patches in API response");
      return;
    }

    const patches = apiData.data.patches;

    console.log("Patches from API:", patches);

    drawProjectPatchesOnMap(patches, apiData.data);

  } catch (err) {
    console.error("Project load failed:", err);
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




async function drawProjectPatchesOnMap(patches, projectData) {
	window.projectData = projectData;
  try {

    const patchIds = patches.map(p => {
  if (typeof p === "string") return p;
  return p.patch_id || p.patch;
}).filter(Boolean);

console.log("Extracted patch IDs:", patchIds);

    console.log("Fetching geometry for:", patchIds);

    const res = await fetch(
      `${BASE_URL}/api/patch/geometries-by-ids`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ patch_ids: patchIds })
      }
    );



    const geojson = await res.json();
const tableData = geojson.tableData; // :star: NEW
window.fullTableData = tableData;
window.fullTableData = Object.values(
  tableData.reduce((acc, row) => {

    const key = row.segment_id + "_" + row.patch_id; // :star: FIX

    acc[key] = row;

    return acc;

  }, {})
); // :star: ADD THIS
    console.log("Patch GeoJSON:", geojson);

    const format = new ol.format.GeoJSON();

    const features = format.readFeatures(geojson, {
      featureProjection: map.getView().getProjection()
    });

    patchSource.clear();
    patchSource.addFeatures(features);
    updateStartEndMarkers(); // :white_check_mark: FIX
    console.log(tableData);
    renderPatchDataTable(tableData); // :white_check_mark: NEW

    const patchFeatureMap = {};

features.forEach(f => {
  const patchId = f.get("patch_id");

  if (!patchId) return;

  // create array if not exists
  if (!patchFeatureMap[patchId]) {
    patchFeatureMap[patchId] = [];
  }

  // push all segments
  patchFeatureMap[patchId].push(f);
});

// store globally
window.patchFeatureMap = patchFeatureMap;



renderPatchSelector(Object.keys(window.patchFeatureMap));
filterTableBySelectedPatches();
    patchLayer.setVisible(true);

    const extent = patchSource.getExtent();

// check if extent is valid
if (
  extent &&
  !isNaN(extent[0]) &&
  extent[0] !== Infinity &&
  extent[2] !== -Infinity
) {

  map.getView().fit(extent, {
  padding: [20,20,20,20],
  duration: 600,
  maxZoom: 20
});

setTimeout(() => {
  map.getView().setZoom(map.getView().getZoom());
}, 650);

} else {
  console.warn("Invalid or empty extent. Nothing to fit.");
}
// Show project details in table using same API response
if (projectData) {
  renderProjectPopup(projectData);
}
  } catch (err) {
    console.error("Patch geometry load failed:", err);
  }
}

document.addEventListener("DOMContentLoaded", () => {
  loadProjectPatchesFromURL();
});

document.addEventListener("DOMContentLoaded", () => {
  loadProjectPatchesFromURL();
});





document.addEventListener("DOMContentLoaded", () => {
  const btn = document.getElementById("projectReportBtn");
  if (!btn) return;

  btn.addEventListener("click", () => {
    window.open(
      "https://lookerstudio.google.com/reporting/f5e7018a-ed45-4cb2-8eae-bf1e01cc8eb8",
      "_blank"
    );
  });
});



//--------------------popup code---------------------------//
function renderProjectPopup(data){

  const popup = document.getElementById("projectPopup");
  const content = document.getElementById("projectPopupContent");

  if(!data){
    popup.style.display="none";
    return;
  }

  let html="";

  Object.keys(data).forEach(key=>{

    let value=data[key];

    if(key.toLowerCase().includes("image") && value){

      let links = Array.isArray(value) ? value : String(value).split(",");

      const images = links.map(item=>{

        const text = String(item).trim();

        const fileMatch = text.match(/([a-zA-Z0-9-_]+\.(jpg|jpeg|png|webp))/i);

        if(!fileMatch) return "";

        const fileName=fileMatch[1];

        const url=`https://kmc.igile.in/uploads/site_images/${fileName}`;

        return `<a class="popup-image" href="${url}" target="_blank">View Image</a>`;

      }).join("");

      html+=`
      <div class="popup-row">
        <div class="popup-key">${key.replaceAll("_"," ").toUpperCase()}</div>
        <div class="popup-value">${images}</div>
      </div>
      `;

    }else{

      html+=`
      <div class="popup-row">
        <div class="popup-key">${key.replaceAll("_"," ").toUpperCase()}</div>
        <div class="popup-value">${value ?? ""}</div>
      </div>
      `;

    }

  });

  content.innerHTML=html;
  popup.style.display="block";
}


//-------------------- MIN MAX LOGIC ---------------------------//

document.addEventListener("DOMContentLoaded", () => {

  const popup = document.getElementById("projectPopup");
  const minBtn = document.getElementById("projectMinBtn");
  const maxBtn = document.getElementById("projectMaxBtn");

  if(!popup || !minBtn || !maxBtn){
    console.error("Popup elements missing");
    return;
  }

  minBtn.onclick = () => {
    popup.classList.add("minimized");
    minBtn.classList.add("hidden");
    maxBtn.classList.remove("hidden");
  };

  maxBtn.onclick = () => {
    popup.classList.remove("minimized");
    maxBtn.classList.add("hidden");
    minBtn.classList.remove("hidden");
  };

});


//-------------------- CALL ---------------------------//
//renderProjectPopup(projectData);






function attachPatchEvents(){

  document.querySelectorAll("#patchList input").forEach(cb => {

    cb.addEventListener("change", function(){

      const id = this.getAttribute("data-id");
      const features = window.patchFeatureMap[id];

if(!features) return;

if(this.checked){

  features.forEach(f => patchSource.addFeature(f));

}else{

  features.forEach(f => patchSource.removeFeature(f));

}
updateStartEndMarkers();

fitToVisiblePatches();
filterTableBySelectedPatches();

    });

  });

}





function renderPatchSelector(patchIds){

  const listDiv = document.getElementById("patchList");

  let html = "";

  patchIds.forEach(id => {

    html += `
      <div class="patch-item">
        <input type="checkbox" checked data-id="${id}">
        <label>${id}</label>
      </div>
    `;

  });

  listDiv.innerHTML = html;

  attachPatchEvents();
}

function updateStartEndMarkers(){

  startMarkerSource.clear();
  endMarkerSource.clear();

  const features = patchSource.getFeatures();
  if (!features || features.length === 0) return;

  const patchGroups = {};

  // group by patch_id
  features.forEach(f => {
    const patchId = f.get("patch_id");

    if (!patchGroups[patchId]) {
      patchGroups[patchId] = [];
    }

    patchGroups[patchId].push(f);
  });

  Object.values(patchGroups).forEach(patchFeatures => {

    const startCandidates = {};
    const endCandidates = {};

    patchFeatures.forEach(f => {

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

        geom.getCoordinates().forEach(seg => {

          const start = seg[0].join(",");
          const end = seg[seg.length - 1].join(",");

          startCandidates[start] = (startCandidates[start] || 0) + 1;
          endCandidates[end] = (endCandidates[end] || 0) + 1;

        });

      }

    });

    let startCoord = null;
    let endCoord = null;

    Object.keys(startCandidates).forEach(coord => {
      if (!endCandidates[coord]) {
        startCoord = coord.split(",").map(Number);
      }
    });

    Object.keys(endCandidates).forEach(coord => {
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

}

function fitToVisiblePatches(){

  const features = patchSource.getFeatures();

  if (!features || features.length === 0) {
    console.warn("No visible features to fit");
    return;
  }

  // create empty extent
  let extent = features[0].getGeometry().getExtent().slice();

  // merge all extents
  features.forEach(f => {
    const geom = f.getGeometry();
    if (!geom) return;

    const e = geom.getExtent();

    extent[0] = Math.min(extent[0], e[0]);
    extent[1] = Math.min(extent[1], e[1]);
    extent[2] = Math.max(extent[2], e[2]);
    extent[3] = Math.max(extent[3], e[3]);
  });

  // validate extent
  if (
    extent &&
    !isNaN(extent[0]) &&
    extent[0] !== Infinity &&
    extent[2] !== -Infinity
  ) {

    map.getView().fit(extent, {
      padding: [40, 40, 40, 40],
      duration: 500,
      maxZoom: 20
    });

  } else {
    console.warn("Invalid extent after filtering");
  }
}

function renderPatchDataTable(data){

  const tableDiv = document.getElementById("patchDataTable");

  if (!data || data.length === 0) {
    tableDiv.innerHTML = "<p>No data available</p>";
    return;
  }

  const columns = Object.keys(data[0]);

  let html = "<table class='patch-table'>";
  html += "<thead><tr>";

  columns.forEach(col => {
    html += `<th>${col}</th>`;
  });

  html += "</tr></thead><tbody>";

  data.forEach(row => {

    html += "<tr>";

    columns.forEach(col => {
      html += `<td>${row[col] ?? ""}</td>`;
    });

    html += "</tr>";

  });

  html += "</tbody></table>";

  tableDiv.innerHTML = html;
}
function filterTableBySelectedPatches(){

  const checkedPatchIds = Array.from(
    document.querySelectorAll("#patchList input:checked")
  ).map(cb => cb.getAttribute("data-id"));

  if (!checkedPatchIds.length) {
    renderPatchDataTable([]);
    return;
  }

  const filteredData = window.fullTableData.filter(row =>
    checkedPatchIds.includes(String(row.patch_id))
  );

  renderPatchDataTable(filteredData);
}
