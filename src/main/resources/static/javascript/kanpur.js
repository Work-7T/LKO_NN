
const BASE_URL = `${BASE_URL_All}:8060/Kanpur`;
const BASE_URL_ANALYSIS = `${BASE_URL_All}:8060/road_analysis`;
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
//----------------------------------------- sidebar amenities show and hide elements -------------------------
['Bank_Road', 'Park_Road', 'Hospital_Road', 'Hotel_Road', 'Education_Road', 'ShowRoads'].forEach(id => {
    document.getElementById(id).addEventListener('click', showTables); });

function showTables() {
    showElements(['dataTable_summary', 'tableContainer_summary']);
	hideElements([ 'live_legend',   'tableContainer_Road_Age',
	       'tableContainer_summary',
	        'tableContainer_summaryfilter', 
	       'summary-table', 
	   ]);
}

//------------------------------------ summary tables show and hide elements -------------------------
document.getElementById('table_icon').addEventListener('click', showTables2);

function showTables2() {
    showElements(['summary-table']);
	document.getElementById("map").style.height = "100%";
	 document.getElementById("table_data").style.height = "0%";
    hideElements([ 'dataTable_summary', 'tableContainer_summary', 'tableContainer_Road_Age', //'Scoring_dataTable', 'Scoreing_tableContainer','tableContainer_Drain', 'dataTable_Drain',
         'legendBtn', 'live_legend', 'Condition_legend','RoadCategory_legend',
        'Material_legend', 'Ownership_legend' ,'tableContainer_summaryfilter', 'table_data'//'Priority_legend', 'Drain_Type_Legend',
       // 'Drain_Condition_Legend', 'Drain_Material_Legend', 'Drain_Status_Legend'
    ]);
}


$(document)
		    .ready(
		        function () {
		            $("#search-bar").hide();
		            $("#live_legend").hide();
		            $("#legendBtn").click(
		                function () {
		                    $("#live_legend").toggle();
		                }
		            );
		            $("#search-icon").click(
		                function () {
		                    $("#search-bar").toggle();
		                }
		            );
		            $("#road_btn").click(
		                function () {
		                    $("#tableContainer_Road_Age").hide();
		                    $("#tableContainer_summaryfilter").hide();
		                
		                }
		            );
		        });		


var map, geojson, featureOverlay, overlays, style;
var selected, features, layer_name, layerControl;
var content, draw;
var selectedFeature;
// const london = fromLonLat([-0.12755, 51.507222]);

var view = new ol.View({
    projection: "EPSG:4326",
    center: [80.34265472151804,26.43371408707257],
	minZoom:10,
	maxZoom:19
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
                crossOrigin: "anonymous"
            }),
            title: "Outdoor",
            type: "base",
            visible: false,
        }),
        // Satellite Imagery
        new ol.layer.Tile({
            title: "Satellite (Imagery)",
            type: "base",
            visible: true,
            source: new ol.source.XYZ({
                url: "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
                attributions: 'Tiles &copy; <a href="https://www.esri.com/">Esri</a>',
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
                attributions: 'Labels &copy; <a href="https://www.esri.com/">Esri</a>',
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

map.addLayer(base_maps);
/*map.addLayer(overlays);*/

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



//------------------ charts and data ---------------------//
  function data_analysis() {
      //  console.log("data_analysis called");
      // Hide the map container
      document.getElementById('map').style.display = 'none';
      // Show the iframe container
      const iframeContainer = document.getElementById('iframe-container');
      iframeContainer.style.display = 'block';
      //  console.log("iframe-container displayed");
  }
  function closeReport() {
      //  console.log("closeReport called");
      // Hide the iframe container
      const iframeContainer = document.getElementById('iframe-container');
      iframeContainer.style.display = 'none';
      // Show the map container
      document.getElementById('map').style.display = 'block';
  }
  
//-----------------------------------Boundaries------------------------------------//
var zone_boundary = new ol.layer.Image({
    title: "Kanpur Zone Boundary",
    //  extent: [-180, -90, -180, 90],
    source: new ol.source.ImageWMS({
        url: `${GEOSERVER_BASE_URL}/wms?`,
        params: {
            LAYERS: "KNN_Summary:kanpur_zone_boundary",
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
        params: {
            LAYERS: "KNN_Summary:kanpur_ward_boundary",
        },
        ratio: 1,
        serverType: "geoserver",
    }),
});
//overlays.getLayers().push(LNN_Boundary);
map.addLayer(ward_boundary);
/*
var zone2_Road = new ol.layer.Image({
    title: "Road Zone 2",
	visible: false,   // 👈 important
    //  extent: [-180, -90, -180, 90],
    source: new ol.source.ImageWMS({
        url: `${GEOSERVER_BASE_URL}/wms?`,
        params: {
            LAYERS: "KNN_Summary:kanpur_chainage_road_zpone2",
        },
        ratio: 1,
        serverType: "geoserver",
    }),
});
 
//overlays.getLayers().push(LNN_Boundary);
map.addLayer(zone2_Road);
var zone2_Chainage = new ol.layer.Image({
    title: "Chainage Zone 2",
	visible: false,   // 👈 important
    //  extent: [-180, -90, -180, 90],
    source: new ol.source.ImageWMS({
        url: `${GEOSERVER_BASE_URL}/wms?`,
        params: {
            LAYERS: "KNN_Summary:kanpur_chainage_zone2",
        },
        ratio: 1,
        serverType: "geoserver",
    }),
});

//overlays.getLayers().push(LNN_Boundary);
map.addLayer(zone2_Chainage);
document.getElementById("ShowChainage").addEventListener("change", function () {
	const isChecked = this.checked;

    zone2_Chainage.setVisible(this.checked);
     zone2_Road.setVisible(this.checked);
});*/
/*----------------------------------------- javascript for navbar in table---------------------------------------- */
function updateNavBarWithFunctionName(functionName) {
    //  console.log("Updating navbar with function name:", functionName);
    // document.getElementById('featureName').textContent = functionName;

    document.querySelectorAll('.feature_name1').forEach(element => {
        element.textContent = functionName;
    });
}

function minimize1() {
    const topnav = document.getElementById('tableContainer_summary');
	//const topnav1 = document.getElementById('tableContainer');
	const navElements = document.querySelectorAll('.feature_nav');
	    const selection_filter = document.getElementById('dataTable_Road_Age');
	    const selection_filter1 = document.getElementById('tableContainer_Road_Age');
    document.querySelectorAll('.feature_nav').forEach(nav => {
        nav.style.bottom = '3%';
    });

    topnav.style.height = '0%';
	selection_filter.style.height = '0%';
	   selection_filter1.style.height = '0%';
	 //  topnav1.style.height = '3%';

    const legendIds = [
        'Condition_legend',
        'Material_legend',
        'Ownership_legend',
        'CUS_legend',
        'RoadCategory_legend'
    ];

    legendIds.forEach(id => {
        const lg = document.getElementById(id);
        if (lg) {
            lg.classList.remove('legend-visible');
            lg.classList.add('legend-hidden');
            lg.scrollTop = 0;
        }
    });
}



function maximize1() {
    const topnav = document.getElementById('tableContainer_summary');
	//const topnav1 = document.getElementById('tableContainer');
	const navElements = document.querySelectorAll('.feature_nav');
	   const selection_filter = document.getElementById('dataTable_Road_Age');
	   const selection_filter1 = document.getElementById('tableContainer_Road_Age');
    document.querySelectorAll('.feature_nav').forEach(nav => {
        nav.style.bottom = '26%';
    });

    topnav.style.height = '23%';
	selection_filter.style.height = '29%'; // Reduced height when minimized
	   selection_filter1.style.height = '23%'; // Reduced height when minimized
	//   topnav1.style.height = '27%';

    const legendIds = [
        'Condition_legend',
        'Material_legend',
        'Ownership_legend',
        'CUS_legend',
        'RoadCategory_legend'
    ];

    legendIds.forEach(id => {
        const lg = document.getElementById(id);
        if (lg) {
            lg.classList.remove('legend-hidden');
            lg.classList.add('legend-visible');
            lg.scrollTop = 0;
        }
    });
}

//------------------------------------- MULTILINESTRING feature to the map from WKT format
function addMultilinestringFeatureFromWKT(wktString) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wktString, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: '#EB5406',
                width: 3
            })
        })
    });
    map.addLayer(vectorLayer);

    const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
    feature.setId(featureId);
    return feature;

}
function addMultilinestringFeatureFromWKT_parkRoad(wktString) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wktString, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: '#04af70',
                width: 3
            })
        })
    });
    map.addLayer(vectorLayer);

    const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
    feature.setId(featureId);


    return feature;

}
function addMultilinestringFeatureFromWKT_EduRoad(wktString) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wktString, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: '#5c62d6',
                width: 3
            })
        })
    });
    map.addLayer(vectorLayer);

    const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
    feature.setId(featureId);


    return feature;

}
function addMultilinestringFeatureFromWKT_HospitalRoad(wktString) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wktString, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'cyan',
                width: 3
            })
        })
    });
    map.addLayer(vectorLayer);

    const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
    feature.setId(featureId);


    return feature;

}
function addMultilinestringFeatureFromWKT_HotelRoad(wktString) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wktString, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'darkblue',
                width: 3
            })
        })
    });
    map.addLayer(vectorLayer);

    const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
    feature.setId(featureId);


    return feature;

}
// function addMultilinestringFeatureFromWKT_Drain(wktString) {
//     const format = new ol.format.WKT();
//     const feature = format.readFeature(wktString, {
//         dataProjection: 'EPSG:4326',
//         featureProjection: 'EPSG:4326'
//     });

//     const vectorSource = new ol.source.Vector({
//         features: [feature]
//     });

//     const vectorLayer = new ol.layer.Vector({
//         source: vectorSource,
//         style: new ol.style.Style({
//             stroke: new ol.style.Stroke({
//                 color: '#ff0000',
//                 width: 3
//             })
//         })
//     });
//     map.addLayer(vectorLayer);

//     const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
//     feature.setId(featureId);


//     return feature;

// }
function addMultilinestringFeatureFromWKT_Ward(wktString) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wktString, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'red',
                width: 3
            })
        })
    });

    map.addLayer(vectorLayer);

    const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
    feature.setId(featureId);


    return feature;
}
// function addMultilinestringFeatureFromWKT_priority(wktString, priority) {
//     const format = new ol.format.WKT();
//     const feature = format.readFeature(wktString, {
//         dataProjection: 'EPSG:4326',
//         featureProjection: 'EPSG:4326'
//     });

//     // Determine color based on priority
//     let color;
//     switch (priority) {
//         case 'P1':
//             color = '#EB5406';
//             break;
//         case 'P2':
//             color = '#00FF00';
//             break;
//         case 'Not eligible':
//             color = '#FFC300';
//             break;
//         default:
//             color = 'black'; // Default color
//     }

//     const vectorSource = new ol.source.Vector({
//         features: [feature]
//     });

//     const vectorLayer = new ol.layer.Vector({
//         source: vectorSource,
//         style: new ol.style.Style({
//             stroke: new ol.style.Stroke({
//                 color: color,
//                 width: 3
//             })
//         })
//     });

//     const featureId = `feature-${Math.random().toString(36).substr(2, 9)}`;
//     feature.setId(featureId);

//     map.addLayer(vectorLayer);

//     return feature;

// }


/*--------------------------------------- zoom function is to on table ------------------------------------------*/
// Define the style for the highlighted road feature
const highlightedStyle = new ol.style.Style({
    stroke: new ol.style.Stroke({
        color: '#DFFF00',  // Highlight color
        width: 7        // Stroke width for visibility
    })
});

// Store the previously highlighted feature and layer for resetting the highlight
let previouslyHighlightedFeature = null;
let previouslyHighlightedLayer = null;

function zoomToRoadFeature(wkt) {
    const format = new ol.format.WKT();
    const feature = format.readFeature(wkt, {
        dataProjection: 'EPSG:4326',
        featureProjection: map.getView().getProjection()
    });

    const extent = feature.getGeometry().getExtent();
    map.getView().fit(extent, {
        duration: 1000, 
        maxZoom: 18     
    });

    if (previouslyHighlightedFeature && previouslyHighlightedLayer) {
        previouslyHighlightedFeature.setStyle(null);  
        previouslyHighlightedLayer.getSource().removeFeature(previouslyHighlightedFeature); 
        map.removeLayer(previouslyHighlightedLayer);  
    }

    feature.setStyle(highlightedStyle);
    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    const vectorLayer = new ol.layer.Vector({
        source: vectorSource
    });
    map.addLayer(vectorLayer);

    previouslyHighlightedFeature = feature;
    previouslyHighlightedLayer = vectorLayer;
}

function highlightAndScrollToRow(row) {
    //  console.log("Highlighting and scrolling to row: ", row);

    // Array.from(dataTableBody_Drain.querySelectorAll('tr')).forEach(tr => {
    //     tr.classList.remove('highlighted');
    // });
    // Array.from(dataTableBody_Scoring.querySelectorAll('tr')).forEach(tr => {
    //     tr.classList.remove('highlighted');
    // });
    Array.from(dataTableBody_summary.querySelectorAll('tr')).forEach(tr => {
        tr.classList.remove('highlighted');
    });
 //   Array.from(dataTableBody.querySelectorAll('tr')).forEach(tr => {
   //     tr.classList.remove('highlighted');
   // });
    
    row.classList.add('highlighted');
    row.scrollIntoView({
        behavior: 'smooth',  
        block: 'center',    
        inline: 'nearest'   
    });
    //  console.log("Row scrolled into view.");
}

const styleElement = document.createElement('style');
styleElement.innerHTML = `
    tr.highlighted {
        background-color: yellow !important;
        color: red !important;
        z-index: 2001;
    }
`;
document.head.appendChild(styleElement);

// Create a map to associate features with table rows
const featureToRowMap = new Map();

const selectInteraction = new ol.interaction.Select({
    condition: ol.events.condition.click,
    layers: layer => layer instanceof ol.layer.Vector,
    // style: null

});

map.addInteraction(selectInteraction);

// Highlight table row on road feature click and scroll to it
selectInteraction.on('select', function (e) {
    if (e.selected.length > 0) {
        const selectedFeature = e.selected[0];
        //  console.log("Selected feature: ", selectedFeature);

        const featureId = selectedFeature.getId();
     //   //  console.log("Feature ID: ", featureId);

        const associatedRow = featureToRowMap.get(featureId);
        //  console.log("Associated row: ", associatedRow);

        if (associatedRow) {
            highlightAndScrollToRow(associatedRow);

        } else {
            console.warn("No associated row found for the selected feature.");
        }
    } else {
        //  console.log("No feature selected.");
    }
});

//-------------------------------------------All Drains-------------------------//
// ShowDrainage.addEventListener('click', function () {
//     removeCurrentLayer();
//     map.getLayers().getArray().slice().forEach(layer => {
//         if (layer instanceof ol.layer.Vector 
//             // && !isLayerInPreservedList(layer)
//         ) {
//             map.removeLayer(layer);
//         }
//     });
//     map.getOverlays().clear();
//     fetch(`${BASE_URL}/getAllDrainName`, {
//         method: 'POST',
//         headers: {
//             'Content-Type': 'application/json'
//         },
//         body: JSON.stringify({
//             // Add any request body if required
//         })
//     })
//         .then(response => {
//             if (!response.ok) {
//                 throw new Error('Network response was not ok');
//             }
//             return response.json();
//         })
//         .then(responseData => {
//             //  console.log('Received data:', responseData);
//             //  console.log('getting all data');

//             // Clear existing table rows
//             dataTableBody_Drain.innerHTML = '';

//             // Check if 'data' is an array before iterating
//             if (Array.isArray(responseData.data)) {
//                 responseData.data.forEach(item => {
//                     const row = document.createElement('tr');
//                     row.innerHTML = `
//                 <td>${item.gid}</td>
//                 <td>${item.zone_no}</td>
//                 <td>${item.zone_name}</td>
//                 <td>${item.ward_no}</td>                         
//                 <td>${item.ward_name}</td>
//                 <td>${item.ownership}</td>                       
//                 <td>${item.category}</td>
//                 <td>${item.status}</td>
//                 <td>${item.material}</td>
//                 <td>${item.length}</td>
//                 <td>${item.condition}</td>
//                 <td>${item.const_year}</td>
//                 <td>${item.width}</td>
//                 <td>${item.depth}</td>
               

//                 <!-- Add more table data cells as needed -->
//             `;
//                     dataTableBody_Drain.appendChild(row);

//                     // Check if the item has a geom_wkt property
//                     if (item.geom_wkt) {
//                         addMultilinestringFeatureFromWKT_Ward(item.geom_wkt);
//                     }
//                 });
//             } else {
//                 console.error('Expected array but received:', responseData.data);
//                 // Handle non-array data if needed
//             }
//         })
//         .catch(error => {
//             console.error('Error fetching data:', error);
//             // Handle error condition if needed
//         })

//         legendBtn.addEventListener('click', function () {
//             const legends = [ type_legend, live_legend, Priority_legend, Condition_legend, Material_legend, Ownership_legend, 
//                 Drain_Type_Legend, Drain_Condition_Legend, Drain_Material_Legend, Drain_Status_Legend
//             ];
        
//             const isVisible = legends.some(legend => legend.style.display === 'block');
        
//             legends.forEach(legend => {
//                 legend.style.display = isVisible ? 'none' : 'block';
//             });
//         });

// });

//-------------------------------------optimise code of priority ---------------
/*
function priorityBasedScoring(priority, functionName) {
    updateNavBarWithFunctionName(functionName);

     map.getLayers().getArray().slice().forEach(layer => {
            if (layer instanceof ol.layer.Vector) {
                map.removeLayer(layer);
            }
        });
        map.getOverlays().clear();


    // Fetch the data
    fetch(`${BASE_URL}/getPriorityName?priority=${priority}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({})
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        return response.json();
    })
    .then(responseData => {
        //  console.log('Received data:', responseData);

        // Clear existing table rows and mapping
        dataTableBody_Scoring.innerHTML = '';
        featureToRowMap.clear();

        // Check if 'data' is an array before iterating
        if (Array.isArray(responseData.data)) {
            responseData.data.forEach(item => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${item.gis_id}</td>
                    <td>${item.zone_no}</td>
                    <td>${item.zone_name}</td>
                    <td>${item.ward_no}</td>
                    <td>${item.ward_name}</td>
                    <td>${item.ownership}</td>
                    <td>${item.category}</td>
                    <td>${item.road_name}</td>
                    <td>${item.row_meter}</td>
                    <td>${item.row_apr}</td>
                    <td>${item.carriage_w}</td>
                    <td>${item.material}</td>
                    <td>${item.length_km}</td>
                    <td>${item.condition}</td>
                    <td>${item.yoc}</td>
                    <td>${item.cus_class}</td>
                    <td>${item.avg_row}</td>
                    <td>${item.total_leng}</td>
                    <td>${item.network_sc}</td>
                    <td>${item.row_score}</td>
                    <td>${item.bus_stop_s}</td>
                    <td>${item.educati_01}</td>
                    <td>${item.land_score}</td>
                    <td>${item.hospital_s}</td>
                    <td>${item.park_score}</td>
                    <td>${item.total_scor}</td>
                    <td>${item.score_perc}</td>
                    <td>${item.priority}</td>
                `;
                dataTableBody_Scoring.appendChild(row);
                row.addEventListener('click', function () {
                    if (item.geom_wkt) {
                        zoomToRoadFeature(item.geom_wkt);
                        highlightAndScrollToRow(row);
                    }
                });

                if (item.geom_wkt) {
                    const feature = addMultilinestringFeatureFromWKT_priority(item.geom_wkt, item.priority);
                    if (feature) {
                        const featureId = feature.getId();
                        if (featureId) {
                            featureToRowMap.set(featureId, row);
                        } else {
                            console.warn('Feature created but no ID found:', feature);
                        }
                    } else {
                        console.error('Failed to create feature from WKT:', item.geom_wkt);
                    }
                }
            });
        } else {
            console.error('Expected array but received:', responseData.data);
        }
    })
    .catch(error => {
        console.error('Error fetching data:', error);
    });
}

// General function for legend button toggling
function toggleLegend(legendElement, defaultLegend) {
    legendBtn.addEventListener('click', function () {
        if (legendElement.style.display === 'none') {
            defaultLegend.style.display = 'none';
            legendElement.style.display = 'block';
        } else {
            defaultLegend.style.display = 'none';
            legendElement.style.display = 'none';
        }
    });
}

// Event listeners for Priority P1, P2, and Not Eligible buttons
P1.addEventListener('click', function () {
    priorityBasedScoring('P1', "First Priority");
    toggleLegend(Priority_legend, live_legend);
});

P2.addEventListener('click', function () {
    priorityBasedScoring('P2', "Second Priority");
    toggleLegend(Priority_legend, live_legend);
});

Not_Eligible.addEventListener('click', function () {
    priorityBasedScoring('Not eligible', "Not Eligible");
    toggleLegend(Priority_legend, live_legend);
});
*/




//-----------------------------------------------------------------------------

//const dataTableBody_summary = document.getElementById('dataBody_summary');
//const dataTableBody_summaryfilter = document.getElementById('dataBody_summaryfilter');

ShowRoads.addEventListener('click', function () {
    updateNavBarWithFunctionName("All Roads");
    map.getLayers().getArray().slice().forEach(layer => {
        if (layer instanceof ol.layer.Vector
            // && !isLayerInPreservedList(layer)
        ) {
            map.removeLayer(layer);
        }
    });
    map.getOverlays().clear();
    fetch(`${BASE_URL}/getAlltypeName`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            // Add any request body if required
        })
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(responseData => {
          //  //  console.log('Received data:', responseData);
            //  console.log('getting all data');
            // Clear existing table rows
            dataTableBody_summary.innerHTML = '';
            // Check if 'data' is an array before iterating
            if (Array.isArray(responseData.data)) {
                responseData.data.forEach(item => {
                    const row = document.createElement('tr');
             row.innerHTML = `
                               <td>${item.gis_id}</td>
                                <td>${item.road_id}</td>
                               <td>${item.zone_no}</td>
                               <td>${item.zone_name}</td>
                               <td>${item.ward_no}</td>
                            <td>${item.ward_name}</td>
                            <td>${item.ownership}</td>
                           
                             <td>${item.category}</td>
                            <td>${item.road_name}</td>
                         <td>${item.row_meter}</td>
                            <td>${item.row_apr}</td>
                            <td>${item.carriage_w}</td>
                            <td>${item.material}</td>
                            <td>${item.length_km}</td>
                               <td>${item.condition}</td>
                            <td>${item.yoc}</td>
                            <td>${item.cus}</td>
							`;
                    dataTableBody_summary.appendChild(row);
                    // Check if the item has a geom_wkt property
                    if (item.geom_wkt) {
                        addMultilinestringFeatureFromWKT(item.geom_wkt);
                    }
                });
            } else {
                console.error('Expected array but received:', responseData.data);
                // Handle non-array data if needed
            }
        })
        .catch(error => {
            console.error('Error fetching data:', error);
            // Handle error condition if needed
        })
});


//--------------------------------optimise code of sidebar road analysis -----------------------------

function amenitiesRoadAnalysis(endpoint, layerName, featureFunction, elementId) {
    removeCurrentLayer();
    updateNavBarWithFunctionName(layerName);

    // Remove previous vector layers except the park layer
    map.getLayers().getArray().slice().forEach(layer => {
        if (layer instanceof ol.layer.Vector && layer !== parkVectorLayer) {
            map.removeLayer(layer);
        }
    });
    map.getOverlays().clear();

    // --- ✅ Use GET instead of POST ---
    fetch(`${BASE_URL_ANALYSIS}/kanpur/${endpoint}`, {
        method: 'GET'
    })
    .then(response => {
        if (!response.ok) throw new Error('Network response was not ok');
        return response.json();
    })
    .then(responseData => {
       // //  console.log(`Received data for ${layerName}:`, responseData);
		////  console.log(`Received data for ${layerName}:`);


        // Reset UI
        dataTableBody_summary.innerHTML = '';
        featureToRowMap.clear();

        // Handle new flat response structure
        if (Array.isArray(responseData)) {
            const countEntry = responseData[0];
            const features = responseData.slice(1); // skip count

          //  //  console.log(`Total features in ${layerName}:`, countEntry.count);

            features.forEach(item => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${item.gid}</td>
					<td>${item.road_id ||'NA'}</td>
                    <td>${item.zone_no}</td>
                    <td>${item.zone_name}</td>
                    <td>${item.ward_no}</td>
                    <td>${item.ward_name}</td>
                    <td>${item.ownership}</td>
                    <td>${item.category}</td>
                    <td>${item.road_name}</td>
                    <td>${item.row_meter}</td>
                    <td>${item.rowcls}</td>
                    <td>${item.carriage_w}</td>
                    <td>${item.material}</td>
                    <td>${item.length_km ? item.length_km.toFixed(2) : 'N/A'}</td>
                    <td>${item.condition}</td>
                    <td>${item.yoc}</td>
                    <td>${item.cus}</td>
				 `;
				

                dataTableBody_summary.appendChild(row);

                row.addEventListener('click', function () {
                    if (item.geom) {
                        zoomToRoadFeature(item.geom);
                        highlightAndScrollToRow(row);
                    }
                });

                if (item.geom) {
                  //  //  console.log(`WKT String for ${layerName}:`, item.geom);
					//  console.log(`WKT String for ${layerName}:`);
					
                    const feature = featureFunction(item.geom);
                    if (feature) {
                        const featureId = feature.getId();
                        if (featureId) {
                            featureToRowMap.set(featureId, row);
                        }
                    }
                }
            });
        } else {
            console.error(`Expected flat array but got:`, responseData);
        }
		//document.getElementById('content-wrapper').style.display='none';
		//document.getElementById('topnav').style.display='none';
		document.getElementById('tableContainer_summary').style.display='block';
        document.getElementById(elementId).addEventListener('change', function () {
            layer.setVisible(this.checked);
			
        });
    })
    .catch(error => console.error(`Error fetching data for ${layerName}:`, error));
}


Bank_Road.addEventListener('click', () => showAmenityWithRoads('roads-with-atms', 'Bank with Roads', addMultilinestringFeatureFromWKT,'bank','../assets/icons/bank.png','showBanks'));
Park_Road.addEventListener('click', () => showAmenityWithRoads('roads-with-park', 'Park with Roads', addMultilinestringFeatureFromWKT_parkRoad));
Hospital_Road.addEventListener('click', () => showAmenityWithRoads('roads-with-hospital', 'Hospital with Roads', addMultilinestringFeatureFromWKT_HospitalRoad,'hospital','../assets/icons/hospital.png','showHospital'));
Hotel_Road.addEventListener('click', () => showAmenityWithRoads('roads-with-hotel', 'Hotel with Roads', addMultilinestringFeatureFromWKT_HotelRoad,'hotel','../assets/icons/hotel.png','showHotel'));
Education_Road.addEventListener('click', () => showAmenityWithRoads('roads-with-education', 'Educational Institute with Roads', addMultilinestringFeatureFromWKT_EduRoad,'education','../assets/icons/education.png','showEducation'));
/// === COMBINED FUNCTION: Show Roads + Icons ===
function showAmenityWithRoads(roadEndpoint, roadLayerName, roadFeatureFunction, pointType, iconPath, elementId, scale = 0.05) {
    // 1. Show Roads
    amenitiesRoadAnalysis(roadEndpoint, roadLayerName, roadFeatureFunction);

    // 2. Show Icons
    const vectorSource = new ol.source.Vector();
    const iconLayer = createVectorLayer(vectorSource);
    map.addLayer(iconLayer);

    const iconStyle = createIconStyle(iconPath, scale);
    amenitiesFeatures(pointType, iconStyle, vectorSource, iconLayer, elementId);
}

/*----------------------------------------------------slum Data--------------------------------------------------*/
// Define your polygon style
// Define the polygon style for the slum boundaries
/*var SlumStyle = new ol.style.Style({
    fill: new ol.style.Fill({
        color: 'Transparent', // Green color with 50% opacity
    }),
    stroke: new ol.style.Stroke({
        color: 'cyan', // Cyan border#8816b8
        width: 4,
    }),
});

// Define the slum vector source and layer
var SlumVectorSource = new ol.source.Vector();
var SlumVectorLayer = new ol.layer.Vector({
    source: SlumVectorSource,
    visible: false // Initially not visible
});

// Add the vector layer to the map
map.addLayer(SlumVectorLayer);

// Handle the checkbox to toggle visibility of the vector layer
document.getElementById('Slum_Boundary').addEventListener('change', function () {
    SlumVectorLayer.setVisible(this.checked);
});

// Fetch the MultiPolygon data using a POST request and add it to the layer
fetch(`${BASE_URL}/getSlumBoundry`, {
    method: 'POST', // Use POST method
    headers: {
        'Content-Type': 'application/json' // Set the content type to JSON
    },
    body: JSON.stringify({ /* Include any data to send with the POST request */ //})
/*})
    .then(response => {
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        return response.json();
    })
    .then(data => {
        // Log the data to understand its structure
        //  console.log('Fetched data:', data);

        // Check if data and data.data are defined
        if (!data || !Array.isArray(data.data)) {
            throw new Error('Invalid data format: expected an object with an array in "data" property.');
        }

        var format = new ol.format.WKT();
        var features = data.data.map(function (ann_slum_boundary) {
            //  console.log("WKT Geometry:", ann_slum_boundary.geom_point);

            try {
                var feature = format.readFeature('MULTIPOLYGON' + ann_slum_boundary.geom_point.slice(12), {
                    dataProjection: 'EPSG:4326', // Assuming WKT data is in EPSG:4326
                    featureProjection: 'EPSG:4326' // Assuming map view is EPSG:3857 (Web Mercator)
                });

                feature.setStyle(SlumStyle); // Apply the style to the feature
                feature.set('name', ann_slum_boundary.name); // Add the slum name as an attribute
                return feature;
            } catch (error) {
                console.error('Error converting WKT to Feature:', ann_slum_boundary.geom_point, error);
                return null;
            }
        }).filter(Boolean); // Filter out null features if any WKT parsing fails

        SlumVectorSource.addFeatures(features); // Add all features to the source
        //  console.log('Slum features added:', features);

        // Adjust the map view to fit the extent of the features
        if (features.length > 0) {
            map.getView().fit(SlumVectorSource.getExtent(), {
                size: map.getSize(),
                maxZoom: 12
            });
        }
    })
    .catch(error => console.error('Error fetching slum data:', error));
*/
//----------------------------------------All amenities popup Data-------------------------//
// Popup initialization
var popupContainer = document.getElementById("popup_1");

var popup = new ol.Overlay({
    element: document.getElementById('popup'),
    positioning: 'bottom-center',
    stopEvent: false,
    offset: [0, -20],
});
map.addOverlay(popup);


map.on('singleclick', function (evt) {

    /* ==============================
       1️⃣ VECTOR POINT POPUP (UNCHANGED)
       ============================== */

    let pointClicked = false;

    map.forEachFeatureAtPixel(evt.pixel, function (feature) {

        if (feature.getGeometry().getType() === 'Point') {

            // 🔒 YOUR CODE — NOT TOUCHED
            var coordinates = feature.getGeometry().getCoordinates();
            var name = feature.get('name');
            var address = feature.get('address');
            var phonenumbe = feature.get('phone_no');

            popup.getElement().innerHTML =
                '<strong style="color:blue">Name -</strong> ' + (name || 'N/A') +
                '<br><br><strong style="color:blue">Address -</strong> ' + (address || 'N/A') +
                '<br><br><strong style="color:blue">Phone No. -</strong> ' + (phonenumbe || 'N/A');

            popup.setPosition(coordinates);

            pointClicked = true;
            return true; // stop further checks
        }
    });

    if (pointClicked) return; // ✅ priority to point popup

    /* ==============================
       COMMON VALUES FOR WMS
       ============================== */

    const resolution = map.getView().getResolution();
    const projection = map.getView().getProjection();

    /* ==============================
       2️⃣ CHAINAGE POPUP (WMS – POINT)
       ============================== 

    const chainageUrl = zone2_Chainage.getSource().getFeatureInfoUrl(
        evt.coordinate,
        resolution,
        projection,
        { INFO_FORMAT: 'application/json', FEATURE_COUNT: 1 }
    );

    if (chainageUrl) {
        fetch(chainageUrl)
            .then(r => r.json())
            .then(data => {
                if (data.features && data.features.length > 0) {
                    const p = data.features[0].properties;

                    popup.getElement().innerHTML = `
                        <strong>Chainage</strong><br>
                        <strong>Chainage I:</strong> ${p.chainage_id || 'N/A'}<br>
                        <strong>Road ID:</strong> ${p.road_id || 'N/A'}
                    `;
                    popup.setPosition(evt.coordinate);
                }
            });
    }

    /* ==============================
       3️⃣ ROAD POPUP (WMS – LINE)
       ============================== 

    const roadUrl = zone2_Road.getSource().getFeatureInfoUrl(
        evt.coordinate,
        resolution,
        projection,
        { INFO_FORMAT: 'application/json', FEATURE_COUNT: 1 }
    );

    if (roadUrl) {
        fetch(roadUrl)
            .then(r => r.json())
            .then(data => {
                if (data.features && data.features.length > 0) {
                    const properties = data.features[0].properties;

                    popup.getElement().innerHTML = `
					<div style="
								position:relative;
								            background: rgb(255 255 255 / 90%);
								            color: rgba(0, 0, 0, 1);
								            padding: 10px 13px;
								            border-radius: 10px;
								            border-left: 4px solid #3772a7ff;
								            box-shadow: 0 2px 10px rgba(240, 235, 235, 0.5);
								            font-family: 'Segoe UI', Roboto, sans-serif;
								            font-size: 14px;
								            line-height: 1.5;
								            max-width: 330px;
						">
						<span id="popupCloseBtn"
						            style="
						                position:absolute;
						                top:6px;
						                right:0px;
						                cursor:pointer;
						                font-size:20px;
						                color:#ff0000;
						                font-weight:bold;
						            ">&times;</span>
					<h3 style="margin-top:0; margin-bottom:8px; font-size:21px; color:brown;
										                  font-weight:900; border-bottom:1px solid #2a6194ff; padding-bottom:4px;">
										           Road Information
										       </h3>
							  <div class="row-line"><strong>Zone No :</strong> ${properties.zone_no || 'N/A'}</div>		
							  <div class="row-line"><strong>Road ID :</strong> ${properties.road_id || 'N/A'}</div>
							  <div class="row-line" ><strong>Zone Name :</strong> ${properties.zone_name || 'N/A'}</div>
							  <div class="row-line"><strong>Ward No :</strong> ${properties.ward_no || 'N/A'}</div>
							  <div class="row-line"><strong>Ward Name :</strong> ${properties.ward_name || 'N/A'}</div>
							  <div class="row-line"><strong>Right of Way :</strong> ${properties.row_meter || 'N/A'}</div>
							  <div class="row-line"><strong>Carriage Width :</strong> ${properties.carriage_w || 'N/A'}</div>
							  <div class="row-line"><strong>Category :</strong> ${properties.category || 'N/A'}</div>
							  <div class="row-line"><strong>Condition :</strong> ${properties.condition || 'N/A'}</div>
							  <div class="row-line"><strong>Material :</strong> ${properties.material || 'N/A'}</div>
							  <div class="row-line"><strong>Ownership :</strong> ${properties.ownership || 'N/A'}</div>
							  <div class="row-line"><strong>Length (Km) :</strong> ${
							  	      properties.length_km !== null && properties.length_km !== undefined
							  	          ? Number(properties.length_km).toFixed(2)
							  	          : 'N/A'
							  	  }</div>  <div class="row-line"><strong>Road Name :</strong> ${properties.road_name || 'N/A'}</div>
							</div>
                    `;
                    popup.setPosition(evt.coordinate);
                }
            });
    }*/
});


// Handle pointer move to change cursor style when hovering over features
map.on('pointermove', function (event) {
    var hit = map.hasFeatureAtPixel(event.pixel);
    map.getTargetElement().style.cursor = hit ? 'pointer' : '';
});

 //----------------------------------optimise amenities-----------------------------
function createIconStyle(iconPath, scale = 0.05) {
    return new ol.style.Style({
        image: new ol.style.Icon({
            anchor: [0.5, 1],
            src: iconPath,
            scale: scale,
        })
    });
}

function createVectorLayer(source) {
    return new ol.layer.Vector({
        source: source,
        visible: false
    });
}

function amenitiesFeatures(type, iconStyle, vectorSource, layer, elementId) {
//	//  console.log("The URL is:", `${BASE_URL}/getLocationData?type=${type}`);
    fetch(`${BASE_URL}/getLocationData?type=${type}`)
        .then(response => response.json())
        .then(data => {
            const features = data.data.map(point => {
                try {
					let coordsText = point.geom_point
					                    .replace('MULTIPOINT((', '')
					                    .replace('))', '')
					                    .replace('POINT(', '')
					                    .replace(')', '');      
										const coords = coordsText.trim().split(' ');
										const lonLat = [parseFloat(coords[0]), parseFloat(coords[1])];

                    const feature = new ol.Feature({
                        geometry: new ol.geom.Point(lonLat),
                        name: point.name,
                        address: point.address,
                        phonenumbe: point.phonenumbe
                    });

                    feature.setStyle(iconStyle);
                    return feature;
                } catch (error) {
                    console.error(`Error adding ${type} feature:`, error);
                }
            }).filter(Boolean);

            vectorSource.addFeatures(features);
            ////  console.log(`${type} features added:`, features);

            document.getElementById(elementId).addEventListener('change', function () {
                layer.setVisible(this.checked);
            });
        })
        .catch(error => console.error(`Error fetching ${type} data:`, error));
}

// Location Types and Fetching Features for Points
const locationTypes = [
    { type: 'bank', icon: '../assets/icons/bank.png', id: 'showBanks' },
    { type: 'bus', icon: '../assets/icons/bus.png', id: 'showBus' },
    { type: 'car_charging', icon: '../assets/icons/charging.png', id: 'showCar' },
    { type: 'hospital', icon: '../assets/icons/hospital.png', id: 'showHospital' },
    { type: 'education', icon: '../assets/icons/education.png', id: 'showEducation' },
    { type: 'hotel', icon: '../assets/icons/hotel.png', id: 'showHotel' },
    { type: 'petrol', icon: '../assets/icons/fuel.png', id: 'showPetrol' },
     { type: 'graveyard', icon: '../assets/icons/graveyard.png', id: 'showGraveyard' },
     { type: 'religious', icon: '../assets/icons/Book.png', id: 'showReligious' },
    { type: 'post_office', icon: '../assets/icons/post-office.png', id: 'showPostOffice' },
   { type: 'central_gov', icon: '../assets/icons/CentralGov.png', id: 'showCentralGov' },
   { type: 'state_gov', icon: '../assets/icons/State.png', id: 'showStateGov', scale: 0.02 },
     { type: 'stadium', icon: '../assets/icons/stadium.png', id: 'showStadium' } // Added Stadium
];

locationTypes.forEach(location => {
    const vectorSource = new ol.source.Vector();
    const vectorLayer = createVectorLayer(vectorSource);
    map.addLayer(vectorLayer);

    const iconStyle = createIconStyle(location.icon, location.scale || 0.05);
    amenitiesFeatures(location.type, iconStyle, vectorSource, vectorLayer, location.id);
});




//------------------------------------------------park---------------------//

// Define your polygon style
var polygonStyle = new ol.style.Style({
    fill: new ol.style.Fill({
        color: 'rgba(0, 150, 0, 0.5)', // Green color with 50% opacity
    }),
    stroke: new ol.style.Stroke({
        color: '#00FF00', // Green border
        width: 2,
    }),
});

// Define the park vector source and layer
var parkVectorSource = new ol.source.Vector();
var parkVectorLayer = new ol.layer.Vector({
    source: parkVectorSource,
    visible: false // Initially not visible
});

map.addLayer(parkVectorLayer);

// Handle the checkbox to toggle visibility of the vector layer
document.getElementById('showParks').addEventListener('change', function () {
    parkVectorLayer.setVisible(this.checked);
});

// Fetch the MultiPolygon data and add it to the layer
fetch(`${BASE_URL}/getPark_newName`)
    .then(response => {
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        return response.json();
    })
    .then(data => {
        // Log the data to understand its structure
      //  //  console.log('Fetched data:', data);

        // Check if data and data.data are defined
        if (!data || !Array.isArray(data.data)) {
            throw new Error('Invalid data format: expected an object with an array in "data" property.');
        }

        var format = new ol.format.WKT();
        var features = data.data.map(function (park) {
             //  //  console.log("WKT Geometry:", park.geom_point);

            try {
                var feature = format.readFeature(park.geom_point, {
                    dataProjection: 'EPSG:4326', // Assuming WKT data is in EPSG:4326
                    featureProjection: 'EPSG:4326' // Assuming map view is EPSG:4326 (change to EPSG:3857 if needed)
                });

                feature.setStyle(polygonStyle); // Apply the style to the feature
                feature.set('name', park.name); // Add the park name as an attribute
                return feature;
            } catch (error) {
                console.error('Error converting WKT to Feature:', park.geom_point, error);
                return null;
            }
        }).filter(Boolean); // Filter out null features if any WKT parsing fails

        parkVectorSource.addFeatures(features); // Add all features to the source
     //   //  console.log('Park features added:', features);

        // Adjust the map view to fit the extent of the features
        if (features.length > 0) {
            map.getView().fit(parkVectorSource.getExtent(), {
                size: map.getSize(),
                maxZoom: 12
            });
        }
    })
    .catch(error => console.error('Error fetching park data:', error));


// function createPolygonStyle() {
//     return new ol.style.Style({
//         fill: new ol.style.Fill({
//             color: 'rgba(0, 150, 0, 0.5)', // Green color with 50% opacity
//         }),
//         stroke: new ol.style.Stroke({
//             color: '#00FF00', // Green border
//             width: 2,
//         }),
//     });
// }

// // Fetch and Add Polygon Features for Parks
// function park_amenityFeature(url, vectorSource, layer, elementId) {
//     fetch(url)
//         .then(response => {
//             if (!response.ok) {
//                 throw new Error('Network response was not ok');
//             }
//             return response.json();
//         })
//         .then(data => {
//             // Log the data to understand its structure
//             //  console.log('Fetched park data:', data);

//             if (!data || !Array.isArray(data.data)) {
//                 throw new Error('Invalid data format: expected an object with an array in "data" property.');
//             }

//             var format = new ol.format.WKT();
//             var features = data.data.map(function (park) {
//                 //  console.log("WKT Geometry:", park.geom_point);

//                 try {
//                     var feature = format.readFeature(park.geom_point, {
//                         dataProjection: 'EPSG:4326', // Assuming WKT data is in EPSG:4326
//                         featureProjection: 'EPSG:4326' // Assuming map view is EPSG:4326 (change to EPSG:3857 if needed)
//                     });

//                     feature.setStyle(createPolygonStyle()); // Apply polygon style to the feature
//                     feature.set('name', park.name); // Add park name as an attribute
//                     return feature;
//                 } catch (error) {
//                     console.error('Error converting WKT to Feature:', park.geom_point, error);
//                     return null;
//                 }
//             }).filter(Boolean);

//             vectorSource.addFeatures(features); // Add features to the source
//             //  console.log('Park features added:', features);

//             // Adjust map view to fit the extent of the features
//             if (features.length > 0) {
//                 map.getView().fit(vectorSource.getExtent(), {
//                     size: map.getSize(),
//                     maxZoom: 12
//                 });
//             }

//             document.getElementById(elementId).addEventListener('change', function () {
//                 layer.setVisible(this.checked);
//             });
//         })
//         .catch(error => console.error('Error fetching park data:', error));
// }

// // Add Park Layer (Polygon-based)
// const parkVectorSource = new ol.source.Vector();
// const parkVectorLayer = createVectorLayer(parkVectorSource);
// map.addLayer(parkVectorLayer);

// // Fetch and add park features
// park_amenityFeature(`${BASE_URL}/getPark_newName`, parkVectorSource, parkVectorLayer, 'showParks');



//------------------------ query panel ---------------------------------/ /
document.getElementById('load-layer').addEventListener('click', function () {
     
     document.getElementById('summary-table').style.display = 'none';
      document.getElementById('tableContainer_summary').style.display = 'none';
    const loadLayer = document.getElementById('table_data');
    if (loadLayer.style.display === 'none' || loadLayer.style.display === '') {
        loadLayer.style.display = 'flex';
    } else {
        loadLayer.style.display = 'none';
    }
});

draw_type.onchange = function () {
    map.removeInteraction(draw1);
    if (draw) {
        map.removeInteraction(draw);
        map.removeOverlay(helpTooltip);
        map.removeOverlay(measureTooltip);
    }
    if (vectorLayer) {
        vectorLayer.getSource().clear();
    }
    if (vector1) {
        vector1.getSource().clear();
        // $('#table').empty();
    }
    if (measureTooltipElement) {
        var elem = document.getElementsByClassName("tooltip tooltip-static");
        //$('#measure_tool').empty();
        //alert(elem.length);
        for (var i = elem.length - 1; i >= 0; i--) {
            elem[i].remove();
            //alert(elem[i].innerHTML);
        }
    }
    add_draw_Interaction();
};
var source1 = new ol.source.Vector({
    wrapX: false,
});
var vector1 = new ol.layer.Vector({
    source: source1,
});
map.addLayer(vector1);
var draw1;
// layer dropdown query
$(document).ready(function () {
    $.ajax({
        type: "GET",
        url: `${GEOSERVER_BASE_URL}/wfs?request=getCapabilities`,
        dataType: "xml",
        success: function (xml) {
            var select = $("#layer");
            const targetLayer = "KNN_Summary:kanpur_road_net"; // your desired layer

            $(xml)
                .find("FeatureType")
                .each(function () {
                    var name = $(this).find("Name").text().trim();

                    if (name === targetLayer) {
                        select.append(
                            `<option class='ddindent' value='${name}'>${name}</option>`
                        );
                    }
                });
        },
        error: function (xhr, status, error) {
            console.error("GeoServer request failed:", error);
        },
    });
});

// attribute dropdown
$(function () {
    $("#layer").change(function () {
        var attributes = document.getElementById("attributes");
        var length = attributes.options.length;
        for (i = length - 1; i >= 0; i--) {
            attributes.options[i] = null;
        }
        var value_layer = $(this).val();
        attributes.options[0] = new Option("Select attributes", "");
        //  alert(url);
        $(document).ready(function () {
            $.ajax({
                type: "GET",
                url:
                    `${GEOSERVER_BASE_URL}/wfs?service=WFS&request=DescribeFeatureType&version=1.1.0&typeName=` +
                    value_layer,
                dataType: "xml",
                success: function (xml) {
                    var select = $("#attributes");
                    //var title = $(xml).find('xsd\\:complexType').attr('name');
                    //  alert(title);
                    $(xml)
                        .find("xsd\\:sequence")
                        .each(function () {
                            $(this)
                                .find("xsd\\:element")
                                .each(function () {
                                    var value = $(this).attr("name");
                                    //alert(value);
                                    var type = $(this).attr("type");
                                    //alert(type);
                                    if (value != "geom" && value != "the_geom") {
                                        select.append(
                                            "<option class='ddindent' value='" +
                                            type +
                                            "'>" +
                                            value +
                                            "</option>"
                                        );
                                    }
                                });
                        });
                },
            });
        });
    });
});
// // operator combo
// // operator combo
$(function () {
    $("#attributes").change(function () {
        var operator = document.getElementById("operator");
        var length = operator.options.length;
        for (i = length - 1; i >= 0; i--) {
            operator.options[i] = null;
        }
        var value_type = $(this).val();
        // alert(value_type);
        var value_attribute = $("#attributes option:selected").text();
        operator.options[0] = new Option("Select operator", "");
        if (
            value_type == "xsd:short" ||
            value_type == "xsd:int" ||
            value_type == "xsd:double" ||
             value_type == "xsd:string" ||  
               value_type.includes("float") ||
            value_type.includes("decimal")||
            value_type == "xsd:long"
        ) {
            var operator1 = document.getElementById("operator");
            operator1.options[1] = new Option("Greater than", ">");
            operator1.options[2] = new Option("Less than", "<");
          //   operator1.options[3] = new Option("Like", "ILike");
            operator1.options[3] = new Option("Equal to", "=");
              operator1.options[4] = new Option('Between', 'BETWEEN');
        } else if (value_type == "xsd:string") {
            var operator1 = document.getElementById("operator");
            operator1.options[1] = new Option("Greater than", ">");
            operator1.options[2] = new Option("Less than", "<");
         //   operator1.options[3] = new Option("Like", "ILike");
             operator1.options[3] = new Option("Equal to", "=");
        }
    });
});

var highlightStyle = new ol.style.Style({
    fill: new ol.style.Fill({
        color: "rgba(255,0,0,0.3)",
    }),
    stroke: new ol.style.Stroke({
        color: "yellow",
        width: 3,
    }),
    image: new ol.style.Circle({
        radius: 10,
        fill: new ol.style.Fill({
            color: "white",
        }),
    }),
});
// function for finding row in the table when feature selected on map
function findRowNumber(cn1, v1) {
    var table = document.querySelector("#table");
    var rows = table.querySelectorAll("tr");
    var msg = "No such row exist";
    for (i = 1; i < rows.length; i++) {
        var tableData = rows[i].querySelectorAll("td");
        if (tableData[cn1 - 1].textContent == v1) {
            msg = i;
            break;
        }
    }
    return msg;
}
// function for loading query
function query() {
    $("#table").empty();
    if (geojson) {
        map.removeLayer(geojson);
    }
    if (selectedFeature) {
        selectedFeature.setStyle();
        selectedFeature = undefined;
    }
    if (vector1) {
        vector1.getSource().clear();
        // $('#table').empty();
    }
    //alert('jsbchdb');
    var layer = document.getElementById("layer");
    var value_layer = layer.options[layer.selectedIndex].value;
    //alert(value_layer);
    var attribute = document.getElementById("attributes");
    var value_attribute = attribute.options[attribute.selectedIndex].text;
    var operator = document.getElementById("operator");
    var value_operator = operator.options[operator.selectedIndex].value;
    //alert(value_operator);
    var txt = document.getElementById("value");
    var value_txt = txt.value;
    let cqlFilter = "";

if (value_operator === "BETWEEN") {

    const parts = value_txt.split(",");

    if (parts.length !== 2) {
        alert("For BETWEEN, enter value as: min,max");
        return;
    }

    const minVal = parts[0].trim();
    const maxVal = parts[1].trim();

    cqlFilter = `${value_attribute} BETWEEN ${minVal} AND ${maxVal}`;

} 
else if (value_operator === "ILike") {

    cqlFilter = `${value_attribute} ILIKE '%${value_txt}%'`;

} 
else {

    cqlFilter = `${value_attribute} ${value_operator} '${value_txt}'`;
}

    // if (value_operator == "ILike") {
    //     value_txt = "'" + value_txt + "%25'";
    //     //alert(value_txt);
    //     //value_attribute = 'strToLowerCase('+value_attribute+')';
    // } else {
    //     value_txt = value_txt;
    //     //value_attribute = value_attribute;
    // }
    //alert(value_txt);
    var url =
       
        `${GEOSERVER_BASE_URL}/ows?service=WFS&version=1.1.0&request=GetFeature&typeName=${value_layer}&CQL_FILTER=${encodeURIComponent(cqlFilter)}&outputFormat=application/json`;
    ////  console.log(url);
    style = new ol.style.Style({
        fill: new ol.style.Fill({
            color: "rgba(255, 255, 255, 0.2)",
        }),
        stroke: new ol.style.Stroke({
            color: "#8ECAED",
            width: 5,
        }),
        image: new ol.style.Circle({
            radius: 5,
            fill: new ol.style.Fill({
                color: "#8ECAED",
            }),
        }),
    });
    geojson = new ol.layer.Vector({
        //title:'dfdfd',
        //title: '<h5>' + value_crop+' '+ value_param +' '+ value_seas+' '+value_level+'</h5>',
        source: new ol.source.Vector({
            url: url,
            format: new ol.format.GeoJSON(),
        }),
        style: style,
    });
    geojson.getSource().on("addfeature", function () {
        //alert(geojson.getSource().getExtent());
        map.getView().fit(geojson.getSource().getExtent(), {
            duration: 1590,
            size: map.getSize(),
        });
    });
    //overlays.getLayers().push(geojson);
    map.addLayer(geojson);
    $.getJSON(url, function (data) {
        var col = [];
        col.push("id");
        for (var i = 0; i < data.features.length; i++) {
            for (var key in data.features[i].properties) {
                if (col.indexOf(key) === -1) {
                    col.push(key);
                }
            }
        }
		var table = document.createElement("table");
				table.setAttribute("class", "table table-hover table-striped");
				table.setAttribute("id", "table");

				var caption = document.createElement("caption");
				caption.setAttribute("id", "caption");
				caption.style.captionSide = "top";
				caption.style.backgroundColor = "#51929F";
				caption.style.color = "black";
				caption.style.padding = "6px";

				// 🔹 TEXT (Number of Features)
				var text = document.createElement("b");
				text.style.fontWeight = "900";
				text.style.color = "black";
				text.style.fontSize = "small";
				text.innerText = "Number of Features : " + data.features.length;

				// 🔹 CANCEL BUTTON
				var cancelBtn = document.createElement("button");
				cancelBtn.innerText = "✖";
				cancelBtn.style.marginLeft = "87%";
				cancelBtn.style.cursor = "pointer";
				cancelBtn.style.fontSize = "12px";
				cancelBtn.style.border = "none";
				cancelBtn.style.background = "transparent";
				cancelBtn.style.position = "fixed";

				// ❌ click par table remove
				cancelBtn.onclick = function () {
				    const tableDiv = document.getElementById("table_data");
				    const mapDiv = document.getElementById("map");

				    // table remove
				    tableDiv.innerHTML = "";
				    tableDiv.style.height = "0";
				    tableDiv.style.display = "none";

				    // map full height
				    mapDiv.style.height = "100%";

				    // OpenLayers ko resize signal
				    map.updateSize();
				};

				// caption me add karo
				caption.appendChild(text);
				caption.appendChild(cancelBtn);
				table.appendChild(caption);

				// ---------- TABLE HEADER ----------
				var tr = table.insertRow(-1);
				for (var i = 0; i < col.length - 22; i++) {
				    var th = document.createElement("th");
				    th.innerHTML = col[i];
				    tr.appendChild(th);
				}

				// ---------- TABLE DATA ----------
				for (var i = 0; i < data.features.length; i++) {
				    tr = table.insertRow(-1);
				    for (var j = 0; j < col.length - 22; j++) {
				        var tabCell = tr.insertCell(-1);
				        if (j == 0) {
				            tabCell.innerHTML = data.features[i]["id"];
				        } else {
				            tabCell.innerHTML = data.features[i].properties[col[j]];
				        }
				    }
				}

		        // FINALLY ADD THE NEWLY CREATED TABLE WITH JSON DATA TO A CONTAINER.
		          var divContainer = document.getElementById("table_data");
		        divContainer.innerHTML = "";
		        divContainer.appendChild(table);
		        document.getElementById("map").style.height = "72%";
		        document.getElementById("table_data").style.height = "22%";
		        map.updateSize();
		        addRowHandlers();
		    });
		    map.on("singleclick", highlight);
		}

// highlight the feature on map and table on map click
function highlight(evt) {

    if (selectedFeature) {
        selectedFeature.setStyle();
        selectedFeature = undefined;
    }

    var feature = map.forEachFeatureAtPixel(evt.pixel, function (feature, layer) {
        return feature;
    });

    // Validate feature + ensure gid exists
    if (!feature || feature.get("gid") === undefined) {
        $("#table td").each(function () {
            $(this).parent("tr").css("background-color", "white");
        });
        console.warn("No valid feature selected.");
        return;
    }

    let gidValue = feature.get("gid");

    // Clear previous highlights
    $("#table td").each(function () {
        $(this).parent("tr").css("background-color", "white");
    });

    feature.setStyle(highlightStyle);
    selectedFeature = feature;

    var table = document.getElementById("table");
    var rows = document.querySelectorAll("#table tr");
    var heads = table.getElementsByTagName("th");

    let col_no = null;

    // locate gid column
    for (let i = 0; i < heads.length; i++) {
        if (heads[i].innerHTML.trim().toLowerCase() == "gid") {
            col_no = i + 1;
            break;
        }
    }

    if (!col_no) {
        console.error("gid column not found in table header.");
        return;
    }

    // find matching row number
    let row_no = findRowNumber(col_no, gidValue);

    if (row_no === -1 || !rows[row_no]) {
        console.warn("No row found for gid:", gidValue);
        return;
    }

    // scroll to row
    rows[row_no].scrollIntoView({
        behavior: "smooth",
        block: "center"
    });

    // highlight row
    $("#table td:nth-child(" + col_no + ")").each(function () {
        if ($(this).text().trim() == String(gidValue)) {
            $(this).parent("tr").css("background-color", "grey");
        }
    });
}

// highlight the feature on map and table on row select in table
function addRowHandlers() {

    var table = document.getElementById("table");
    var rows = table.rows;
    var heads = table.getElementsByTagName("th");
    var col_no = null;

    // find the GID column
    for (let i = 0; i < heads.length; i++) {
        if (heads[i].innerHTML.trim().toLowerCase() === "gid") {
            col_no = i + 1;
            break;
        }
    }

    if (!col_no) {
        console.error("GID column not found in table.");
        return;
    }

    for (let i = 1; i < rows.length; i++) {     // skip header row
        rows[i].onclick = async function () {

            // clear old highlights
            if (selectedFeature) {
                selectedFeature.setStyle();
                selectedFeature = undefined;
            }
            $("#table td").each(function () {
                $(this).parent("tr").css("background-color", "white");
            });

            // extract gid from clicked row
            let gid = this.cells[col_no - 1].innerHTML.trim();

            // highlight table row
            $(this).css("background-color", "grey");

            // scroll this row smoothly
            this.scrollIntoView({
                behavior: "smooth",
                block: "center"
            });

            // find matching feature on the map
            let features = geojson.getSource().getFeatures();
            let targetFeature = null;

            for (let f of features) {
                if (String(f.get("gid")) === gid) {
                    targetFeature = f;
                    break;
                }
            }

            if (!targetFeature) {
                console.warn("No map feature found for GID:", gid);
                return;
            }

            // highlight feature on the map
            targetFeature.setStyle(highlightStyle);
            selectedFeature = targetFeature;

            // zoom to feature
            let featureExtent = targetFeature.getGeometry().getExtent();
            if (featureExtent) {
                map.getView().fit(featureExtent, {
                    duration: 1500,
                    size: map.getSize(),
                    maxZoom: 18
                });
            }
        };
    }
}







// //------------- draw function in query panel----------------------//
draw_type.onchange = function () {
    map.removeInteraction(draw1);
    if (draw) {
        map.removeInteraction(draw);
        map.removeOverlay(helpTooltip);
        map.removeOverlay(measureTooltip);
    }
    if (vectorLayer) {
        vectorLayer.getSource().clear();
    }
    if (vector1) {
        vector1.getSource().clear();
        // $('#table').empty();
    }
    if (measureTooltipElement) {
        var elem = document.getElementsByClassName("tooltip tooltip-static");
        //$('#measure_tool').empty();
        //alert(elem.length);
        for (var i = elem.length - 1; i >= 0; i--) {
            elem[i].remove();
            //alert(elem[i].innerHTML);
        }
    }
    add_draw_Interaction();
};
var source1 = new ol.source.Vector({
    wrapX: false,
});
var vector1 = new ol.layer.Vector({
    source: source1,
});
map.addLayer(vector1);
var draw1;
// measure Tool
function add_draw_Interaction() {
    var value = draw_type.value;
    //alert(value);
    if (value !== "None") {
        var geometryFunction;
        if (value === "Square") {
            value = "Circle";
            geometryFunction = new ol.interaction.Draw.createRegularPolygon(4);
        } else if (value === "Box") {
            value = "Circle";
            geometryFunction = new ol.interaction.Draw.createBox();
        } else if (value === "Star") {
            value = "Circle";
            geometryFunction = function (coordinates, geometry) {
                //alert(value);
                var center = coordinates[0];
                var last = coordinates[1];
                var dx = center[0] - last[0];
                var dy = center[1] - last[1];
                var radius = Math.sqrt(dx * dx + dy * dy);
                var rotation = Math.atan2(dy, dx);
                var newCoordinates = [];
                var numPoints = 12;
                for (var i = 0; i < numPoints; ++i) {
                    var angle = rotation + (i * 2 * Math.PI) / numPoints;
                    var fraction = i % 2 === 0 ? 1 : 0.5;
                    var offsetX = radius * fraction * Math.cos(angle);
                    var offsetY = radius * fraction * Math.sin(angle);
                    newCoordinates.push([center[0] + offsetX, center[1] + offsetY]);
                }
                newCoordinates.push(newCoordinates[0].slice());
                if (!geometry) {
                    geometry = new ol.geom.Polygon([newCoordinates]);
                } else {
                    geometry.setCoordinates([newCoordinates]);
                }
                return geometry;
            };
        }
        // map.addInteraction(draw1);
        if (draw_type.value == "select" || draw_type.value == "clear") {
            if (draw1) {
                map.removeInteraction(draw1);
            }
            vector1.getSource().clear();
            if (geojson) {
                geojson.getSource().clear();
                map.removeLayer(geojson);
            }
        } else if (
            draw_type.value == "Square" ||
            draw_type.value == "Polygon" ||
            draw_type.value == "Circle" ||
            draw_type.value == "Star" ||
            draw_type.value == "Box"
        ) {
            draw1 = new ol.interaction.Draw({
                source: source1,
                type: value,
                geometryFunction: geometryFunction,
            });
            map.addInteraction(draw1);
            draw1.on("drawstart", function (evt) {
                if (vector1) {
                    vector1.getSource().clear();
                }
                if (geojson) {
                    geojson.getSource().clear();
                    map.removeLayer(geojson);
                }

                //alert('bc');
            });
            draw1.on("drawend", function (evt) {
                var feature = evt.feature;
                var coords = feature.getGeometry();
                ////  console.log(coords);
                var format = new ol.format.WKT();
                var wkt = format.writeGeometry(coords);
                var layer_name = document.getElementById("layer1");
                var value_layer = layer_name.options[layer_name.selectedIndex].value;
                var url =
                    `${GEOSERVER_BASE_URL}/wfs?request=GetFeature&version=1.0.0&typeName=${value_layer}&outputFormat=json&cql_filter=INTERSECTS(geom,${wkt})`;
                //alert(url);
                style = new ol.style.Style({
                    fill: new ol.style.Fill({
                        color: "rgba(255, 255, 255, 0.2)",
                    }),
                    stroke: new ol.style.Stroke({
                        color: "#ffcc33",
                        width: 3,
                    }),
                    image: new ol.style.Circle({
                        radius: 7,
                        fill: new ol.style.Fill({
                            color: "#ffcc33",
                        }),
                    }),
                });
                geojson = new ol.layer.Vector({
                    // title:'dfdfd',
                    // title: '<h5>' + value_crop+' '+ value_param +' '+ value_seas+' '+value_level+'</h5>',
                    source: new ol.source.Vector({
                        url: url,
                        format: new ol.format.GeoJSON(),
                    }),
                    style: style,
                });
                geojson.getSource().on("addfeature", function () {
                    //alert(geojson.getSource().getExtent());
                    map.getView().fit(geojson.getSource().getExtent(), {
                        duration: 1590,
                        size: map.getSize(),
                    });
                });
                //overlays.getLayers().push(geojson);
                map.addLayer(geojson);
                map.removeInteraction(draw1);
                $.getJSON(url, function (data) {
                    var col = [];
                    col.push("id");
                    for (var i = 0; i < data.features.length; i++) {
                        for (var key in data.features[i].properties) {
                            if (col.indexOf(key) === -1) {
                                col.push(key);
                            }
                        }
                    }
                    var table = document.createElement("table");
                    table.setAttribute("class", "table table-hover table-striped");
                    table.setAttribute("id", "table1");
                    var caption = document.createElement("caption");
                    caption.setAttribute("id", "caption");
                    caption.style.captionSide = "top";
                    caption.style.backgroundColor = "#51929f";
                    caption.style.color = "black";
                    caption.innerHTML =
                       // value_layer +
                        "<b> (Number of Features : " +
                        data.features.length +
                        " )</b>";
                    table.appendChild(caption);
                    // CREATE HTML TABLE HEADER ROW USING THE EXTRACTED HEADERS ABOVE.
                    var tr = table.insertRow(-1); // TABLE ROW.
                    for (var i = 0; i < col.length; i++) {
                        var th = document.createElement("th"); // TABLE HEADER.
                        th.innerHTML = col[i];
                        tr.appendChild(th);
                    }
                    // ADD JSON DATA TO THE TABLE AS ROWS.
                    for (var i = 0; i < data.features.length; i++) {
                        tr = table.insertRow(-1);
                        for (var j = 0; j < col.length; j++) {
                            var tabCell = tr.insertCell(-1);
                            if (j == 0) {
                                tabCell.innerHTML = data.features[i]["id"];
                            } else {
                                //alert(data.features[i]['id']);
                                tabCell.innerHTML = data.features[i].properties[col[j]];
                                //alert(tabCell.innerHTML);
                            }
                        }
                    }
                    // FINALLY ADD THE NEWLY CREATED TABLE WITH JSON DATA TO A CONTAINER.
                    var divContainer = document.getElementById("table_data");
                    divContainer.innerHTML = "";
                    divContainer.appendChild(table);
                    document.getElementById("map").style.height = "100%";
                    document.getElementById("table_data").style.height = "27%";
                    map.updateSize();
                    addRowHandlers();
                });
                map.on("singleclick", highlight);
            });
        }
    }
}
var source = new ol.source.Vector();
var vectorLayer = new ol.layer.Vector({
    //title: 'layer',
    source: source,
    style: new ol.style.Style({
        fill: new ol.style.Fill({
            color: "rgba(255, 255, 255, 0.2)",
        }),
        stroke: new ol.style.Stroke({
            color: "#ffcc33",
            width: 2,
        }),
        image: new ol.style.Circle({
            radius: 7,
            fill: new ol.style.Fill({
                color: "#ffcc33",
            }),
        }),
    }),
});
map.addLayer(vectorLayer);
/**
 * Currently drawn feature.
 * @type {module:ol/Feature~Feature}
 */
var sketch;
/**
 * The help tooltip element.
 * @type {Element}
 */
var helpTooltipElement;
/**
 * Overlay to show the help messages.
 * @type {module:ol/Overlay}
 */
var helpTooltip;
/**
 * The measure tooltip element.
 * @type {Element}
 */
var measureTooltipElement;
/**
 * Overlay to show the measurement.
 * @type {module:ol/Overlay}
 */
var measureTooltip;
/**
 * Message to show when the user is drawing a polygon.
 * @type {string}
 */
var continuePolygonMsg = "Click to continue drawing the polygon";
/**
 * Message to show when the user is drawing a line.
 * @type {string}
 */
var continueLineMsg = "Click to continue drawing the line";
var draw; // global so we can remove it later
/**
 * Format length output.
 * @param {module:ol/geom/LineString~LineString} line The line.
 * @return {string} The formatted length.
 */
var formatLength = function (line) {
    var length = ol.sphere.getLength(line, {
        projection: "EPSG:4326",
    });
    //var length = getLength(line);
    //var length = line.getLength({projection:'EPSG:4326'});
    var output;
    if (length > 100) {
        output = Math.round((length / 1000) * 100) / 100 + " " + "km";
    } else {
        output = Math.round(length * 100) / 100 + " " + "m";
    }
    return output;
};
/**
 * Format area output.
 * @param {module:ol/geom/Polygon~Polygon} polygon The polygon.
 * @return {string}// Formatted area.
 */
var formatArea = function (polygon) {
    // var area = getArea(polygon);
    var area = ol.sphere.getArea(polygon, {
        projection: "EPSG:4326",
    });
    // var area = polygon.getArea();
    //alert(area);
    var output;
    if (area > 10000) {
        output = Math.round((area / 1000000) * 100) / 100 + " " + "km<sup>2</sup>";
    } else {
        output = Math.round(area * 100) / 100 + " " + "m<sup>2</sup>";
    }
    return output;
};
function addInteraction() {
    if (measuretype.value == "select" || measuretype.value == "clear") {
        if (draw) {
            map.removeInteraction(draw);
        }
        if (vectorLayer) {
            vectorLayer.getSource().clear();
        }
        if (helpTooltip) {
            map.removeOverlay(helpTooltip);
        }
        if (measureTooltipElement) {
            var elem = document.getElementsByClassName("tooltip tooltip-static");
            //$('#measure_tool').empty();
            //alert(elem.length);
            for (var i = elem.length - 1; i >= 0; i--) {
                elem[i].remove();
                //alert(elem[i].innerHTML);
            }
        }
        //var elem1 = elem[0].innerHTML;
        //alert(elem1);
    } else if (measuretype.value == "area" || measuretype.value == "length") {
        var type;
        if (measuretype.value == "area") {
            type = "Polygon";
        } else if (measuretype.value == "length") {
            type = "LineString";
        }
        //alert(type);
        //var type = (measuretype.value == 'area' ? 'Polygon' : 'LineString');
        draw = new ol.interaction.Draw({
            source: source,
            type: type,
            style: new ol.style.Style({
                fill: new ol.style.Fill({
                    color: "rgba(255, 255, 255, 0.5)",
                }),
                stroke: new ol.style.Stroke({
                    color: "rgba(0, 0, 0, 0.5)",
                    lineDash: [10, 10],
                    width: 2,
                }),
                image: new ol.style.Circle({
                    radius: 5,
                    stroke: new ol.style.Stroke({
                        color: "rgba(0, 0, 0, 0.7)",
                    }),
                    fill: new ol.style.Fill({
                        color: "rgba(255, 255, 255, 0.5)",
                    }),
                }),
            }),
        });
        map.addInteraction(draw);
        createMeasureTooltip();
        createHelpTooltip();
        /**
         * Handle pointer move.
         * @param {module:ol/MapBrowserEvent~MapBrowserEvent} evt The event.
         */
        var pointerMoveHandler = function (evt) {
            if (evt.dragging) {
                return;
            }
            /** @type {string} */
            var helpMsg = "Click to start drawing";
            if (sketch) {
                var geom = sketch.getGeometry();
                if (geom instanceof ol.geom.Polygon) {
                    helpMsg = continuePolygonMsg;
                } else if (geom instanceof ol.geom.LineString) {
                    helpMsg = continueLineMsg;
                }
            }
            helpTooltipElement.innerHTML = helpMsg;
            helpTooltip.setPosition(evt.coordinate);
            helpTooltipElement.classList.remove("hidden");
        };
        map.on("pointermove", pointerMoveHandler);
        map.getViewport().addEventListener("mouseout", function () {
            helpTooltipElement.classList.add("hidden");
        });
        var listener;
        draw.on(
            "drawstart",
            function (evt) {
                // set sketch
                //vectorLayer.getSource().clear();
                sketch = evt.feature;
                /** @type {module:ol/coordinate~Coordinate|undefined} */
                var tooltipCoord = evt.coordinate;
                listener = sketch.getGeometry().on("change", function (evt) {
                    var geom = evt.target;
                    var output;
                    if (geom instanceof ol.geom.Polygon) {
                        output = formatArea(geom);
                        tooltipCoord = geom.getInteriorPoint().getCoordinates();
                    } else if (geom instanceof ol.geom.LineString) {
                        output = formatLength(geom);
                        tooltipCoord = geom.getLastCoordinate();
                    }
                    measureTooltipElement.innerHTML = output;
                    measureTooltip.setPosition(tooltipCoord);
                });
            },
            this
        );
        draw.on(
            "drawend",
            function () {
                measureTooltipElement.className = "tooltip tooltip-static";
                measureTooltip.setOffset([0, -7]);
                // unset sketch
                sketch = null;
                // unset tooltip so that a new one can be created
                measureTooltipElement = null;
                createMeasureTooltip();
                ol.Observable.unByKey(listener);
            },
            this
        );
    }
}
/**
 * Creates a new help tooltip
 */

// function createHelpTooltip() {
    if (helpTooltipElement) {
        helpTooltipElement.parentNode.removeChild(helpTooltipElement);
    }
    helpTooltipElement = document.createElement("div");
    helpTooltipElement.className = "tooltip hidden";
    helpTooltip = new ol.Overlay({
        element: helpTooltipElement,
        offset: [15, 0],
        positioning: "center-left",
    });
    map.addOverlay(helpTooltip);
//}
/**
 * Creates a new measure tooltip
 */
function createMeasureTooltip() {
    if (measureTooltipElement) {
        measureTooltipElement.parentNode.removeChild(measureTooltipElement);
    }
    measureTooltipElement = document.createElement("div");
    measureTooltipElement.className = "tooltip tooltip-measure";
    measureTooltip = new ol.Overlay({
        element: measureTooltipElement,
        offset: [0, -15],
        positioning: "bottom-center",
    });
    map.addOverlay(measureTooltip);
}

/*----------------------------------------- javascript for sidebar----------------------------------------- */

//const dataTableBody_Scoring = document.getElementById('dataBody_Scoring');
//const dataTableBody_Drain = document.getElementById('dataBody_Drain');
//const dataTableBody = document.getElementById('dataBody');
const dataTableBody_summary = document.getElementById('dataBody_summary');
const dataTableBody_summaryfilter = document.getElementById('dataBody_summaryfilter');

//----------------- table Cancel btn ----------------------------//
document.querySelectorAll('.table-cancel-btn1').forEach(function (element) {
    element.addEventListener('click', function () {
      //  document.getElementById('tableContainer').style.display = 'none';
     //   document.getElementById('Scoreing_tableContainer').style.display = 'none';
        //document.getElementById('tableContainer_Drain').style.display = 'none';
        document.getElementById('tableContainer_summary').style.display = 'none';
		document.getElementById('tableContainer_Road_Age').style.display = 'none';

        document.getElementById('tableContainer_summaryfilter').style.display = 'none';
      

        document.getElementById('summary-table').style.display = 'block';
        document.getElementById('popup').style.display = 'none';

        // const legendBtn = document.getElementById('legendBtn');
        // legendBtn.style.bottom = '3%';
        document.getElementById('Material_legend').style.display = 'none';
        document.getElementById('Condition_legend').style.display = 'none';
        

         document.getElementById('Ownership_legend').style.display = 'none';
         document.getElementById('CUS_legend').style.display = 'none';
        document.getElementById('RoadCategory_legend').style.display = 'none';
       

    });
});

const hamburger = document.querySelector(".hamburger");
const sidebar = document.querySelector(".sidebar");
const cancelIcon = document.querySelector(".cancel-icon");

hamburger.addEventListener("click", () => {
    sidebar.classList.toggle("show");
    document.getElementById('query_tab').style.display = 'none';
    document.getElementById('road-filter').style.display = 'none';
	document.getElementById('filterBox').style.display = 'none';

});

cancelIcon.addEventListener("click", () => {
    sidebar.classList.remove("show");
});

document.querySelectorAll('.tab-cancel-icon').forEach(function (element) {
    element.addEventListener('click', function () {
        document.getElementById('query_tab').style.display = 'none';
        document.getElementById('measure-tab').style.display = 'none';
        document.getElementById('street-tab').style.display = 'none';
		document.getElementById('filterBox').style.display = 'none';

    });
});

//---------------------------- query panel ---------------------//
function query_panel1() {
    const queryPanel = document.getElementById('query_tab');
    queryPanel.style.display = queryPanel.style.display === 'block' ? 'none' : 'block';
    document.getElementById('filterBox').style.display = 'none';
}
//-------------- zone wise road filter start-----------------//
function road_filter() {
    const roadFilter = document.getElementById('road-filter');
    roadFilter.style.display = roadFilter.style.display === 'block' ? 'none' : 'block';
	document.getElementById('filterBox').style.display = 'none';
}
//-------------- drain filter --------------------------//
//function drain_filter() {
  //  const drainFilter = document.getElementById('drain-filter');
    //drainFilter.style.display = drainFilter.style.display === 'block' ? 'none' : 'block';
	//document.getElementById('filterBox').style.display = 'none';
//}

function selection_filter() {
   const filterBox = document.getElementById("filterBox");
    filterBox.style.display = filterBox.style.display === "block" ? "none" : "block";
    document.getElementById('road-filter').style.display = 'none';
	document.getElementById('content-wrapper').style.display = 'none';
	document.getElementById('topnav').style.display = 'none';
	//document.getElementsByClassName('feature_nav').style.display = 'none';
    document.getElementById('Ownership_legend').style.display = 'none';
	document.getElementById('Condition_legend').style.display = 'none';
	document.getElementById('Category_legend').style.display = 'none';
	document.getElementById('Material_legend').style.display = 'none';
	document.getElementById('CUS_legend').style.display = 'none';

}

//------------------------ Road , Drain filter & Street View Function toggle ------------------------//

let currentFilter = null; // Variable to track the currently visible filter

// Function to toggle road filter visibility
function road_filter() {
    toggleFilter('road-filter');
}

// Function to toggle drain filter visibility
function drain_filter() {
    toggleFilter('drain-filter');
}

// Function to handle the visibility of filters and street view
function toggleFilter(filterId) {
    const filters = ['road-filter','filterBox','query_tab']//, 'drain-filter']; // List of filter IDs
  //  const streetTab = document.getElementById('street-tab'); // Street view section

    filters.forEach(id => {
        const filter = document.getElementById(id);
        if (id === filterId) {
            // Toggle the clicked filter's visibility
            if (filter.style.display === 'block') {
                filter.style.display = 'none';
                currentFilter = null;
            } else {
                filter.style.display = 'block';
                currentFilter = id;
            }
        } else {
            // Hide other filters
            filter.style.display = 'none';
        }
    });
}



document.getElementById('clear-icon').onclick = clearAllVectorLayers;
function clearAllVectorLayers() {
    clearVectorLayers();
    map.getLayers().getArray().forEach(layer => {
        if (layer instanceof ol.layer.Vector) {
            layer.getSource().clear();
        }
    });
    zoomToIndia();
    if (typeof currentLayer !== 'undefined' && currentLayer) {
        map.removeLayer(currentLayer);
    }
    const elementsToHide = ["road-filter", "query_tab","filterBox", "popup_road", "tableContainer_summary", "tableContainer_summaryfilter","summary-table","table_data"];
    elementsToHide.forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            el.style.display = "none";
        }
    });
    const legendIds = [
        'Condition_legend', 'Material_legend', 'Ownership_legend',
        'CUS_legend', 'RoadCategory_legend',
    ];
    legendIds.forEach(legendID => {
        const legendBtn = document.getElementById(legendID);
        if (legendBtn) {
            legendBtn.style.display = 'none';
        }
    });
    const legendBtn = document.getElementById('legendBtn');
    if (legendBtn) {
        legendBtn.style.bottom = '3%';
    }
    // Loop through all layers and remove them except the Ward Boundary layer
	map.getLayers().getArray().slice().forEach(layer => {
	        if ((layer instanceof ol.layer.Tile || layer instanceof ol.layer.Image) &&
	            (layer.getSource() instanceof ol.source.TileWMS || layer.getSource() instanceof ol.source.ImageWMS)) {
	            if (layer.get('title') !== 'Kanpur Zone Boundary' && layer.get('title') !== 'Kanpur Ward Boundary') {
	                map.removeLayer(layer);
	            }
	        }
			});
}


function zoomToIndia() {
    const view = map.getView();

    // Define the approximate bounding box for India
    const extent = ol.proj.transformExtent(
        [82.08302446765529, 26.71400889838419, 82.24602173765878, 26.811349630444568], 
        'EPSG:4326', 
        view.getProjection() 
    );
    // Set the map's center and zoom level explicitly
    view.setCenter([80.34265472151804,26.377777]);
    view.setZoom(12); 
    view.setRotation(0);

}

//-------------------- street view -----------------------//

// function street_view() {
//     // Remove any existing layer
//     removeCurrentLayer();

//     // Create the new WMS layer
//     currentLayer = new ol.layer.Image({
//         title: 'ann View points',
//         source: new ol.source.ImageWMS({
//             url: `${GEOSERVER_BASE_URL}/wms`,
//             params: {
//                 'LAYERS': 'KNN_Summary:annviewpoints',
//             },
//             ratio: 1,
//             serverType: 'geoserver'
//         })
//     });

//     // Add the new layer to the map
//     map.addLayer(currentLayer);

//     // Define the popup container
//     var container = document.getElementById('popup');

//     // Set up click event handler
//     map.on('singleclick', function (evt) {
//         var viewResolution = map.getView().getResolution();
//         var url = currentLayer.getSource().getFeatureInfoUrl(
//             evt.coordinate, viewResolution, 'EPSG:4326', {
//             'INFO_FORMAT': 'text/html'
//         });

//         //  console.log('Feature Info URL:', url); // Log the URL for debugging

//         if (url) {
//             $.get(url)
//                 .done(function (data) {
//                     //  console.log('Feature Info Response:', data); // Log the response for debugging

//                     var contentHtml = '<h6>Street View and Road Images</h6>';
//                     var parsedData = $(data);

//                     // Initialize variables to store URLs
//                     var streetViewUrl = '';
//                     var imageUrl = '';

//                     // Find the correct <td> elements containing the URLs
//                     parsedData.find('td').each(function () {
//                         var text = $(this).text().trim();
//                         if (text.startsWith('http://maps.google.com') || text.startsWith('https://maps.google.com') || text.startsWith('https://www.google.com')) {
//                             streetViewUrl = text;
//                         }
//                         if (text.startsWith('https://drive.google.com')) {
//                             imageUrl = text;
//                         }
//                     });

//                     //  console.log("street_view_url:", streetViewUrl);
//                     //  console.log("image_url:", imageUrl);

//                     // Build popup content with icons
//                     if (streetViewUrl || imageUrl) {
//                         contentHtml += '<div class="icons-container">';

//                         if (streetViewUrl) {
//                             contentHtml += '<button class="icon-button" onclick="window.open(\'' + streetViewUrl + '\', \'_blank\')">' +
//                                 '<img src="image_path/google-maps.png" alt="Street View" class="icon-img"></button>';
//                         }
//                         if (imageUrl) {
//                             contentHtml += '<button class="icon-button" onclick="window.open(\'' + imageUrl + '\', \'_blank\')">' +
//                                 '<img src="image_path/image-files.png" alt="Image" class="icon-img"></button>';
//                         }

//                         contentHtml += '</div>';
//                     } else {
//                         contentHtml += '<p>No information available for this point.</p>';
//                     }

//                     // Display the popup at the clicked coordinate
//                     popup.setPosition(evt.coordinate);
//                     popup.getElement().innerHTML = contentHtml; // Set popup content
//                     container.style.display = 'block'; // Ensure the popup is visible
//                 })
//                 .fail(function (jqXHR, textStatus, errorThrown) {
//                     console.error('Error fetching feature info:', textStatus, errorThrown);
//                     popup.setPosition(evt.coordinate);
//                     popup.getElement().innerHTML = '<p>Failed to fetch feature info.</p>'; // Display error message
//                     container.style.display = 'block'; // Ensure the popup is visible
//                 });
//         } else {
//             console.error('No URL returned for WMS GetFeatureInfo request.');
//         }
//     });
// }

//-----------------------summary table ---------------------------------//

function navigateTo(tabName) {
    const content = document.getElementById('content');
    content.innerHTML = '';

    // Remove active class from all tabs
    const tabs = document.querySelectorAll('.tab');
    tabs.forEach(tab => tab.classList.remove('active'));

    // Add active class to the clicked tab
    const activeTab = Array.from(tabs).find(tab => tab.getAttribute('data-tab') === tabName);
    if (activeTab) {
        activeTab.classList.add('active');
    }

    if (tabName === 'Summary') {
        updateSummary();
    } else if (tabName === 'Zones') {
        if (selectedZone) {
            updateZones(selectedZone);
        } else {
            content.innerHTML = '<p>Select a zone from Summary to see details here.</p>';
        }
    } else if (tabName === 'Wards') {
        if (selectedZone) {
            updateWards(selectedZone);
        } else {
            content.innerHTML = '<p>Select a zone from Summary to see wards details here.</p>';
        }
    } else if (tabName === 'WardDetails') {
        if (selectedZone && selectedWard) {
            updateWardDetails(selectedZone, selectedWard);
        } else {
            content.innerHTML = '<p>Select a ward from Wards to see details here.</p>';
        }
    }
    // } else if (tabName === 'Amenities') {
    //     showAllZonesForAmenities();  // Display all zones when the "Amenities" tab is clicked
    // }
}


// Add event listener to the button with ID 'loadZonesButton'
document.getElementById('table_icon').addEventListener('click', loadZones);

document.getElementById('summary_id').addEventListener('click', loadZones);


/* ------------------------------zone no function calling-------------------------------*/
function loadZones() {
    fetch(`${BASE_URL}/getTotalZone`)
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
           // //  console.log("✅ API Response:", data); // For Debugging
            updateSummary(data); // Only call if data structure is valid
        })
        .catch(error => console.error("❌ Error fetching zone data:", error));
}

function updateSummary(data) {
    if (!data || typeof data !== 'object') {
       // console.error("❌ updateSummary() received invalid data:", data);
        return;
    }

    const content = document.getElementById('content');
    if (!content) {
        console.error("❌ #content element not found!");
        return;
    }

    content.innerHTML = '';

   // //  console.log("✅ Received Data in updateSummary:", data); // For Debugging

    const safeValue = (key) => key in data && data[key] !== null && data[key] !== undefined
        ? data[key]
        : 'N/A';

    const summaryData = {
        'No. of Zones': { value: safeValue('zone_count'), },
		'Total Road Length': { value: `${safeValue('total_length_km').toFixed(2)} km`},
        'Total No. of Roads': { value: safeValue('total_length_count')},
        'Total Ward No.': { value: safeValue('ayo_ward') },
        'Road Count by Condition': {
            value: `
                Good - <a href="javascript:void(0)" onclick="Kanpur_Condition_cat('condition','Good'); updateNavBarWithFunctionName('Road Condition : Good');" style="color:green;">${safeValue('condition_count_green')}</a><br>
                Poor - <a href="javascript:void(0)" onclick="Kanpur_Condition_cat('condition','Poor'); updateNavBarWithFunctionName('Road Condition : Poor');" style="color:red;">${safeValue('condition_count_red')}</a><br>
                Moderate - <a href="javascript:void(0)" onclick="Kanpur_Condition_cat('condition','Moderate'); updateNavBarWithFunctionName('Road Condition : Moderate');" style="color:yellow;">${safeValue('condition_count_yellow')}</a><br>
              NA - <a href="javascript:void(0)" onclick="Kanpur_Condition_cat('condition','NA'); updateNavBarWithFunctionName('Road Condition : NA');" style="color:#e5a8d4;">${safeValue('condition_count_na')}</a><br>
            `,
			onclick: 'Kanpur_Condition()'
        },
       
        'Road Count by Material': {
            value: `
                Bitumen - <a href="javascript:void(0)" onclick="Kanpur_Material_cat('material','Bitumen'); updateNavBarWithFunctionName('Road Material : Bitumen');" style="color:darkred;">${safeValue('count_bitumen')}</a><br>
                CC - <a href="javascript:void(0)" onclick="Kanpur_Material_cat('material','CC'); updateNavBarWithFunctionName('Road Material : CC');" style="color:#1ad7b0;">${safeValue('count_cc')}</a><br>
                Interlocking - <a href="javascript:void(0)" onclick="Kanpur_Material_cat('material','Interlocking'); updateNavBarWithFunctionName('Road Material : Interlocking');" style="color:#2392ed;">${safeValue('count_interlocking')}</a><br>
                BOE - <a href="javascript:void(0)" onclick="Kanpur_Material_cat('material','BOE'); updateNavBarWithFunctionName('Road Material : BOE');" style="color:#f228ab;">${safeValue('count_boe')}</a><br>
                Kachcha - <a href="javascript:void(0)" onclick="Kanpur_Material_cat('material','Kachcha'); updateNavBarWithFunctionName('Road Material : Kachcha');" style="color:#6036d0;">${safeValue('count_kachcha')}</a><br>
                NA - <a href="javascript:void(0)" onclick="Kanpur_Material_cat('material','NA'); updateNavBarWithFunctionName('Road Material : : NA');" style="color:#e5a8d4;">${safeValue('count_material_na')}</a>
                `,
            onclick: 'Kanpur_Material()'
        },
        'Road Count by Ownership': {
            value: `
                KNN - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','KNN'); updateNavBarWithFunctionName('Road Ownership : Kanpur Nagar Nigam');" style="color:#5aeee5;">${safeValue('count_knn')}</a><br>
                PWD - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','PWD'); updateNavBarWithFunctionName('Road Ownership : PWD');" style="color:#69E70F;">${safeValue('count_pwd')}</a><br>
                Private Road - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Private Roads'); updateNavBarWithFunctionName('Road Ownership : Private Road');" style="color:#ed2323;">${safeValue('count_pvt')}</a><br>
                NHAI - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','NHAI'); updateNavBarWithFunctionName('Road Ownership : National Highways Authority of India');" style="color:rgb(33,14,139);">${safeValue('count_nhai')}</a><br>
                Railway - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Railway'); updateNavBarWithFunctionName('Road Ownership : Railway');" style="color:yellow;">${safeValue('count_railway')}</a><br>
                Development Authority - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Development Authority'); updateNavBarWithFunctionName('Road Ownership : Development Authority');" style="color:#f16a16;">${safeValue('count_kda')}</a><br>
                Defence - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Defence'); updateNavBarWithFunctionName('Road Ownership : Defence');" style="color:#ecc82e;">${safeValue('count_defence')}</a><br>
                Department Roads - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Department Roads'); updateNavBarWithFunctionName('Road Ownership : Department Roads');" style="color:#8d139b;">${safeValue('count_department')}</a><br>
                Institutional Roads - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Institutional Road'); updateNavBarWithFunctionName('Road Ownership : Institutional Roads');" style="color:#168de7;">${safeValue('count_institutional')}</a><br>
                Others - <a href="javascript:void(0)" onclick="Kanpur_Ownership_cat('ownership','Others'); updateNavBarWithFunctionName('Road Ownership : Others');" style="color:#831042;">${safeValue('count_others')}</a>

         
                `,
            onclick: 'Kanpur_Ownership()'
        },
        'Road Count by cus': {
            value: `
                14th Finance - <a href="javascript:void(0)" onclick="Kanpur_CUS_cat('cus_class','14th Finance'); updateNavBarWithFunctionName('Road CUS : 14th Finance');" style="color:#ec1248;">${safeValue('count_finance14th')}</a><br>
                15th Finance - <a href="javascript:void(0)" onclick="Kanpur_CUS_cat('cus_class','15th Finance'); updateNavBarWithFunctionName('Road CUS : 15th Finance');" style="color:#e63dee;">${safeValue('count_finance15th')}</a><br>
                Nagar Nigam Nidhi - <a href="javascript:void(0)" onclick="Kanpur_CUS_cat('cus_class','Nagar Nigam Nidhi'); updateNavBarWithFunctionName('Road CUS : Nagar Nigam Nidhi');" style="color:cyan;">${safeValue('count_nnn')}</a><br>
				NA - <a href="javascript:void(0)" onclick="Kanpur_CUS_cat('cus_class','NA'); updateNavBarWithFunctionName('Road CUS : NA');" style="color:#e5a8d4;">${safeValue('count_na')}</a><br>
				PWD - <a href="javascript:void(0)" onclick="Kanpur_CUS_cat('cus_class','PWD'); updateNavBarWithFunctionName('Road CUS : PWD');" style="color:#69E70F;">${safeValue('count_pwd')}</a><br>				
				Others - <a href="javascript:void(0)" onclick="Kanpur_CUS_cat('cus_class','Others'); updateNavBarWithFunctionName('Road CUS : Others');" style="color:#831042;">${safeValue('count_cus_class_others')}</a><br>

                `
            ,
           // onclick: 'Kanpur_cus_class()'
        },
        'Road Count by Category': {
            value: `
                Local Street - <a href="javascript:void(0)" onclick="Kanpur_TypeSub_cat('category','Local Street'); updateNavBarWithFunctionName('Road Category : Local Street');" style="color: #14cee3;">${safeValue('count_local_street')}</a><br>
                Collector - <a href="javascript:void(0)" onclick="Kanpur_TypeSub_cat('category','Collector'); updateNavBarWithFunctionName('Road Category : Collector');" style="color: #e63dee;">${safeValue('count_collector')}</a><br>
                Expressway - <a href="javascript:void(0)" onclick="Kanpur_TypeSub_cat('category','Expressway'); updateNavBarWithFunctionName('Road Category : Expressway');" style="color: #ec1248;">${safeValue('count_expressway')}</a><br>
                Arterial - <a href="javascript:void(0)" onclick="Kanpur_TypeSub_cat('category','Arterial'); updateNavBarWithFunctionName('Road Category : Arterial');" style="color: #e1ca4c;">${safeValue('count_arterial')}</a><br>
                Sub Arterial - <a href="javascript:void(0)" onclick="Kanpur_TypeSub_cat('category','Subarterial'); updateNavBarWithFunctionName('Road Category : Subarterial');" style="color: #83e45c;">${safeValue('count_subarterial')}</a><br>

                `
            ,
			onclick: 'Kanpur_Category()'
        }
    };

    Object.entries(summaryData).forEach(([title, details]) => {
        const cardElement = document.createElement('div');
        cardElement.className = 'card';
        cardElement.innerHTML = `
            <h3>${details.onclick ? `<a href="javascript:void(0)" onclick="${details.onclick}">${title}</a>` : title}</h3>
            <p>${details.value}</p>
        `;
        content.appendChild(cardElement);
    });
}

//----------------------------------- Dropdown Zone Selection Code  -----------------------------------------------------------------
/*function populateZonesDropdown() {
    const zonesDropdown = document.getElementById('zonesDropdown');
    zonesDropdown.innerHTML = ''; // Clear existing content

    const zoneData = {
        "Zone 1": "Civil Line",
        "Zone 2": "Govind Nagar",
        "Zone 3": "Kidwai Nagar",
        "Zone 4": "Krishna Nagar",
        "Zone 5": "Mariyampur",
        "Zone 6": "Motijheel"
    };

    Object.keys(zoneData).forEach(zoneKey => {
        const zoneElement = document.createElement('a');
        zoneElement.href = "#";
        zoneElement.innerHTML = zoneKey;

        zoneElement.onclick = function () {
            const zoneNo = zoneKey.split(" ")[1]; // Extract zone number
            loadZoneData(zoneNo, zoneData[zoneKey]);
            populateWardsDropdown(zoneKey);
            getZoneBoundary(zoneNo);
            return false;
        };

        zonesDropdown.appendChild(zoneElement);
    });
}*/

function populateZonesDropdown() {
    const zonesDropdown = document.getElementById('zonesDropdown');
    zonesDropdown.innerHTML = ''; // Clear existing content

    // Fetch the zone data from the API
    fetch(`${BASE_URL}/getZones`)
        .then(response => response.json())
        .then(data => {
          //  //  console.log("✅ Zones API Response:", data); // Debugging: Log the API response
			//  console.log(" Zones API Response "); // Debugging: Log the API response

            // Check if zones data exists and handle accordingly
            if (data && data.status && Array.isArray(data.data)) {
                data.data.forEach(zone => {
                    const zoneElement = document.createElement('a');
                    zoneElement.href = "#";
                    zoneElement.innerHTML = `Zone ${zone.zone_no}`;  // Display zone number, or use zone names if available

                    // When a zone is clicked, fetch and display its wards
                    zoneElement.onclick = function () {
                        const zoneNo = zone.zone_no;  // Use 'zone_no' from the API
                        loadZoneData(zoneNo, `Zone ${zoneNo}`);  // Pass zone name as 'Zone {zone_no}'
                        populateWardsDropdown(zoneNo);
                        getZoneBoundary(zoneNo);  // Populate the wards dropdown based on the selected zone
                        return false;  // Prevent the default anchor link behavior
                    };
                    zonesDropdown.appendChild(zoneElement);
                });
            } else {
                console.error("❌ No zones data found or incorrect format");
                zonesDropdown.innerHTML = "<p>No zones available.</p>";  // Show a fallback message if no zones are found
            }
        })
        .catch(error => {
            console.error("❌ Error fetching zones data:", error);
            zonesDropdown.innerHTML = "<p>Error loading zones.</p>";  // Show a fallback message if the fetch fails
        });
}


populateZonesDropdown();

function loadZoneData(zoneNo, zoneName) {
    fetch(`${BASE_URL}/getZoneData?zone_no=${zoneNo}`)
        .then(response => response.json())
        .then(responseData => {
            if (responseData.status) {
                updateZones(zoneNo, zoneName, responseData);
            } else {
                console.error('Error:', responseData.message);
            }
        })
        .catch(error => {
            console.error('Error fetching zone data:', error);
        });
}

function updateZones(zoneNo, zoneName, data) {
    const content = document.getElementById('content');
    content.innerHTML = '';

    if (!zoneNo || !zoneName || !data) {
        content.innerHTML = '<p>No data available for this zone.</p>';
        return;
    }

    // Display Zone Header
    const zoneInfoCard = document.createElement('div');
    zoneInfoCard.className = 'card';
    zoneInfoCard.style.backgroundColor = '#5072A7';
    zoneInfoCard.style.textAlign = 'center';
    zoneInfoCard.style.color = 'white';
    zoneInfoCard.innerHTML = `<h4>${zoneName}</h4>`;
    content.appendChild(zoneInfoCard);

    // Define zone data cards
    const zoneCards = [
        { 
            title: 'Total Road Length', 
            value: `<a href="javascript:void(0)" onclick="Kanpur_Zone_no('zone_no','${zoneNo}'); updateNavBarWithFunctionName('Zone-${zoneNo} Total Road Length');" style="color:black;">${data.length_km.toFixed(2)} km</a>` 
        },
        { 
            title: 'Total No. of Roads', 
            value: `<a href="javascript:void(0)" onclick="Kanpur_Zone_no('zone_no','${zoneNo}'); updateNavBarWithFunctionName('Zone-${zoneNo} Total Road Count');" style="color:black;">${data.total_no_of_roads}</a>` 
        },
       
        { 
            title: 'Road Condition :', 
            value: `Good <a href="javascript:void(0)" onclick="Kanpur_Zone_Condition('${zoneNo}','condition','Good'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Condition : Good');" style="color:green;">- ${data.count_green}</a> <br> 
                    Moderate <a href="javascript:void(0)" onclick="Kanpur_Zone_Condition('${zoneNo}','condition','Moderate'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Condition : Moderate');" style="color:yellow;">- ${data.count_yellow}</a> <br> 
                    Poor <a href="javascript:void(0)" onclick="Kanpur_Zone_Condition('${zoneNo}','condition','Poor'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Condition : Poor');" style="color:red;">- ${data.count_red}</a> <br>
					NA <a href="javascript:void(0)" onclick="Kanpur_Zone_Condition('${zoneNo}','condition','NA'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Condition : NA');" style="color:#e5a8d4;">- ${data.count_na}</a>`

					},
        { 
            title: 'Materials', 
            value: `Bitumen <a href="javascript:void(0)" onclick="Kanpur_Zone_Material('${zoneNo}','material','Bitumen'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Material : Bitumen');" style="color:darkred;">- ${data.bitumen}</a> <br>
                    CC <a href="javascript:void(0)" onclick="Kanpur_Zone_Material('${zoneNo}','material','CC'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Material : CC');" style="color:#1ad7b0;">- ${data.cc}</a> <br>
                    Interlocking <a href="javascript:void(0)" onclick="Kanpur_Zone_Material('${zoneNo}','material','Interlocking'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Material : Interlocking');" style="color:#2392ed;">- ${data.interlocking}</a> <br>
                    BOE <a href="javascript:void(0)" onclick="Kanpur_Zone_Material('${zoneNo}','material','BOE'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Material : BOE');" style="color:#f228ab;">- ${data.boe}</a> <br>
                    Kachcha <a href="javascript:void(0)" onclick="Kanpur_Zone_Material('${zoneNo}','material','Kachcha'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Material : Kachcha');" style="color:#6036d0;">- ${data.kachcha}</a>`
        },
        { 
            title: 'Ownership', 
            value: `KNN <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}','ownership','KNN'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Kanpur Nagar Nigam');" style="color:#5aeee5;">- ${data.knn}</a> <br>
                    PWD <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}','ownership','PWD'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : PWD');" style="color:#69E70F;">- ${data.pwd}</a> <br>
                    NHAI <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}','ownership','NHAI'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : National Highways Authority of India');" style="color:blue;">- ${data.nhai}</a> <br>
                    PVT <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}','ownership','Private Roads'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Private Roads');" style="color:#ed2323;">- ${data.pvt}</a> 
                   
                    <br> Development Authority - <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}', 'ownership', 'Development Authority'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Kanpur Development Authority');" style="color:#f16a16;">${data.kda}</a>
                    <br> Railway - <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}', 'ownership', 'Railway'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Railway');" style="color:yellow;">${data.railway}</a> 

                    <br> Defence - <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}', 'ownership', 'Defence'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Defence');" style="color:#ecc82e;">${data.defence}</a> 
                    <br> Department Roads - <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}', 'ownership', 'Departmenmtal Roads'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Departmental Road');" style="color:#8d139b;">${data.department}</a>
                    <br> Institutional Roads - <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}', 'ownership', 'Institutional Road'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Institutional Roads');" style="color:#168de7;">${data.count_institutional}</a>
                    <br> Others - <a href="javascript:void(0)" onclick="Kanpur_Zone_Ownership('${zoneNo}', 'ownership', 'Others'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Ownership : Others');" style="color:#831042;">${data.others}</a>` 

                },
                 {
                    title: 'cus',
                    value: ` 14th Finance - <a href="javascript:void(0)" onclick="Kanpur_Zone_CUS('${zoneNo}','cus_class','14th Finance'); updateNavBarWithFunctionName('Zone-${zoneNo} Road CUS : 14th Finance');" style="color: #ec1248;">${data.count_finance14th}</a><br>
                        15th Finance - <a href="javascript:void(0)" onclick="Kanpur_Zone_CUS('${zoneNo}','cus_class','15th Finance'); updateNavBarWithFunctionName('Zone-${zoneNo} Road CUS : 15th Finance');" style="color: #e63dee;">${data.count_finance15th}</a><br>
                        Nagar Nigam Nidhi - <a href="javascript:void(0)" onclick="Kanpur_Zone_CUS('${zoneNo}','cus_class','Nagar Nigam Nidhi'); updateNavBarWithFunctionName('Zone-${zoneNo} Road CUS : Nagar Nigam Nidhi');" style="color:cyan;">${data.count_nnn}</a><br>
						NA - <a href="javascript:void(0)" onclick="Kanpur_Zone_CUS('${zoneNo}','cus_class','NA'); updateNavBarWithFunctionName('Zone-${zoneNo} Road CUS : NA');" style="color:#e5a8d4;">${data.count_na}</a><br>
						PWD - <a href="javascript:void(0)" onclick="Kanpur_Zone_CUS('${zoneNo}','cus_class','PWD'); updateNavBarWithFunctionName('Zone-${zoneNo} Road CUS : PWD');" style="color:#69E70F;">${data.count_pwd}</a><br>

						Others - <a href="javascript:void(0)" onclick="Kanpur_Zone_CUS('${zoneNo}','cus_class','Others'); updateNavBarWithFunctionName('Zone-${zoneNo} Road CUS : Others');" style="color: #831042;">${data.count_cus_class_others}</a><br>
               `  },
               {
                title: 'Type Sub Category',
                value: `
                    Local Street - <a href="javascript:void(0)" onclick="Kanpur_Zone_TypeSub('${zoneNo}','category','Local Street'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Category : Local Street');" style="color: #14cee3;">${data.count_local_street} </a><br>
                    Collector - <a href="javascript:void(0)" onclick="Kanpur_Zone_TypeSub('${zoneNo}','category','Collector'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Category : Collector');" style="color: #e63dee;">${data.count_collector}</a><br>
                    Expressway - <a href="javascript:void(0)" onclick="Kanpur_Zone_TypeSub('${zoneNo}','category','Expressway'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Category : Expressway');" style="color: #ec1248;">${data.count_expressway}</a><br>
                    Arterial - <a href="javascript:void(0)" onclick="Kanpur_Zone_TypeSub('${zoneNo}','category','Arterial'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Category : Arterial');" style="color: #e1ca4c;">${data.count_arterial}</a><br>
                    Sub Arterial - <a href="javascript:void(0)" onclick="Kanpur_Zone_TypeSub('${zoneNo}','category','Subarterial'); updateNavBarWithFunctionName('Zone-${zoneNo} Road Category : Subarterial');" style="color: #83e45c;">${data.count_subarterial}</a><br>
    
                    `
                ,
            }
    ];

    // Append cards to the content div
    zoneCards.forEach(card => {
        const cardElement = document.createElement('div');
        cardElement.className = 'card';
        cardElement.innerHTML = `<h4>${card.title}</h4><p>${card.value}</p>`;
        content.appendChild(cardElement);
    });
}


//----------------------------------------------- all Zone Data is Corrected-------------------------------------------------------------

function showAllZones() {
    const content = document.getElementById('content');
    content.innerHTML = '';

    // Handle active class for the Zones tab
    const tabs = document.querySelectorAll('.tab');
    tabs.forEach(tab => tab.classList.remove('active'));

    const zonesTab = document.querySelector('[data-tab="Zones"]');
    if (zonesTab) {
        zonesTab.classList.add('active');
    }

    const zoneKeys = Object.keys(data).filter(key => key !== 'Summary' && key !== 'View');

    zoneKeys.forEach(zoneName => {
        const zoneData = data[zoneName];

        // Create a container for each zone and a dropdown list for wards
        const zoneContainer = document.createElement('div');
        zoneContainer.className = 'zone-container';

        const zoneElement = document.createElement('div');
        zoneElement.className = 'card';
        // zoneElement.style.backgroundColor = getUniqueColor();
        zoneElement.innerHTML = `
            <h4>${zoneName}</h4>
            <a href="#" onclick="toggleDropdown('${zoneName}'); return false;">Toggle Wards</a>
        `;

        // Create a dropdown container for the wards
        const dropdown = document.createElement('div');
        dropdown.className = 'dropdown';
        dropdown.id = `dropdown-${zoneName}`;
        dropdown.style.display = 'none'; // Initially hidden

        // Add each ward to the dropdown
        const wards = Object.keys(zoneData.wards);
        wards.forEach(wardName => {
            const wardElement = document.createElement('div');
            wardElement.className = 'ward-item';
            wardElement.innerHTML = `
                <p>${wardName}</p>
                <a href="#" onclick="setCurrentWard('${zoneName}', '${wardName}'); return false;">View Details</a>
            `;
            dropdown.appendChild(wardElement);
        });

        // Append the dropdown to the zone container
        zoneContainer.appendChild(zoneElement);
        zoneContainer.appendChild(dropdown);

        // Append the zone container to the content
        content.appendChild(zoneContainer);
    });
}

function toggleDropdown(zoneName) {
    const dropdown = document.getElementById(`dropdown-${zoneName}`);
    if (dropdown.style.display === 'none') {
        dropdown.style.display = 'block';
    } else {
        dropdown.style.display = 'none';
    }
}

//----------------------------zone  card count summary --------------------
function setCurrentZone(zoneName) {
    selectedZone = zoneName;
    updateZones(zoneName);
}

// ----------------------------------show all zones
function showZoneDetails(zoneName) {
    // Implement the logic based on your requirement
    //  console.log("Selected zone: " + zoneName);
    showAllZones(); // Or use another function to show the selected zone details
}


//------------------------------- ward populate -------------------------------------------------------------------------------
/*function populateWardsDropdown(zoneName) {
    const wardsDropdown = document.getElementById('zonesDropdownwards');
    wardsDropdown.innerHTML = ''; // Clear existing content

    // Fetch ward list from predefined data
    const wards = data1[zoneName].wards;

    // Populate the dropdown
    wards.forEach(wardName => {
        const wardElement = document.createElement('a');
        wardElement.href = "#";
        wardElement.innerHTML = wardName;

        wardElement.onclick = function () {
            const wardNo = wardName.split(" ")[1]; // Extract ward number dynamically
            loadWardData(zoneName.split(" ")[1], wardNo, wardName); // Call the single function
            getwardBoundary(wardNo);
            return false;
        };

        wardsDropdown.appendChild(wardElement);
    });
}*/

function populateWardsDropdown(zoneNo) {
    const wardsDropdown = document.getElementById('zonesDropdownwards');
    wardsDropdown.innerHTML = ''; // Clear existing content

    // Fetch the wards data for the selected zone
    fetch(`${BASE_URL}/getWardsForZone?zone_no=${zoneNo}`)
        .then(response => response.json())
        .then(data => {
          //  //  console.log("✅ Wards API Response:", data);  // Debugging: Log the wards data
			//  console.log("✅ Wards API Response");
			
            if (data && data.status && Array.isArray(data.data)) {
                // Loop through the wards and create links
                data.data.forEach(ward => {
                    const wardElement = document.createElement('a');
                    wardElement.href = "#";
                    wardElement.innerHTML = `Ward ${ward.ward_no}`;  // Assuming the ward has 'ward_no' property

                    // When a ward is clicked, load its details
                    wardElement.onclick = function () {
                        const wardNo = ward.ward_no;  // Use 'ward_no' from the API
                        loadWardData(zoneNo, wardNo, `Ward ${wardNo}`); 
                        getwardBoundary(wardNo); // Fetch ward data
                        return false;  // Prevent the default anchor link behavior
                    };

                    wardsDropdown.appendChild(wardElement);
                });
            } else {
                console.error("❌ No wards data found for the selected zone:");
                wardsDropdown.innerHTML = "<p>No wards available for this zone.</p>";  // Show a fallback message if no wards are found
            }
        })
        .catch(error => {
            console.error("❌ Error fetching wards data:", error);
            wardsDropdown.innerHTML = "<p>Error loading wards.</p>";  // Show a fallback message if the fetch fails
        });
}

function loadWardData(zoneNo, wardNo, wardName) {
    fetch(`${BASE_URL}/getZoneWardData?zone_no=${zoneNo}&ward_no=${wardNo}`)
        .then(response => response.json())
        .then(responseData => {
            if (responseData.status) {
               // //  console.log("Ward Data Fetched:", responseData);

                // Get content container
                const content = document.getElementById('content');
                content.innerHTML = '';

                // Set active class for the Wards tab
                document.querySelectorAll('.tab').forEach(tab => tab.classList.remove('active'));
                document.querySelector('[data-tab="Wards"]')?.classList.add('active');

                // Create Ward Info Card
                const wardInfoCard = document.createElement('div');
                wardInfoCard.className = 'card ward-card';
                wardInfoCard.innerHTML = `<h4>${wardName}</h4>`;
                content.appendChild(wardInfoCard);

                // Define dynamic details with colors and onclick functions
                const details = [
                   
                    { 
                        title: 'Total Road Length', 
                        value: `<a href="javascript:void(0)" onclick="Kanpur_Zone_no('ward_no', '${wardNo}'); updateNavBarWithFunctionName('Ward-${wardNo} Total Road Length');" style="color:black;">${responseData.length_km.toFixed(2)} km</a>` 
                    },
                    { 
                        title: 'Total No. of Roads', 
                        value: `<a href="javascript:void(0)" onclick="Kanpur_Zone_no('ward_no', '${wardNo}'); updateNavBarWithFunctionName('Ward-${wardNo} Total Road Count');" style="color:black;">${responseData.total_no_of_roads}</a>` 
                    },
                    { 
                        title: 'Road Condition :', 
                        value: `Good - <a href="javascript:void(0)" onclick="Kanpur_Ward_Condition('${wardNo}', 'condition', 'Good'); updateNavBarWithFunctionName('Ward-${wardNo} Road Condition : Good');" style="color:green;">${responseData.count_green}</a> 
                                <br> Moderate - <a href="javascript:void(0)" onclick="Kanpur_Ward_Condition('${wardNo}', 'condition', 'Moderate'); updateNavBarWithFunctionName('Ward-${wardNo} Road Condition : Moderate');" style="color:yellow;">${responseData.count_yellow}</a> 
                                <br> Poor - <a href="javascript:void(0)" onclick="Kanpur_Ward_Condition('${wardNo}', 'condition', 'Poor'); updateNavBarWithFunctionName('Ward-${wardNo} Road Condition : Poor');" style="color:red;">${responseData.count_red}</a>
								<br> NA - <a href="javascript:void(0)" onclick="Kanpur_Ward_Condition('${wardNo}', 'condition', 'NA'); updateNavBarWithFunctionName('Ward-${wardNo} Road Condition : NA');" style="color:#e5a8d4;">${responseData.count_na}</a>` 

								},
                    { 
                        title: 'Materials', 
                        value: `Bitumen - <a href="javascript:void(0)" onclick="Kanpur_Ward_Material('${wardNo}', 'material', 'Bitumen'); updateNavBarWithFunctionName('Ward-${wardNo} Road Material : Bitumen');" style="color:darkred;">${responseData.bitumen}</a> 
                                <br> CC - <a href="javascript:void(0)" onclick="Kanpur_Ward_Material('${wardNo}', 'material', 'CC'); updateNavBarWithFunctionName('Ward-${wardNo} Road Material : CC');" style="color:cyan;">${responseData.cc}</a> 
                                <br> Interlocking - <a href="javascript:void(0)" onclick="Kanpur_Ward_Material('${wardNo}', 'material', 'Interlocking'); updateNavBarWithFunctionName('Ward-${wardNo} Road Material : Interlocking');" style="color:blue;">${responseData.interlocking}</a> 
                                <br> BOE - <a href="javascript:void(0)" onclick="Kanpur_Ward_Material('${wardNo}', 'material', 'BOE'); updateNavBarWithFunctionName('Ward-${wardNo} Road Material : BOE');" style="color:pink;">${responseData.boe}</a> 
                                <br> Kachcha - <a href="javascript:void(0)" onclick="Kanpur_Ward_Material('${wardNo}', 'material', 'Kachcha'); updateNavBarWithFunctionName('Ward-${wardNo} Road Material Kachcha');" style="color:purple;">${responseData.kachcha}</a>` 
                    },
                    { 
                        title: 'Ownership', 
                        value: `KNN - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership','KNN'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Kanpur Nagar Nigam');" style="color:#5aeee5;">${responseData.knn}</a> 
                                <br> PWD - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'PWD'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : PWD');" style="color:#69E70F;">${responseData.pwd}</a> 
                                <br> PVT - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Private Roads'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Private Roads');" style="color:#ed2323;">${responseData.pvt}</a> 
                                <br> NHAI - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership','NHAI'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : National Highways Authority of India');" style="color:blue;">${responseData.nhai}</a> 
                                <br> Development Authority - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Development Authority'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Kanpur Development Authority');" style="color:#f16a16;">${responseData.kda}</a>
                                <br> Railway - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Railway'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Railway');" style="color:yellow;">${responseData.railway}</a> 

                                <br> Defence - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Defence'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Defence');" style="color:#ecc82e;">${responseData.defence}</a> 
                                <br> Department Roads - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Departmenmtal Roads'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Departmental Road');" style="color:#8d139b;">${responseData.department}</a>
                                <br> Institutional Roads - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Institutional Road'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Institutional Roads');" style="color:#168de7;">${responseData.count_institutional}</a>
                                <br> Others - <a href="javascript:void(0)" onclick="Kanpur_Ward_Ownership('${wardNo}', 'ownership', 'Others'); updateNavBarWithFunctionName('Ward-${wardNo} Road Ownership : Others');" style="color:#831042;">${responseData.others}</a>` 

              
                            },
                            {
                                title: 'cus',
                                value: ` 14th Finance - <a href="javascript:void(0)" onclick="Kanpur_Ward_cus('${wardNo}','cus','14th Finance'); updateNavBarWithFunctionName('Ward-${wardNo} Road CUS : 14th Finance');" style="color: #ec1248;">${responseData.count_finance14th}</a><br>
                                    15th Finance - <a href="javascript:void(0)" onclick="Kanpur_Ward_cus('${wardNo}','cus','15th Finance'); updateNavBarWithFunctionName('Ward-${wardNo} Road CUS : 15th Finance');" style="color: #e63dee;">${responseData.count_finance15th}</a><br>
                                    Nagar Nigam Nidhi - <a href="javascript:void(0)" onclick="Kanpur_Ward_cus('${wardNo}','cus','Nagar Nigam Nidhi'); updateNavBarWithFunctionName('Ward-${wardNo} Road CUS : Nagar Nigam Nidhi');" style="color:cyan;">${responseData.count_nnn}</a><br>
									NA - <a href="javascript:void(0)" onclick="Kanpur_Ward_cus('${wardNo}','cus','NA'); updateNavBarWithFunctionName('Ward-${wardNo} Road CUS : Nagar Nigam Nidhi');" style="color:cyan;">${responseData.count_n}</a><br>
									PWD - <a href="javascript:void(0)" onclick="Kanpur_Ward_cus('${wardNo}','cus','Nagar Nigam Nidhi'); updateNavBarWithFunctionName('Ward-${wardNo} Road CUS : PWD');" style="color:#69E70F;">${responseData.count_pwd}</a><br>

									 Others - <a href="javascript:void(0)" onclick="Kanpur_Ward_cus('${wardNo}','cus_class','Others'); updateNavBarWithFunctionName('Ward-${wardNo} Road CUS : Others');" style="color: #831042;">${responseData.count_cus_class_others}</a><br>
                           `  },
                           {
                            title: 'Type Sub Category',
                            value: `
                                Local Street - <a href="javascript:void(0)" onclick="Kanpur_Ward_TypeSub('${wardNo}','category','Local Street'); updateNavBarWithFunctionName('Ward-${wardNo} Road Category : Local Street');" style="color: #14cee3;">${responseData.count_local_street} </a><br>
                                Collector - <a href="javascript:void(0)" onclick="Kanpur_Ward_TypeSub('${wardNo}','category','Collector'); updateNavBarWithFunctionName('Ward-${wardNo} Road Category : Collector');" style="color: #e63dee;">${responseData.count_collector}</a><br>
                                Expressway - <a href="javascript:void(0)" onclick="Kanpur_Ward_TypeSub('${wardNo}','category','Expressway'); updateNavBarWithFunctionName('Ward-${wardNo} Road Category : Expressway');" style="color: #ec1248;">${responseData.count_expressway}</a><br>
                                Arterial - <a href="javascript:void(0)" onclick="Kanpur_Ward_TypeSub('${wardNo}','category','Arterial'); updateNavBarWithFunctionName('Ward-${wardNo} Road Category : Arterial');" style="color: #e1ca4c;">${responseData.count_arterial}</a><br>
                                Sub Arterial - <a href="javascript:void(0)" onclick="Kanpur_Ward_TypeSub('${wardNo}','category','Subarterial'); updateNavBarWithFunctionName('Ward-${wardNo} Road Category : Subarterial');" style="color: #83e45c;">${responseData.count_subarterial1}</a><br>
                
                                `
                            ,
                        }
                ];

                // Create and append vertical detail cards
                details.forEach(detail => {
                    const detailElement = document.createElement('div');
                    detailElement.className = 'card detail-card';
                    detailElement.innerHTML = `<h4>${detail.title}</h4><p>${detail.value}</p>`;
                    content.appendChild(detailElement);
                });

            } else {
                console.error('Error:', responseData.message);
            }
        })
        .catch(error => {
            console.error('Error fetching ward data:', error);
        });
}


function setCurrentWard(zoneName, wardName) {
    selectedZone = zoneName;
    selectedWard = wardName;
    navigateTo('WardDetails');
}

let selectedZone = null;
let selectedWard = null;

function removeWards() {
    selectedWard = ''; // Clear current ward selection
    const content = document.getElementById('content');
    content.innerHTML = '';
}

//--------------------------------------ward wise Deatils -------------------------------------------------------------------------

function updateWards(zoneName) {
    const content = document.getElementById('content');
    content.innerHTML = '';

    // Display a card showing which zone's wards are being displayed
    const wardInfoCard = document.createElement('div');
    wardInfoCard.className = 'card';
    wardInfoCard.style.backgroundColor = '#5072A7';
    wardInfoCard.style.alignContent = 'center';
    wardInfoCard.style.textAlign = 'center';
    wardInfoCard.style.color = 'white';
    wardInfoCard.innerHTML = `
        <h4> Wards in ${zoneName}</h4>
    `;
    content.appendChild(wardInfoCard);

    if (!data[zoneName] || !data[zoneName].wards) {
        const noWardsCard = document.createElement('div');
        noWardsCard.className = 'card';
        // noWardsCard.style.backgroundColor = getUniqueColor();
        noWardsCard.innerHTML = '<p>No wards data available for this zone.</p>';
        content.appendChild(noWardsCard);
        return;
    }

    const wards = data[zoneName].wards;
    Object.keys(wards).forEach(wardName => {
        const ward = wards[wardName];
        const wardElement = document.createElement('div');
        wardElement.className = 'card';
        // wardElement.style.backgroundColor = getUniqueColor();
        wardElement.innerHTML = `
            <h4>${wardName}</h4>
            <p>Total No. of Roads: ${ward.totalRoads}</p>
            <a href="#${wardName}" onclick="setCurrentWard('${wardName}'); return false;">View Details</a>
        `;
        content.appendChild(wardElement);
    });
}

function minimize() {
    const topnav = document.getElementById('topnav');
    const contentWrapper = document.getElementById('content-wrapper');

    topnav.style.bottom = '2%'; // Reduced height when minimized

    contentWrapper.style.height = '0'; // Reduced height when minimized
    contentWrapper.style.overflow = 'hidden';
    contentWrapper.style.opacity = '0.5'; // Slight opacity to indicate minimized state

}

function maximize() {
    const topnav = document.getElementById('topnav');
    const contentWrapper = document.getElementById('content-wrapper');

    topnav.style.bottom = '34%'; // Reduced height when minimized
    topnav.style.display = 'flex';

    contentWrapper.style.height = 'auto'; // Restore original height
    contentWrapper.style.overflow = 'hidden'; // Enable scrolling if necessary
    contentWrapper.style.opacity = '1'; // Full opacity when maximized
}

function closeNav() {
    document.getElementById('topnav').style.display = 'none';
    document.getElementById('content-wrapper').style.display = 'none';
 //   document.getElementById('showButton').classList.add('show');
}

function summary_table() {
//  console.log("table-icon clicked");
    const topnav = document.getElementById('topnav');
    const contentWrapper = document.getElementById('content-wrapper');

    document.getElementById('road-filter').style.display = 'none';
   document.getElementById('filterBox').style.display = 'none';
     document.getElementById('query_tab').style.display = 'none';


    if (topnav.classList.contains('hidden')) {
        topnav.classList.remove('hidden');
        contentWrapper.classList.remove('hidden');
    } else {
        topnav.classList.add('hidden');
        contentWrapper.classList.add('hidden');
    }
}
// Initially hide the topnav and content-wrapper
document.addEventListener('DOMContentLoaded', () => {
    const topnav = document.getElementById('topnav');
    const contentWrapper = document.getElementById('content-wrapper');
    topnav.classList.add('hidden');
    contentWrapper.classList.add('hidden');
});

// Initialize view
navigateTo('Summary');

//------------------------------------------------------ clear vector layer ------------------------------------------------------------//
function clearVectorLayers() {
    // Create an array to hold layers that you want to preserve
    map.getLayers().getArray().slice().forEach(layer => {
        if (layer instanceof ol.layer.Vector 
           //  && !isLayerInPreservedList(layer)
        ) {
            map.removeLayer(layer);
        }
    });
    map.getOverlays().clear();

}

// Function to append data to the table
function appendToSummaryTable(data) {
    if (Array.isArray(data)) {
        data.forEach(item => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${item.gis_id}</td>
				<td>${item.road_id}</td>
                <td>${item.zone_no}</td>
                <td>${item.zone_name}</td>
                <td>${item.ward_no}</td>
                <td>${item.ward_name}</td>
                <td>${item.ownership}</td>
                <td>${item.category}</td>
                <td>${item.road_name}</td>
                <td>${item.row_meter}</td>
                <td>${item.row_apr}</td>
                <td>${item.carriage_w}</td>
                <td>${item.material}</td>
               <td>${item.length_km ? item.length_km.toFixed(2) : 'N/A'}</td>
                <td>${item.condition}</td>
                <td>${item.yoc}</td>
                <td>${item.cus}</td>
                <!-- Add more table columns if necessary -->
            `;

            dataTableBody_summary.appendChild(row);

            row.addEventListener('click', function () {
                if (item.geom_wkt) {
                    zoomToRoadFeature(item.geom_wkt);  // Zoom to the road and highlight it
                    highlightAndScrollToRow(row);      // Highlight the clicked row
                }
            });

        });
    } else {
        console.error('Expected an array but received:', data);
    }
}
// function for highlighting table row and click on table then highlight layer--------------//

/*map.on('singleclick', function (evt) {
    let viewResolution = map.getView().getResolution();
    let wmsSource = currentLayer.getSource();
    let url = wmsSource.getFeatureInfoUrl(
        evt.coordinate,
        viewResolution,
        'EPSG:4326',
        { 'INFO_FORMAT': 'application/json' } // Get JSON response
    );
    if (url) {
        fetch(url)
            .then(response => response.json())
            .then(data => {
                //  console.log('GeoServer Response:', data);
                if (data.features && data.features.length > 0) {
                    let properties = data.features[0].properties;
                    let gisId = properties.gis_id;
                    highlightTableRowByGISID(gisId);
                    highlightFeatureOnMap(gisId)
                }
            })
            .catch(error => console.error('Error fetching feature info:', error));
    }
    
});*/
map.on('singleclick', function (evt) {
    const viewResolution = map.getView().getResolution();
    const projection = map.getView().getProjection();
    const source = currentLayer?.getSource?.();
    // :white_check_mark: Case 1: WMS Layer
    if (source && typeof source.getFeatureInfoUrl === 'function') {
        const url = source.getFeatureInfoUrl(
            evt.coordinate,
            viewResolution,
            projection,
            { 'INFO_FORMAT': 'application/json' }
        );
        if (url) {
            fetch(url)
                .then(response => response.json())
                .then(data => {
                  //  //  console.log('GeoServer Response:', data);
                    if (data.features && data.features.length > 0) {
                        let properties = data.features[0].properties;
                       // //  console.log("WMS Feature Properties:", properties);
                        let gisId = properties.gis_id;
                        if (gisId) {
                           // //  console.log('Feature ID:', data.features[0].id);
                            highlightTableRowByGISID(gisId);
                            highlightFeatureOnMap(gisId);
                        } else {
                            console.warn('No GIS ID in WMS feature.');
                        }
                    } else {
                        console.warn('No features found in WMS click.');
                    }
                })
                .catch(error => console.error('Error fetching WMS feature info:', error));
        }
    }
    // :white_check_mark: Case 2: Vector Layer Feature (like from API)
    else {
        let found = false;
        map.forEachFeatureAtPixel(evt.pixel, function (feature, layer) {
            if (layer === currentLayer || layer === vectorLayer_Roads) {
                let props = feature.getProperties();
               // //  console.log("Feature Properties:", props);
                const gisId = props.gis_id || props.gid || props.GIS_ID || null;
                if (gisId) {
                    highlightTableRowByGISID(gisId);
                    highlightFeatureOnMap(gisId);
                    // :white_check_mark: Show the dialog for clicked API-based roads
                    lastSelectedFeature = feature;
                    document.getElementById("roadDialog").style.display = 'block';
                } else {
                    console.warn('Feature has no GIS ID');
                }
                found = true;
                return true;
            }
        }, { hitTolerance: 5 });
        if (!found) {
            console.warn("No feature selected.");
        }
    }
});

// :white_check_mark: Function to Highlight the Corresponding Table Row
function highlightTableRowByGISID(gisId) {
    let tableRows = document.querySelectorAll("#dataTable_summary tbody tr");
    tableRows.forEach(row => {
        row.classList.remove("highlight"); // Remove previous highlight
        let rowGISID = row.getElementsByTagName("td")[0].innerText; // Assuming GIS ID is in the first column
        if (rowGISID == gisId) {
            row.classList.add("highlight");
            row.scrollIntoView({ behavior: "smooth", block: "center" });
        }
    });
}

let highlightLayer;
// :white_check_mark: Function to Append Data to Table and Add Click Event for Highlighting
function Table_Row_and_Layer_highlight(data) {
   // let dataTableBody_summary = document.getElementById("dataTableBody_summary");
    dataTableBody_summary.innerHTML = ""; // Clear previous data
	if (data.length === 0) {
	       const emptyRow = document.createElement('tr');
	       emptyRow.innerHTML = '<td colspan="18">No data available</td>';
	       dataTableBody_summary.appendChild(emptyRow);
	       return;
	   }
    if (Array.isArray(data)) {
        data.forEach(item => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${item.gis_id}</td>
				<td>${item.road_id}</td>
                <td>${item.zone_no}</td>
                <td>${item.zone_name}</td>
                <td>${item.ward_no}</td>
                <td>${item.ward_name}</td>
                <td>${item.ownership}</td>
                 <td>${item.category}</td>
                <td>${item.road_name}</td>
                <td>${item.row_meter}</td>
                <td>${item.row_apr}</td>
                <td>${item.carriage_w}</td>
                <td>${item.material}</td>
                <td>${item.length_km ? item.length_km.toFixed(2) : 'N/A'}</td>
                <td>${item.condition}</td>
                <td>${item.yoc}</td>
                <td>${item.cus}</td>
				

            `;
            // :white_check_mark: Add Click Event to Row
            row.addEventListener('click', function () {
                let gisId = item.gis_id; // Get GIS ID from row data
                highlightFeatureOnMap(gisId); // Call function to highlight feature
                highlightTableRow(row); // Highlight the selected table row
            });
            dataTableBody_summary.appendChild(row);
        });
    } else {
        console.error('Expected an array but received:', data);
    }
}
// :white_check_mark: Function to Highlight the Table Row
function highlightTableRow(selectedRow) {
    let tableRows = document.querySelectorAll("#dataTable_summary tbody tr");
    tableRows.forEach(row => {
        row.classList.remove("highlight"); // Remove previous highlight
    });
    selectedRow.classList.add("highlight"); // Add highlight to selected row
}
// :white_check_mark: Function to Highlight Feature on Map Based on GIS ID
function highlightFeatureOnMap(gisId) {
    let wfsUrl = `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.1.0&request=GetFeature
        &typename=KNN_Summary:kanpur_road_net
        &outputFormat=application/json
        &CQL_FILTER=gis_id=${gisId}`;
   // //  console.log('Fetching Feature:', wfsUrl);
    fetch(wfsUrl)
        .then(response => response.json())
        .then(data => {
          //  //  console.log('WFS Response:', data); // :white_check_mark: Debug the response
            if (data.features && data.features.length > 0) {
                let feature = new ol.format.GeoJSON().readFeature(data.features[0], {
                    dataProjection: 'EPSG:4326',
                    featureProjection: map.getView().getProjection()
                });
              //  //  console.log('Feature to Highlight:', feature); // :white_check_mark: Debug feature
                addFeatureHighlight(feature);
            } else {
                console.warn('No matching feature found for GIS ID:', gisId);
            }
        })
        .catch(error => console.error('Error fetching WFS feature:', error));
}
// :white_check_mark: Function to Add and Highlight the Selected Feature
function addFeatureHighlight(feature) {
    map.removeLayer(highlightLayer);
    if (!feature) {
        console.warn("No feature found to highlight.");
        return;
    }
     highlightLayer = new ol.layer.Vector({
        source: new ol.source.Vector(),
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'yellow', // Highlight border color
                width: 7 // Stroke width
            }),
            fill: new ol.style.Fill({
                color: 'rgba(255, 255, 0, 0.3)' // Semi-transparent yellow fill
            })
        })
    });
    map.addLayer(highlightLayer); // Add highlight layer to map
   //.getSource().clear(); // Clear previous highlights
    highlightLayer.getSource().addFeature(feature); // Add feature to highlight layer
    // Ensure the feature has valid geometry before zooming
    let extent = feature.getGeometry().getExtent();
    if (extent && extent[0] !== Infinity) {
        map.getView().fit(extent, { duration: 1000, padding: [50, 50, 50, 50] });
    } else {
        console.warn("Feature has invalid geometry:", feature);
    }
}

/////-------------------------------Table for Drain-Zooming and highlight also------------//////
/*function Table_Row_and_Layer_highlight_Drain(data) {
    // let dataTableBody_summary = document.getElementById("dataTableBody_summary");
    dataTableBody_Drain.innerHTML = ""; // Clear previous data
     if (Array.isArray(data)) {
         data.forEach(item => {
             const row = document.createElement('tr');
             row.innerHTML = `
          
             <td>${item.zone_no}</td>
			 
             <td>${item.zone_name}</td>
             <td>${item.ward_no}</td>
             <td>${item.ward_name}</td>
             <td>${item.ownership}</td>
             <td>${item.category}</td>
             <td>${item.status}</td>
             <td>${item.material}</td>
             <td>${item.length}</td>
             <td>${item.condition}</td>
             <td>${item.const_year}</td>
             <td>${item.width}</td>
             <td>${item.depth}</td>
             `;
             // :white_check_mark: Add Click Event to Row
             row.addEventListener('click', function () {
                 let gisId1 = item.gid; // Get GIS ID from row data
           //      highlightFeatureOnMap_Drain(gisId); // Call function to highlight feature
             //    highlightTableRow_Drain(row); // Highlight the selected table row
             });
             dataTableBody_Drain.appendChild(row);
         });
     } else {
         console.error('Expected an array but received:', data);
     }
 }*/

// Function to append data to the table
function appendToSummaryTablefilter(data) {
    if (Array.isArray(data)) {
        data.forEach(item => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${item.gis_id}</td>
				<td>${item.road_id}</td>
                <td>${item.zone_no}</td>
                <td>${item.zone_name}</td>
                <td>${item.ward_no}</td>
                <td>${item.ward_name}</td>
                <td>${item.ownership}</td>
                <td>${item.category}</td>
                <td>${item.road_name}</td>
                <td>${item.row_meter}</td>
                <td>${item.row_apr}</td>
                <td>${item.carriage_w}</td>
                <td>${item.material}</td>
                 <td>${item.length_km ? item.length_km.toFixed(2) : 'N/A'}</td>
                <td>${item.condition}</td>
                <td>${item.yoc}</td>
                <td>${item.cus}</td>
                <!-- Add more table columns if necessary -->
            `;
            dataTableBody_summaryfilter.appendChild(row);
            row.addEventListener('click', function () {
                if (item.geom_wkt) {
                    zoomToRoadFeature(item.geom_wkt);  // Zoom to the road and highlight it
                    highlightAndScrollToRow(row);      // Highlight the clicked row
                }
            });

        });
    } else {
        console.error('Expected an array but received:', data);
    }
}

//-----------------------------Data fetch to table summary------------//

var currentLayer = null;

function removeCurrentLayer() {
    if (currentLayer) {  // Check if there's a current layer on the map
        map.removeLayer(currentLayer);  // Remove the current layer from the map
        currentLayer = null;  // Reset the currentLayer variable
    }
}

// function Kanpur_Zone_no() {
//     removeCurrentLayer();
//     clearVectorLayers();
//     // Create the WMS layer
//     currentLayer = new ol.layer.Image({
//         title: 'Zone Boundary',
//         source: new ol.source.ImageWMS({
//             url: 'http://localhost:8080/geoserver/Ayodhya/wms',
//             params: {
//                 'LAYERS': 'Ayodhya:Ayodhaya Zone Boundary',
//                 // 'TILED':true,
//                 // 'FORMAT': 'image/png8'
//             },
//             ratio: 1,
//             serverType: 'geoserver'
//         })
//     });

//     // Add the layer to the map
//     map.addLayer(currentLayer);
// }
// function Kanpur_Ward_NO() {
//     removeCurrentLayer(); clearVectorLayers();
//     currentLayer = new ol.layer.Image({
//         title: 'Ward Boundary',
//         //     extent: [-180, -90, -180, 90],
//         source: new ol.source.ImageWMS({
//             url: 'http://localhost:8080/geoserver/Ayodhya/wms',
//             params: {
//                 'LAYERS': 'Ayodhya:Ayodhaya Ward Boundary',

//             },
//             ratio: 1,
//             serverType: 'geoserver'
//         })
//     });

//     //overlays.getLayers().push(LNN_Ward_Boundary);
//     map.addLayer(currentLayer);
// }

//--------------popup code for road----------------------//
/*function KNN_Road_popup() {
    // Create a popup element
    const popup = document.createElement('div');
    popup.id = 'popup';
    popup.style.position = 'absolute';
    //  popup.style.background = 'white';
    popup.style.border = '3px solid black';
    popup.style.padding = '1px';
    // popup.style.width = '180px';
    popup.style.display = 'none';
    document.body.appendChild(popup);

    // Create an overlay for the popup
    const overlay = new ol.Overlay({
        element: popup,
        positioning: 'top',
        stopEvent: true,
        offset: [0, -10]
    });
    map.addOverlay(overlay);

    // Add a click event listener
    map.on('singleclick', function (event) {
        const viewResolution = map.getView().getResolution();
        const source = currentLayer.getSource();

        const url = source.getFeatureInfoUrl(
            event.coordinate,
            viewResolution,
            map.getView().getProjection(),
            { 'INFO_FORMAT': 'application/json' }
        );

        if (url) {
            fetch(url)
                .then((response) => response.json())
                .then((data) => {
                    if (data.features && data.features.length > 0) {
                        const feature = data.features[0];
                        const properties = feature.properties;

                        // Show the popup with feature info
                        popup.innerHTML = `
                      <table style=background-color:white; ><tr style=background-color:white;><td><strong>Field Name</strong></td><td><strong>Value</strong></td></tr>
                       <tr><td> <strong>Zone No.</strong></td><td> ${properties.zone_no || 'N/A'}</td></tr>
                         <tr><td> <strong>Zone Name</strong></td><td> ${properties.zone_name || 'N/A'}</td></tr>

                      <tr><td> <strong>Ward No.</strong></td><td> ${properties.ward_no || 'N/A'}</td></tr>
                         <tr><td> <strong>Ward Name</strong></td><td> ${properties.ward_name || 'N/A'}</td></tr>

                         <tr><td> <strong>Right of Way</strong></td><td> ${properties.row_meter || 'N/A'}</td></tr>
                           <tr><td> <strong>Carriage Width</strong></td><td> ${properties.carriage_w || 'N/A'}</td></tr>
                         <tr><td> <strong>Type</strong></td><td> ${properties.category || 'N/A'}</td></tr>
                          <tr><td> <strong>Condition</strong></td><td> ${properties.condition || 'N/A'}</td></tr>
                           <tr><td> <strong>Material</strong></td><td> ${properties.material || 'N/A'}</td> </tr>
                             <tr><td> <strong>Ownership</strong></td><td> ${properties.ownership || 'N/A'}</td></tr>
                               <tr><td> <strong>Length(Km)</strong></td><td> ${properties.length_km || 'N/A'}</td></tr>
                                <tr><td> <strong>Road Name</strong></td><td> ${properties.road_name || 'N/A'}</td></tr>
                                </table>
                      `;
                        popup.style.display = 'block';
                        overlay.setPosition(event.coordinate);
                    } else {
                        // Hide the popup if no feature is found
                        popup.style.display = 'none';
                    }
                })
                .catch(() => {
                    popup.style.display = 'none';
                });
        } else {
            popup.style.display = 'none';
        }
    });
}*/

function KNN_Road_popup() {
     const existingPopup = document.getElementById('popup_road');
    if (existingPopup) {
        existingPopup.remove();  // Remove any old popups
    }
    // Create a popup element
    const popup = document.createElement('div');
    popup.id = 'popup_road';
    popup.style.display = 'none';
    document.body.appendChild(popup);
    // Add a click event listener
  map.on('singleclick', function (event) {
        const viewResolution = map.getView().getResolution();
        const projection = map.getView().getProjection();
        const source = currentLayer?.getSource?.();
           // Hide the popup when clicking on the map
        // popup.style.display = 'none';
        // Check if current layer is WMS (has getFeatureInfoUrl function)
        if (source && typeof source.getFeatureInfoUrl === 'function') {
            const url = source.getFeatureInfoUrl(
                event.coordinate,
                viewResolution,
                projection,
                { 'INFO_FORMAT': 'application/json' }
            );
			if (url) {
						               fetch(url)
						                   .then(res => res.json())
						                   .then(data => {
						                       if (data.features && data.features.length > 0) {
						                           const properties = data.features[0].properties;
						                           selectedRoadProperties = properties;
						                           popup.innerHTML = buildPopupHTML(properties);
						                           popup.style.display = 'block';
						                           // Attach close button AFTER HTML loads
						                           setTimeout(() => {
						                               const closeBtn = document.getElementById("popupCloseBtn");
						                               if (closeBtn) {
						                                   closeBtn.onclick = () => popup.style.display = "none";
						                               }
						                           }, 0);
						                       } else popup.style.display = 'none';
						                   })
						                   .catch(() => popup.style.display = 'none');
						           }
						           return;
						       }
						       // ---------- VECTOR LAYER ----------
						       let found = false;
						       map.forEachFeatureAtPixel(event.pixel, function (feature, layer) {
						           if (layer === currentLayer) {
						               const properties = feature.getProperties();
						               selectedRoadProperties = properties;
						               popup.innerHTML = buildPopupHTML(properties);
						               popup.style.display = 'block';
						               // Attach close button AFTER HTML loads
						               setTimeout(() => {
						                   const closeBtn = document.getElementById("popupCloseBtn");
						                   if (closeBtn) {
						                       closeBtn.onclick = () => popup.style.display = "none";
						                   }
						               }, 0);
						               found = true;
						               return true;
						           }
						       });
						       if (!found)popup.style.display = 'none';
						   });

    function buildPopupHTML(properties) {
        return `
		  <div style="
				position:relative;
				            background: rgb(255 255 255 / 90%);
				            color: rgba(0, 0, 0, 1);
				            padding: 10px 13px;
				            border-radius: 10px;
				            border-left: 4px solid #3772a7ff;
				            box-shadow: 0 2px 10px rgba(240, 235, 235, 0.5);
				            font-family: 'Segoe UI', Roboto, sans-serif;
				            font-size: 14px;
				            line-height: 1.5;
				            max-width: 330px;
		">
		<span id="popupCloseBtn"
		            style="
		                position:absolute;
		                top:6px;
		                right:0px;
		                cursor:pointer;
		                font-size:20px;
		                color:#ff0000;
		                font-weight:bold;
		            ">&times;</span>
					<h3 style="margin-top:0; margin-bottom:8px; font-size:21px; color:brown;
					                  font-weight:900; border-bottom:1px solid #2a6194ff; padding-bottom:4px;">
					           Road Information
					       </h3>
		  <div class="row-line"><strong>Zone No :</strong> ${properties.zone_no || 'N/A'}</div>		
		  <div class="row-line"><strong>Road ID :</strong> ${properties.road_id || 'N/A'}</div>
		  <div class="row-line" ><strong>Zone Name :</strong> ${properties.zone_name || 'N/A'}</div>
		  <div class="row-line"><strong>Ward No :</strong> ${properties.ward_no || 'N/A'}</div>
		  <div class="row-line"><strong>Ward Name :</strong> ${properties.ward_name || 'N/A'}</div>
		  <div class="row-line"><strong>Right of Way :</strong> ${properties.row_meter || 'N/A'}</div>
		  <div class="row-line"><strong>Carriage Width :</strong> ${properties.carriage_w || 'N/A'}</div>
		  <div class="row-line"><strong>Category :</strong> ${properties.category || 'N/A'}</div>
		  <div class="row-line"><strong>Condition :</strong> ${properties.condition || 'N/A'}</div>
		  <div class="row-line"><strong>Material :</strong> ${properties.material || 'N/A'}</div>
		  <div class="row-line"><strong>Ownership :</strong> ${properties.ownership || 'N/A'}</div>
		  <div class="row-line"><strong>Length (Km) :</strong> ${
		  	      properties.length_km !== null && properties.length_km !== undefined
		  	          ? Number(properties.length_km).toFixed(2)
		  	          : 'N/A'
		  	  }</div>  <div class="row-line"><strong>Road Name :</strong> ${properties.road_name || 'N/A'}</div>
		</div>
		 

		        `;
		    }
		}

function Kanpur_Road_Length_Count() {
    removeCurrentLayer();
    clearVectorLayers();

    currentLayer = new ol.layer.Image({
        //  title: 'Ward Boundary',
        //     extent: [-180, -90, -180, 90],
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': '	KNN_Summary:kanpur_road_net',

            },
            ratio: 1,
            serverType: 'geoserver'
        })
    });

    //overlays.getLayers().push(LNN_Ward_Boundary);
    map.addLayer(currentLayer);
    KNN_Road_popup();

}


function Kanpur_Ownership(cqlFilter) {
    removeCurrentLayer(); clearVectorLayers();
    currentLayer = new ol.layer.Image({
        //   title: 'Ward Boundary',
        //     extent: [-180, -90, -180, 90],
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS':'	KNN_Summary:kanpur_road_net_own',                                  // 'KNN_Summary:ayodhaya_road_ownership',
                'CQL_FILTER': cqlFilter,
            },
            ratio: 1,
            serverType: 'geoserver'
        })
    });

    //overlays.getLayers().push(LNN_Ward_Boundary);
    map.addLayer(currentLayer);
    document.getElementById('summary-table').style.display = 'none';
     document.getElementById('Ownership_legend').style.display = 'block';
    document.getElementById('dataTable_summaryfilter').style.display = 'block';
    document.getElementById('tableContainer_summaryfilter').style.display = 'block';

    KNN_Road_popup();
    //  fetchKNNTypeData();
    updateTableWithFilteredDatamat(cqlFilter);
}

function Kanpur_Material(cqlFilter) {
    removeCurrentLayer(); clearVectorLayers();
    currentLayer = new ol.layer.Image({
        //   title: 'Ward Boundary',
        //     extent: [-180, -90, -180, 90],
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS':'KNN_Summary:kanpur_road_net_mat',                                  //'KNN_Summary:ayodhaya_road_material',
                'CQL_FILTER': cqlFilter,
            },
            ratio: 1,
            serverType: 'geoserver'
        })
    });

    //overlays.getLayers().push(LNN_Ward_Boundary);
    map.addLayer(currentLayer);
    document.getElementById('summary-table').style.display = 'none';
     document.getElementById('Material_legend').style.display = 'block';
    document.getElementById('dataTable_summaryfilter').style.display = 'block';
    document.getElementById('tableContainer_summaryfilter').style.display = 'block';

    KNN_Road_popup();
    //  fetchKNNTypeData();
    updateTableWithFilteredDatamat(cqlFilter);
}
function Kanpur_Category(cqlFilter) {
    removeCurrentLayer(); clearVectorLayers();
    currentLayer = new ol.layer.Image({
        //   title: 'Ward Boundary',
        //     extent: [-180, -90, -180, 90],
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_category',                                                        //'KNN_Summary:ayodhaya_road_data',
                'CQL_FILTER': cqlFilter,
            },
            ratio: 1,
            serverType: 'geoserver'
        })
    });

    //overlays.getLayers().push(LNN_Ward_Boundary);
    map.addLayer(currentLayer);
    document.getElementById('summary-table').style.display = 'none';
     document.getElementById('RoadCategory_legend').style.display = 'block';
    document.getElementById('dataTable_summaryfilter').style.display = 'block';
    document.getElementById('tableContainer_summaryfilter').style.display = 'block';

    KNN_Road_popup();
    // fetchKNNTypeData();
    updateTableWithFilteredData(cqlFilter);
}

function Kanpur_Condition(cqlFilter) {
    removeCurrentLayer(); clearVectorLayers();
    currentLayer = new ol.layer.Image({
        //   title: 'Ward Boundary',
        //     extent: [-180, -90, -180, 90],
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_condition',                                                        //'KNN_Summary:ayodhaya_road_data',
                'CQL_FILTER': cqlFilter,
            },
            ratio: 1,
            serverType: 'geoserver'
        })
    });

    //overlays.getLayers().push(LNN_Ward_Boundary);
    map.addLayer(currentLayer);
    document.getElementById('summary-table').style.display = 'none';
     document.getElementById('Condition_legend').style.display = 'block';
    document.getElementById('dataTable_summaryfilter').style.display = 'block';
    document.getElementById('tableContainer_summaryfilter').style.display = 'block';

    KNN_Road_popup();
    // fetchKNNTypeData();
    updateTableWithFilteredData(cqlFilter);
}
function fetchKNNTypeData() {
    fetch(`${BASE_URL}/getAlltypeName`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            // Add any required request body
        })
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(responseData => {
           // //  console.log('Received data:', responseData);
            // Clear existing table rows
            dataTableBody_summaryfilter.innerHTML = '';
            // Pass the correct data to the function
            appendToSummaryTablefilter(responseData.data);
        })
        .catch(error => {
            console.error('Error fetching data:', error);
        });
}



//--------------------Search bar code--------------------------//
/*$(document).ready(function () {
    // Initialize Select2 on the dropdown
    $('#roadNamesDropdown').select2({
        placeholder: ".. Search by road name",
        allowClear: true
    });

    // Define your WFS parameters
    var wfsParams = {
        service: 'WFS',
        version: '1.1.0',
        outputFormat: 'application/json',
        srsName: 'EPSG:4326', // Coordinate system of your data
        typeName: 'KNN_Summary:kanpur_road_net',   // Replace with your WFS layer typename
        url: `${GEOSERVER_BASE_URL}/wfs` // Replace with your WFS server URL
    };

    // Create a vector source and layer
    var vectorSource = new ol.source.Vector({
        format: new ol.format.GeoJSON()
    });

    var vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'cyan', // custom line color
                width: 5 // custom line width in pixels
            })
        })
    });
    map.addLayer(vectorLayer);

    // Define the URL for the WFS request
    const url = `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.0.0&request=GetFeature&typeName=KNN_Summary:kanpur_road_net&outputFormat=application/json`;

    // Create the XMLHttpRequest
    let xhr = new XMLHttpRequest();
    xhr.open('GET', url, true);

    xhr.onreadystatechange = function () {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                // Parse the JSON response
                let response = JSON.parse(xhr.responseText);

                // Extract road_name properties from the features, filter out nulls
                let roadNames = response.features
                    .map(feature => feature.properties.road_name)
                    .filter(roadName => roadName !== null && roadName !== '');

                populateDropdown(roadNames);
                // Log the road names
                //  console.log('Road Names:', roadNames);
            } else {
                console.error('Error:', xhr.responseText);
            }
        }
    };

    // Send the request
    xhr.send();

    function populateDropdown(roadNames) {
        let dropdown = $('#roadNamesDropdown');

        // Clear existing options
        dropdown.empty();

        // Create a default option
        let defaultOption = new Option('Search by Road Name', '', true, true);
        dropdown.append(defaultOption);

        // Populate dropdown with road names
        roadNames.forEach(roadName => {
            let option = new Option(roadName, roadName, false, false);
            dropdown.append(option);
        });

        // Refresh Select2
        dropdown.trigger('change');
    }

    // Add an event listener to the dropdown
    $('#roadNamesDropdown').on('change', function () {
        let selectedRoadName = $(this).val();
        if (selectedRoadName) {
            fetchRoadData(selectedRoadName);
        }
    });

    function fetchRoadData(roadName) {
        let fetchUrl = wfsParams.url + '?service=' + wfsParams.service +
            '&version=' + wfsParams.version +
            '&request=GetFeature&typename=' + wfsParams.typeName +
            '&outputFormat=' + wfsParams.outputFormat +
            '&srsname=' + wfsParams.srsName +
            '&CQL_FILTER=road_name=\'' + roadName + '\'';

        //  console.log(fetchUrl);

        let fetchXhr = new XMLHttpRequest();
        fetchXhr.open('GET', fetchUrl, true);

        fetchXhr.onreadystatechange = function () {
            if (fetchXhr.readyState === 4) {
                if (fetchXhr.status === 200) {
                    let response = JSON.parse(fetchXhr.responseText);
                    vectorSource.clear();
                    let features = new ol.format.GeoJSON().readFeatures(response);
                    vectorSource.addFeatures(features);
                    map.getView().fit(vectorSource.getExtent());
                } else {
                    //  console.log('Error:', fetchXhr.responseText);
                }
            }
        };

        fetchXhr.send();
    }

    // Popup overlay
    var container = document.getElementById('popup-search');
    var content = document.getElementById('popup-content-search');
    var closer = document.getElementById('popup-closer');

    var overlay = new ol.Overlay({
        element: container,
        autoPan: true,
        autoPanAnimation: {
            duration: 250
        }
    });
    map.addOverlay(overlay);

    closer.onclick = function () {
        overlay.setPosition(undefined);
        closer.blur();
        return false;
    };

    // Add a click event listener to the map
    map.on('click', function (evt) {
        var coordinate = evt.coordinate;
        var featureFound = false;

        map.forEachFeatureAtPixel(evt.pixel, function (feature) {
            var geometryType = feature.getGeometry().getType();

            // Debugging: Log the geometry type
            //  console.log('Clicked geometry type:', geometryType);

            if (geometryType === 'MultiLineString') {
                var properties = feature.getProperties();
                //  console.log('Point Feature:', properties);
                var contentHtml = '<h6>Road Data</h6>';
                for (var key in properties) {
                    if (properties.hasOwnProperty(key) && key !== 'geometry') { // Exclude geometry property
                        contentHtml += '<p><strong>' + key + ':</strong> ' + properties[key] + '</p>';
                    }
                }
                content.innerHTML = contentHtml;
                overlay.setPosition(coordinate);
                featureFound = true;
                return true; // Stop iteration after the first feature
            }

            if (geometryType === 'MultiLineString') {
                var properties = feature.getProperties();
                //  console.log('LineString Feature:', properties);
                var contentHtml = '<h6>Road Data</h6>';
                for (var key in properties) {
                    if (properties.hasOwnProperty(key) && key !== 'geometry' && key !== 'row_left' && key !== 'row_right') { // Exclude geometry property
                        contentHtml += '<p><strong>' + key + ':</strong> ' + properties[key] + '</p>';
                    }
                }
                content.innerHTML = contentHtml;
                overlay.setPosition(coordinate);
                featureFound = true;
                return true; // Stop iteration after the first feature
            }
        });

        // If no feature was found, hide the overlay
        if (!featureFound) {
            overlay.setPosition(undefined);
        }
    });
}); */

//--------------------Search bar code--------------------------//
var currentLayer = null;
//$(document).ready(function () {
    // Initialize Select2 on the dropdown
   // $('#roadNamesDropdown').select2({
    //    placeholder: "Search by road name",
     //   allowClear: true
  //  });
  $(document).ready(function () {
	$('#roadNamesDropdown').select2({
	    placeholder: "Type road name",
	    allowClear: true,
	    width: '100%',
		});
	
			$(document).on('keyup', '.select2-search__field', function () {
			    const typedText = $(this).val();
			    const selection = $('.select2-selection__rendered');
			    if (typedText && typedText.trim() !== '') {
			        selection
			            .text(typedText)
			            .attr('title', typedText)
			            .css({
			                'font-weight': '700',   // bold
			                'color': '#000000'      // black
			            });
			    } else {
			        selection
			            .text('Type road name or number')
			            .css({
			                'font-weight': '400',
			                'color': '#666666'
			            });
			    }
			});
    // Define your WFS parameters
    var wfsParams = {
        service: 'WFS',
        version: '1.1.0',
        outputFormat: 'application/json',
        srsName: 'EPSG:4326', // Coordinate system of your data
        typeName: 'KNN_Summary:kanpur_road_net',   // Replace with your WFS layer typename
        url: `${GEOSERVER_BASE_URL}/wfs` // Replace with your WFS server URL
    };
    // Create a vector source and layer
    var vectorSource = new ol.source.Vector({
        format: new ol.format.GeoJSON()
    });
    var vectorLayer = new ol.layer.Vector({
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'cyan', // Custom line color
                width: 5 // Custom line width in pixels
            })
        })
    });
    map.addLayer(vectorLayer);
    // Define the URL for the WFS request
    const url = `${GEOSERVER_BASE_URL}/wfs?service=WFS&version=1.0.0&request=GetFeature&typeName=KNN_Summary:kanpur_road_net&outputFormat=application/json`;
    // Create the XMLHttpRequest
    let xhr = new XMLHttpRequest();
    xhr.open('GET', url, true);
    xhr.onreadystatechange = function () {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                // Parse the JSON response
                let response = JSON.parse(xhr.responseText);
                // Extract road_name properties from the features, filter out nulls
				let roadNames = [...new Set(
				    response.features
				        .map(f => f.properties.road_name)
				        .filter(r => r && r.trim() !== '')
				)];
                populateDropdown(roadNames);
                // Log the road names
               // //  console.log('Road Names:', roadNames);
            } else {
                console.error('Error:', xhr.responseText);
            }
        }
    };
    // Send the request
    xhr.send();
	function populateDropdown(roadNames) {
	    let dropdown = $('#roadNamesDropdown');
	    dropdown.empty();
	    dropdown.append(new Option('', '', false, false));
	    roadNames.forEach(roadName => {
	        dropdown.append(new Option(roadName, roadName, false, false));
	    });
	    // IMPORTANT: Select2 refresh
	    dropdown.trigger('change.select2');
	}
	$('#roadNamesDropdown').on('select2:open', function () {
	    document.querySelector('.select2-search__field').focus();
	});
    // Add an event listener to the dropdown
   $('#roadNamesDropdown').on('change', function () {
      let selectedRoadName = $(this).val();
      if (selectedRoadName) {
            fetchRoadData(selectedRoadName);
       }
   });
    function fetchRoadData(roadName) {
        let fetchUrl = wfsParams.url + '?service=' + wfsParams.service +
            '&version=' + wfsParams.version +
            '&request=GetFeature&typename=' + wfsParams.typeName +
            '&outputFormat=' + wfsParams.outputFormat +
            '&srsname=' + wfsParams.srsName +
            '&CQL_FILTER=road_name=\'' + roadName + '\'';
      //  //  console.log(fetchUrl);
	
        let fetchXhr = new XMLHttpRequest();
        fetchXhr.open('GET', fetchUrl, true);
        fetchXhr.onreadystatechange = function () {
            if (fetchXhr.readyState === 4) {
                if (fetchXhr.status === 200) {
                    let response = JSON.parse(fetchXhr.responseText);
                    vectorSource.clear();
                    let features = new ol.format.GeoJSON().readFeatures(response);
                    vectorSource.addFeatures(features);
                    map.getView().fit(vectorSource.getExtent());
                     currentLayer = vectorLayer;  // :white_check_mark: Set the active layer
                     KNN_Road_popup();
                } else {
                    //  console.log('Error:', fetchXhr.responseText);
                }
            }
        };
        fetchXhr.send();
    }
});

//--------------------Search bar code end----------------------------//




////////////////////------------------------ward,type, material,ownership filter--------------------/////
/*const wardSelect = document.getElementById("wardSelect");
const totalWards = 100;  // Number of wards you want to show
// Create options dynamically
for (let i = 1; i <= totalWards; i++) {
    const option = document.createElement("option");
    option.value = i;
    option.textContent = "Ward " + i;
    wardSelect.appendChild(option);
}
const zoneSelect = document.getElementById("zoneSelect");
const totalZones = 6;  // Number of wards you want to show
// Create options dynamically
for (let i = 1; i <= totalZones; i++) {
    const option = document.createElement("option");
    option.value = i;
    option.textContent = "Zone " + i;
    zoneSelect.appendChild(option);
}*/
//Get references to the dropdowns




// Function to fetch zones in dropdown


function fetchZones(dropdownId = 'zoneSelect') {  // Default to 'zoneSelect' if no argument is passed
    const zoneDropdown = document.getElementById(dropdownId);  // Allow passing different dropdown IDs
    // Clear existing options
    zoneDropdown.innerHTML = '';
    // Add a default option
    const defaultOption = document.createElement('option');
    defaultOption.value = '';
    defaultOption.textContent = 'Select Zone';
    defaultOption.disabled = true;  // Make it non-selectable
    defaultOption.selected = true; // Set as selected by default
    zoneDropdown.appendChild(defaultOption);
    // Fetch zones from the backend
    fetch(`${BASE_URL}/getZones`)
        .then(response => response.json())
        .then(data => {
            if (data.status && data.data.length > 0) {
                // Populate zones
                data.data.forEach(zone => {
                    const option = document.createElement('option');
                    option.value = zone.zone_no;      // Set the zone number as value
                    option.textContent = zone.zone_name; // Display the zone number (you can change this to zone name if needed)
                    zoneDropdown.appendChild(option);
                });
            } else {
                console.error('No zones found.');
            }
        })
        .catch(error => {
            console.error('Error fetching zones:', error);
        });
}

function fetchWardsForZone(zone, dropdownId = 'wardSelect') {
    const wardDropdown = document.getElementById(dropdownId); // Use the dropdown ID passed as an argument
    // Clear current options
    wardDropdown.innerHTML = '';
    // Add a default option
    const defaultOption = document.createElement('option');
    defaultOption.value = '';
    defaultOption.textContent = 'Select Ward';
    defaultOption.disabled = true;  // Make it non-selectable
    defaultOption.selected = true; // Set as selected by default
    wardDropdown.appendChild(defaultOption);
    // Fetch wards for the selected zone
    fetch(`${BASE_URL}/getWardsForZone?zone_no=${zone}`)
        .then(response => response.json())
        .then(data => {
            if (data.status && data.data.length > 0) {
                // Populate wards in the dropdown
                data.data.forEach(ward => {
                    const option = document.createElement('option');
                    option.value = ward.ward_no;      // Set the ward number as value
                    option.textContent = ward.ward_no; // Display the ward number (You can change this to a more user-friendly name)
                    wardDropdown.appendChild(option);
                });
            } else {
                console.error('No wards found for the selected zone.');
            }
        })
        .catch(error => {
            console.error('Error fetching wards:', error);
        });
}


// Event listener for zone dropdown change
document.getElementById('zoneSelect').addEventListener('change', (e) => {
    const selectedZoneNo = e.target.value;

    if (selectedZoneNo) {
       // //  console.log('Selected Zone No:', selectedZoneNo);

        // Fetch wards for the selected zone
        fetchWardsForZone(selectedZoneNo);

        // Optional: Update map layer
        updateMapLayer(selectedZoneNo);
        const cqlFilter = `zone_no=${selectedZoneNo}`;
        // Optional: Update map table
        updateTableWithFilteredData(cqlFilter);
    }
});

//---------Don't Delete this commented code-----------//
// Function to update the displayed layer dynamically
// function updateAyodhyaRoadLayer(layerType) {
//     removeCurrentLayer();
//     clearVectorLayers();

//     // Define available layers
//     let layersMap = {
//         'type': 'KNN_Summary:ayodhaya_road_data',
//         'condition': 'KNN_Summary:ayodhaya_road_condition',
//         'material': 'KNN_Summary:ayodhaya_road_material',
//         'ownership': 'KNN_Summary:ayodhaya_road_ownership'
//     };
    
//     // Check if the selected layer exists
//     if (!layersMap[layerType]) {
//         console.error("Invalid layer type selected:", layerType);
//         return;
//     }

//     // Create a WMS layer based on user selection
//     let selectedLayer = new ol.layer.Image({
//         source: new ol.source.ImageWMS({
//             url: `${GEOSERVER_BASE_URL}/wms`,
//             params: {
//                 'LAYERS': layersMap[layerType],
//                 'TILED': true
//             },
//             ratio: 1,
//             serverType: 'geoserver'
//         })
//     });

//     selectedLayer.setZIndex(10); // Ensure it is displayed properly
//     map.addLayer(selectedLayer);
  
//     //  console.log(`Layer updated to: ${layersMap[layerType]}`);

//    // fetchTableData(layerType);
    
// }


//------------------------------------------------ summary filter based on zone , ward, material,ownership ---------------------------------------------------
document.addEventListener('DOMContentLoaded', () => {
    initializeDropdown('zoneSelect', '/getZones', 'zone_no');
    document.getElementById('zoneSelect').addEventListener('change', (e) => {
        const selectedZone = e.target.value;
        fetchAndPopulateWards(selectedZone, 'wardSelect');
        selectedFilters.zone = selectedZone;
        selectedFilters.ward = null; // Reset ward when zone changes
        updateMapAndTable();
    });
    const filters = ['ward', 'ownership', 'category', 'condition', 'material'];
    filters.forEach(filter => {
        document.querySelector(`.${filter}-dropdown`).addEventListener('change', (e) => {
            selectedFilters[filter] = e.target.value;
            // Reset other filters so legend/layer switches correctly
    if (filter === 'material') {
        selectedFilters.category = null;
        selectedFilters.ownership = null;
        selectedFilters.condition = null;
    }
    if (filter === 'category') {
        selectedFilters.material = null;
        selectedFilters.ownership = null;
        selectedFilters.condition = null;
    }
    if (filter === 'ownership') {
        selectedFilters.material = null;
        selectedFilters.category = null;
        selectedFilters.condition = null;
    }
    if (filter === 'condition') {
        selectedFilters.material = null;
        selectedFilters.category = null;
        selectedFilters.ownership = null;
    }
            updateMapAndTable();
        });
    });
});
const selectedFilters = { zone: null, ward: null, ownership: null, category: null, material: null ,condition: null};
function initializeDropdown(dropdownId, endpoint, key) {
    const dropdown = document.getElementById(dropdownId);
    dropdown.innerHTML = `<option value="">Select ${key.replace('_', ' ')}</option>`;
    fetch(`${BASE_URL}${endpoint}`)
        .then(res => res.json())
        .then(data => {
            if (data.status && data.data.length) {
                data.data.forEach(item => {
                    const option = document.createElement('option');
                    option.value = item[key];
                    option.textContent = item[key];
                    dropdown.appendChild(option);
                });
            }
        })
        .catch(err => console.error('Error fetching dropdown data:', err));
}
function fetchAndPopulateWards(zone, wardDropdownId) {
    const wardDropdown = document.getElementById(wardDropdownId);
    wardDropdown.innerHTML = '<option value="">Select Ward</option>';
    fetch(`${BASE_URL}/getWardsForZone?zone_no=${zone}`)
        .then(res => res.json())
        .then(data => {
            if (data.status && data.data.length) {
                data.data.forEach(ward => {
                    const option = document.createElement('option');
                    option.value = ward.ward_no;
                    option.textContent = ward.ward_no;
                    wardDropdown.appendChild(option);
                });
            }
        })
        .catch(err => console.error('Error fetching wards:', err));
}
function updateMapAndTable() {
    let filterConditions = [];
    if (selectedFilters.zone) filterConditions.push(`zone_no='${selectedFilters.zone}'`);
    if (selectedFilters.ward) filterConditions.push(`ward_no='${selectedFilters.ward}'`);
    if (selectedFilters.ownership) filterConditions.push(`ownership='${selectedFilters.ownership}'`);
    if (selectedFilters.condition) filterConditions.push(`condition='${selectedFilters.condition}'`);
    if (selectedFilters.category) filterConditions.push(`category='${selectedFilters.category}'`);
    if (selectedFilters.material) filterConditions.push(`material='${selectedFilters.material}'`);
    const cqlFilter = filterConditions.join(' AND ');
    const layer = determineLayer();
    updateMapLayer(layer, cqlFilter);
    updateTable(layer, cqlFilter);
}
function determineLayer() {
    if (selectedFilters.material) {
        document.getElementById('Material_legend').style.display = 'block';
        document.getElementById('Condition_legend').style.display = 'none';
        document.getElementById('RoadCategory_legend').style.display = 'none';
        document.getElementById('Ownership_legend').style.display = 'none';
        return 'KNN_Summary:kanpur_road_net_mat';
    } else if (selectedFilters.category) {
        document.getElementById('RoadCategory_legend').style.display = 'block';
        document.getElementById('Condition_legend').style.display = 'none';
        document.getElementById('Ownership_legend').style.display = 'none';
        document.getElementById('Material_legend').style.display = 'none';
        return 'KNN_Summary:kanpur_road_net_category';
    } else if (selectedFilters.ownership) {
        document.getElementById('Ownership_legend').style.display = 'block';
        document.getElementById('Condition_legend').style.display = 'none';
        document.getElementById('RoadCategory_legend').style.display = 'none';
        document.getElementById('Material_legend').style.display = 'none';
        return 'KNN_Summary:kanpur_road_net_own';
    } else if (selectedFilters.condition) {
        document.getElementById('Condition_legend').style.display = 'block';
        document.getElementById('RoadCategory_legend').style.display = 'none';
        document.getElementById('Ownership_legend').style.display = 'none';
        document.getElementById('Material_legend').style.display = 'none';
        return 'KNN_Summary:kanpur_road_net_condition';
    }
    return 'KNN_Summary:kanpur_road_net';
}
function updateMapLayer(layer, cqlFilter) {
    removeCurrentLayer();
    clearVectorLayers();
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: { 'LAYERS': layer, 'CQL_FILTER': cqlFilter },
            ratio: 1,
            serverType: 'geoserver'
        })
    });
    map.addLayer(currentLayer);
}
function updateTable(layer, cqlFilter) {
    const tableBody = document.getElementById('dataBody_summaryfilter');
    tableBody.innerHTML = '';
    fetch(`${GEOSERVER_BASE_URL}/ows?service=WFS&version=1.0.0&request=GetFeature&typeName=${layer}&outputFormat=application/json&CQL_FILTER=${encodeURIComponent(cqlFilter)}`)
        .then(res => res.json())
        .then(geojson => {
            if (geojson.features.length > 0) {
                geojson.features.forEach(({ properties }) => {
                    tableBody.insertAdjacentHTML('beforeend', `
                        <tr>
                            <td>${properties.gis_id}</td>
                             <td>${properties.road_id}</td>
                            <td>${properties.zone_no || 'N/A'}</td>
                            <td>${properties.zone_name || 'N/A'}</td>
                            <td>${properties.ward_no || 'N/A'}</td>
                            <td>${properties.ward_name || 'N/A'}</td>
                            <td>${properties.ownership || 'N/A'}</td>
                            <td>${properties.category || 'N/A'}</td>
                            <td>${properties.road_name || 'N/A'}</td>
                            <td>${properties.row_meter || 'N/A'}</td>
                            <td>${properties.row_apr || 'N/A'}</td>
                            <td>${properties.carriage_w || 'N/A'}</td>
                            <td>${properties.material || 'N/A'}</td>
                            <td>${properties.length_km?properties.length_km.toFixed(2) : 'N/A'}</td>
                            <td>${properties.condition || 'N/A'}</td>
                            <td>${properties.yoc || 'N/A'}</td>
                            <td>${properties.cus || 'N/A'}</td>
                        </tr>`);
                });
            } else {
                tableBody.innerHTML = '<tr><td colspan="16">No data available</td></tr>';
            }
        })
        .catch(err => console.error('Error fetching WFS data:', err));
}




function Kanpur_Zone_no(column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
    // Define dynamic CQL filter
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    ////  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net',   // Same layer for all filters
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    // Show data table
    // Fetch corresponding data
    fetchKNN_ALLFilteredData(column, value);
}
function Kanpur_Ward_no(column, value) {
    removeCurrentLayer();
   // clearVectorLayers();

    // Enhanced CQL Filter to capture ward_no with mixed values
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debug log

    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net',
                'CQL_FILTER': cqlFilter,
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });

    currentLayer.setZIndex(10);
    KNN_Road_popup();
    map.addLayer(currentLayer);

    // Fetch data with enhanced logic (pass the same CQL filter)
    fetchKNN_ALLFilteredData(column, value);  // Optional: You can enhance this function too if needed
}


function Kanpur_Condition_cat(column, value) {
    removeCurrentLayer();
  ///  clearVectorLayers();
    // Define dynamic CQL filter
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_condition',   // Same layer for all filters
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Condition_legend').style.display = 'block';
  //  
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Material_legend').style.display = 'none';
    document.getElementById('Priority_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    // Fetch corresponding data
    fetchKNN_ALLFilteredData(column, value);
}
function Kanpur_Material_cat(column, value) {
    removeCurrentLayer();
  //  clearVectorLayers();
    // Define dynamic CQL filter
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_mat',  // Same layer for all filters
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Material_legend').style.display = 'block';
    
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('Priority_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
   
    // Fetch corresponding data
    fetchKNN_ALLFilteredData(column, value);
    
}

function Kanpur_Ownership_cat(column, value) {
    removeCurrentLayer();
  //  clearVectorLayers();
    // Define dynamic CQL filter
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS':'KNN_Summary:kanpur_road_net_own',   // Same layer for all filters
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Ownership_legend').style.display = 'block';
    
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('Material_legend').style.display = 'none';
    document.getElementById('Priority_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    // Fetch corresponding data
    fetchKNN_ALLFilteredData(column, value);
}

function Kanpur_CUS_cat(column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
    // Define dynamic CQL filter
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
   // //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_cus',   // Same layer for all filters
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('CUS_legend').style.display = 'block';
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('Material_legend').style.display = 'none';
    document.getElementById('Priority_legend').style.display = 'none';
    
    document.getElementById('RoadCategory_legend').style.display = 'none';
    // Fetch corresponding data
    fetchKNN_ALLFilteredData(column, value);
}

function Kanpur_TypeSub_cat(column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
    // Define dynamic CQL filter
    let cqlFilter = `(${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
   // //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_category',   // Same layer for all filters
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('RoadCategory_legend').style.display = 'block';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('Material_legend').style.display = 'none';
    document.getElementById('Priority_legend').style.display = 'none';
    
    // Fetch corresponding data
    fetchKNN_ALLFilteredData(column, value);
}
// Function to fetch data dynamically based on column and value
function fetchKNN_ALLFilteredData(column, value) {
    fetch(`${BASE_URL}/getData_kanpur?column=${column}&value=${value}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({})
    })
        .then(response => response.json())
        .then(responseData => {
         //   //  console.log("Full API Response:", responseData); // :mag: Debugging
			//  console.log("------------------------------getData---------------------------------");
            if (!responseData || !Array.isArray(responseData.data)) {
                console.error("Invalid API response:", responseData);
                return; // :rotating_light: Prevent function execution if data is not valid
            }
           // appendToSummaryTable(responseData.data);
           Table_Row_and_Layer_highlight(responseData.data);
            document.getElementById('summary-table').style.display = 'none';
            document.getElementById('dataTable_summary').style.display = 'block';
            document.getElementById('tableContainer_summary').style.display = 'block';
        })
        .catch(error => {
            console.error(`Error fetching data for ${column}=${value}:`, error);
        });
       // document.getElementById('live_legend').addEventListener('click', showlegend);
        document.getElementById('Condition_legend').addEventListener('click', showlegend);
        document.getElementById('Material_legend').addEventListener('click', showlegend);
        document.getElementById('Ownership_legend').addEventListener('click', showlegend);
        document.getElementById('CUS_legend').addEventListener('click', showlegend);
        document.getElementById('RoadCategory_legend').addEventListener('click', showlegend);
       
function showlegend() {
       
  //  var legendBtn = document.getElementById('legendBtn');
    legendBtn.style.display = 'block';
    legendBtn.style.bottom = '20%';
    legendBtn.style.left = '1%'; // Example of additional style
    legendBtn.style.Color = 'color'; // Example of additional style
}
}

//--------------------Zonewise new code---------------------------------//
function Kanpur_Zone_Condition(zone_no, column, value) {
    removeCurrentLayer();
  //  clearVectorLayers();

    let validColumns = ["condition","category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }

    // ✅ Smart CQL filter for fields that might have combined values (multi-value columns)
    let cqlFilter = "";

    if (["material", "condition", "category", "ownership","cus", "cus_class"].includes(column)) {
        cqlFilter = `zone_no='${zone_no}' AND (${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    } else {
        cqlFilter = `zone_no='${zone_no}' AND ${column}='${value}'`;
    }

   // //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging

    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_condition',
                'CQL_FILTER': cqlFilter,
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });

    currentLayer.setZIndex(10);
    KNN_Road_popup();
    map.addLayer(currentLayer);

    // Legend display logic
    document.getElementById('Condition_legend').style.display = column === "condition" ? 'block' : 'none';
    document.getElementById('Material_legend').style.display = column === "material" ? 'block' : 'none';
    document.getElementById('Ownership_legend').style.display = column === "ownership" ? 'block' : 'none';
    document.getElementById('CUS_legend').style.display = column === "cus" ? 'none' : 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    // Fetch filtered table data
    fetchKNNFilteredData(zone_no, column, value);
}


function Kanpur_Zone_Material(zone_no, column, value) {
    removeCurrentLayer();
  //  clearVectorLayers();
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership","cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = "";

    if (["material", "condition", "category", "ownership" ,"cus_class","cus"].includes(column)) {
        cqlFilter = `zone_no='${zone_no}' AND (${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    } else {
        cqlFilter = `zone_no='${zone_no}' AND ${column}='${value}'`;
    }
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS':'KNN_Summary:kanpur_road_net_mat',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Material_legend').style.display = 'block';
    
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    // Fetch corresponding data
    fetchKNNFilteredData(zone_no, column, value);
}
function Kanpur_Zone_Ownership(zone_no, column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = "";

    if (["material", "condition", "category", "ownership", "cus_class","cus"].includes(column)) {
        cqlFilter = `zone_no='${zone_no}' AND (${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    } else {
        cqlFilter = `zone_no='${zone_no}' AND ${column}='${value}'`;
    }
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_own',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Ownership_legend').style.display = 'block';
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    fetchKNNFilteredData(zone_no, column, value);
}

function Kanpur_Zone_CUS(zone_no, column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = "";

    if (["material", "condition", "category", "ownership","cus"  ,"cus_class"].includes(column)) {
        cqlFilter = `zone_no='${zone_no}' AND (${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    } else {
        cqlFilter = `zone_no='${zone_no}' AND ${column}='${value}'`;
    }
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_cus',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'block';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    fetchKNNFilteredData(zone_no, column, value);
}

function Kanpur_Zone_TypeSub(zone_no, column, value) {
    removeCurrentLayer();
    clearVectorLayers();
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = "";
    if (["material", "condition", "category", "ownership" ,"cus_class","cus"].includes(column)) {
        cqlFilter = `zone_no='${zone_no}' AND (${column}='${value}' OR ${column} ILIKE '%/${value}' OR ${column} ILIKE '${value}/%' OR ${column} ILIKE '%/${value}/%' OR ${column} ILIKE '${value}')`;
    } else {
        cqlFilter = `zone_no='${zone_no}' AND ${column}='${value}'`;
    }
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_category',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'block';
    fetchKNNFilteredData(zone_no, column, value);
}
// Function to fetch data dynamically based on Zone, Column, and Value
function fetchKNNFilteredData(zone_no, column, value) {
    fetch(`${BASE_URL}/getDataByZoneAndFilter_kanpur?zone_no=${zone_no}&column=${column}&value=${value}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({})
    })
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.json();
        })
        .then(responseData => {
            //  console.log(`Received data for ${zone_no}, ${column}=${value}:`, );
            dataTableBody_summary.innerHTML = ''; // Clear existing table rows
           // appendToSummaryTable(responseData.data);
           Table_Row_and_Layer_highlight(responseData.data);
            document.getElementById('summary-table').style.display = 'none';
            document.getElementById('dataTable_summary').style.display = 'block';
            document.getElementById('tableContainer_summary').style.display = 'block';
        })
        .catch(error => {
            console.error(`Error fetching data for ${zone_no}, ${column}=${value}:`, error);
        });
      //  document.getElementById('live_legend').addEventListener('click', showlegend);
        document.getElementById('RoadCategory_legend').addEventListener('click', showlegend);
        document.getElementById('Condition_legend').addEventListener('click', showlegend);
        document.getElementById('Material_legend').addEventListener('click', showlegend);
        document.getElementById('Ownership_legend').addEventListener('click', showlegend);
function showlegend() {
       
  //  var legendBtn = document.getElementById('legendBtn');
    legendBtn.style.display = 'block';
    legendBtn.style.top = '70%';
    legendBtn.style.left = '1%'; // Example of additional style
    legendBtn.style.Color = 'color'; // Example of additional style
}
}

//---------------------------Wardwise filter new code -----------------------//
/*function Kanpur_Ward_Type(ward_no, column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
   
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = `(ward_no='${ward_no}' OR ward_no ILIKE '%/${ward_no}' OR ward_no ILIKE '${ward_no}/%' OR ward_no ILIKE '%/${ward_no}/%' OR ward_no ILIKE '${ward_no}') AND ${column}='${value}'`;

    //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_type',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    // Showlegend
    document.getElementById('Material_legend').style.display = 'none';
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('cus_class_legend').style.display = 'none';  
    document.getElementById('RoadCategory_legend').style.display = 'block';

    // Fetch corresponding data
    fetchKNNWardFilteredData(ward_no, column, value);
}*/
function Kanpur_Ward_Condition(ward_no, column, value) {
    removeCurrentLayer();
  //  clearVectorLayers();
   
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = `(ward_no='${ward_no}' OR ward_no ILIKE '%/${ward_no}' OR ward_no ILIKE '${ward_no}/%' OR ward_no ILIKE '%/${ward_no}/%' OR ward_no ILIKE '${ward_no}') AND ${column}='${value}'`;

   // //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS':'KNN_Summary:kanpur_road_net_condition', // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'block';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
  
    // Fetch corresponding data
    fetchKNNWardFilteredData(ward_no, column, value);
}
function Kanpur_Ward_Material(ward_no, column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = `(ward_no='${ward_no}' OR ward_no ILIKE '%/${ward_no}' OR ward_no ILIKE '${ward_no}/%' OR ward_no ILIKE '%/${ward_no}/%' OR ward_no ILIKE '${ward_no}') AND ${column}='${value}'`;

  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_mat',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Material_legend').style.display = 'block';
    
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
    
    // Fetch corresponding data
    fetchKNNWardFilteredData(ward_no, column, value);
}

function Kanpur_Ward_Ownership(ward_no, column, value) {
    removeCurrentLayer();
  //  clearVectorLayers();
   
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership", "cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = `(ward_no='${ward_no}' OR ward_no ILIKE '%/${ward_no}' OR ward_no ILIKE '${ward_no}/%' OR ward_no ILIKE '%/${ward_no}/%' OR ward_no ILIKE '${ward_no}') AND ${column}='${value}'`;

  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            crossOrigin: 'anonymous', // ✅ REQUIRED!
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_own',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
        
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Ownership_legend').style.display = 'block';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'none';
   
    // Fetch corresponding data
    fetchKNNWardFilteredData(ward_no, column, value);
}
function Kanpur_Ward_cus(ward_no, column, value) {
    removeCurrentLayer();
   // clearVectorLayers();
   
    // Ensure column is valid to prevent errors
    let validColumns = ["condition", "category", "material", "ownership","cus_class","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = `(ward_no='${ward_no}' OR ward_no ILIKE '%/${ward_no}' OR ward_no ILIKE '${ward_no}/%' OR ward_no ILIKE '%/${ward_no}/%' OR ward_no ILIKE '${ward_no}') AND ${column}='${value}'`;

   // //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_cus',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    // Showlegend
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'block';  
    document.getElementById('RoadCategory_legend').style.display = 'none';

    // Fetch corresponding data
    fetchKNNWardFilteredData(ward_no, column, value);
}
function Kanpur_Ward_TypeSub(ward_no, column, value) {
    removeCurrentLayer();
    clearVectorLayers();
    // Ensure column is valid to prevent errors
    let validColumns = ["condition",  "material", "ownership","cus_class","category","cus"];
    if (!validColumns.includes(column)) {
        console.error(`Invalid column: ${column}`);
        return;
    }
    // Define dynamic CQL filter for Zone + Column + Value
    let cqlFilter = `(ward_no='${ward_no}' OR ward_no ILIKE '%/${ward_no}' OR ward_no ILIKE '${ward_no}/%' OR ward_no ILIKE '%/${ward_no}/%' OR ward_no ILIKE '${ward_no}') AND ${column}='${value}'`;
  //  //  console.log(`Applying CQL_FILTER: ${cqlFilter}`); // Debugging log
    // Create a single WMS layer with CQL filter
    currentLayer = new ol.layer.Image({
        source: new ol.source.ImageWMS({
            url: `${GEOSERVER_BASE_URL}/wms`,
            params: {
                'LAYERS': 'KNN_Summary:kanpur_road_net_category',   // Main layer for filtering
                'CQL_FILTER': cqlFilter, // Apply dynamic filtering
                'TILED': true
            },
            ratio: 1,
            serverType: 'geoserver',
            crossOrigin: "anonymous"
        })
    });
    currentLayer.setZIndex(10); // Ensure it is displayed on top
    KNN_Road_popup();
    map.addLayer(currentLayer);
    // Showlegend
    document.getElementById('Material_legend').style.display = 'none';
    
    document.getElementById('Ownership_legend').style.display = 'none';
    document.getElementById('Condition_legend').style.display = 'none';
    document.getElementById('CUS_legend').style.display = 'none';
    document.getElementById('RoadCategory_legend').style.display = 'block';
    // Fetch corresponding data
    fetchKNNWardFilteredData(ward_no, column, value);
}




// Function to fetch data dynamically based on Zone, Column, and Value
function fetchKNNWardFilteredData(ward_no, column, value) {
    fetch(`${BASE_URL}/getDataByWardAndFilter_kanpur?ward_no=${ward_no}&column=${column}&value=${value}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({})
    })
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.json();
        })
        .then(responseData => {
            //  console.log(`Received data for ${ward_no}, ${column}=${value}:`,);
            dataTableBody_summary.innerHTML = ''; // Clear existing table rows
          //  appendToSummaryTable(responseData.data);
            Table_Row_and_Layer_highlight(responseData.data);
            document.getElementById('summary-table').style.display = 'none';
            document.getElementById('dataTable_summary').style.display = 'block';
            document.getElementById('tableContainer_summary').style.display = 'block';
        })
        .catch(error => {
            console.error(`Error fetching data for ${ward_no}, ${column}=${value}:`, error);
        });
        
}



let currentZoneLayer = null; // Store the current layer

function getZoneBoundary(zoneNo) {
    fetch(`${BASE_URL}/getZoneBoundary?zone_no=${zoneNo}`)
        .then(response => response.json())
        .then(data => {
            if (data.status) {
                const geojson = JSON.parse(data.geometry);
                highlightZoneBoundary(geojson);
            } else {
                console.error("Error:", data.message);
            }
        })
        .catch(error => console.error("Error fetching boundary:", error));
}

function highlightZoneBoundary(geojson) {
    // Remove previous layer if it exists
    // if (currentZoneLayer) {
    //     map.removeLayer(currentZoneLayer);
    // }

    removeCurrentLayer();
    clearVectorLayers();
    const format = new ol.format.GeoJSON();
    const feature = format.readFeature(geojson, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:4326'
    });

    const vectorSource = new ol.source.Vector({
        features: [feature]
    });

    currentZoneLayer = new ol.layer.Vector({ // Store the new layer
        source: vectorSource,
        style: new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: 'yellowgreen',
                width: 4
            }),
            // fill: new ol.style.Fill({
            //     color: 'rgba(255, 0, 0, 0.2)'
            // })
        })
    });

    map.addLayer(currentZoneLayer);

    // Zoom to the feature
    const extent = vectorSource.getExtent();
    map.getView().fit(extent, { duration: 1000, padding: [50, 50, 50, 50] });
}

//------------------------------------------------ Ward Boundary --------------------------------------------------------

function getwardBoundary(wardNo) {
    fetch(`${BASE_URL}/getWardBoundary?ward_no=${wardNo}`)
        .then(response => response.json())
        .then(data => {
            if (data.status) {
                const geojson = JSON.parse(data.geometry);
                highlightZoneBoundary(geojson);
            } else {
                console.error("Error:", data.message);
            }
        })
        .catch(error => console.error("Error fetching boundary:", error));
}



// -------------------------------------------------------Selected roads--------------------------------------------
let allFetchedData = [];  // Stores all fetched data for filtering
let vectorLayer_Roads = null;  // Declare globally for reuse
function renderRoadsOnMap(roadsData) {
    const format = new ol.format.WKT();
    const features = [];
    featureToRowMap.clear();  // Ensure previous mappings are cleared
    roadsData.forEach((item, index) => {
        const wkt = item.geom_wkt;
        if (wkt && wkt.startsWith("MULTILINESTRING")) {
            try {
                const feature = format.readFeature(wkt, {
                    dataProjection: 'EPSG:4326',
                    featureProjection: map.getView().getProjection()
                });
                feature.setProperties(item);
                // Explicitly set a unique featureId to align with table rows
                const featureId = `feature-${index}-${item.gis_id}`;
                feature.setId(featureId);
                features.push(feature);
                // Populate featureToRowMap with a clear reference to table rows
                const tableRows = document.querySelectorAll('#dataBody_Road_Age tr');
                tableRows.forEach(row => {
                    const rowGisId = row.cells[0].textContent.trim();
                    if (rowGisId === (item.gis_id || '').toString()) {
                        featureToRowMap.set(featureId, row);
                    }
                });
            } catch (e) {
                console.warn("WKT parse error:", e, wkt);
            }
        }
    });
    if (features.length === 0) {
        //  console.log("No valid road geometries found. Check geom_wkt values");
        return;
    }
    const vectorSource = new ol.source.Vector({ features });
    if (vectorLayer_Roads) {
        map.removeLayer(vectorLayer_Roads);
    }
    vectorLayer_Roads = new ol.layer.Vector({
        source: vectorSource,
        // style: new ol.style.Style({
        //     stroke: new ol.style.Stroke({
        //         color: '#FF0000',
        //         width: 3
        //     })
        // })
         style: function (feature) {
        // :white_check_mark: Dynamically assign style
        const isSelected = feature.get('selected') === true;
        return new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: isSelected ? '#39FF14' : '#FF0000', // green if selected, else red
                width: 4
            })
        });
      }
    });
    map.addLayer(vectorLayer_Roads);
    const extent = vectorSource.getExtent();
    //  console.log("Extent:", extent);
    if (extent && extent[0] !== Infinity) {
        map.getView().fit(extent, {
            padding: [20, 20, 20, 20],
            duration: 1000
        });
    } else {
        alert("Invalid extent, unable to zoom into features.");
    }
}
// Event listeners for tab switching
document.getElementById('tab1').addEventListener('click', function() {
    removeCurrentLayer();
    currentWardLayers.forEach(layer => map.removeLayer(layer));
   // document.getElementById('tableContainer').style.display = 'none';
     document.getElementById('tableContainer_summary').style.display = 'none';
    document.getElementById('tableContainer_Road_Age').style.display='block';
    document.getElementById('myTabContent').style.display = 'block';
    fetchRoadsGreaterThan5();
});
document.getElementById('tab2').addEventListener('click', function() {
    removeCurrentLayer();
    currentWardLayers.forEach(layer => map.removeLayer(layer));
   //  document.getElementById('tableContainer').style.display = 'none';
     document.getElementById('tableContainer_summary').style.display = 'none';
    document.getElementById('tableContainer_Road_Age').style.display = 'block';
    document.getElementById('myTabContent').style.display = 'block';
    fetchRoadsBetween1And5();
});
document.getElementById('tab3').addEventListener('click', function() {
      document.getElementById('tableContainer_Road_Age').style.display = 'block';
    // fetchRoadsLessThan1();
    alert("No data available.")
});
// document.getElementById('tab4').addEventListener('click', function() {
//     removeCurrentLayer();
//     currentWardLayers.forEach(layer => map.removeLayer(layer));
//      document.getElementById('tableContainer').style.display = 'none';
//      document.getElementById('tableContainer_summary').style.display = 'none';
//     document.getElementById('tableContainer_Road_Age').style.display = 'block';
//     fetchRoadsAllYears();
// });
// Event listener for checkbox changes to trigger filtering
document.querySelectorAll('input[type="checkbox"]').forEach(checkbox => {
    checkbox.addEventListener('change', function() {
        filterRoads();  // Re-filter roads when any checkbox is checked/unchecked
    });
});
// document.querySelectorAll('input[type="checkbox"]').forEach(checkbox => {
//     checkbox.addEventListener('change', function () {
//         const category = this.value;  // e.g., 'hospital', 'bank', etc.
//         if (this.checked) {
//              filterRoads(category);
//         } else {
//             // removeCurrentLayer();
//             clearVectorLayers();
//         }
//     });
// });
function filterRoads() {
    const selectedConditions = [];
    const selectedAmenities = [];
    let selectedMainRoad = false;
    // Main Road (checked)
    if (document.getElementById('mainRoad1').checked || document.getElementById('mainRoad2').checked
    // || document.getElementById('mainRoad4').checked
    ) {
        selectedMainRoad = true;
    }
    // Conditions
    if (document.getElementById('poor1').checked || document.getElementById('poor2').checked
    // || document.getElementById('poor4').checked
    ) {
        selectedConditions.push('Poor');
    }
    if (document.getElementById('moderate1').checked || document.getElementById('moderate2').checked
    // || document.getElementById('moderate4').checked
) {
        selectedConditions.push('Moderate');
    }
    // Amenities
    if (document.getElementById('hospital1').checked || document.getElementById('hospital2').checked
    // || document.getElementById('hospital4').checked
    ) {
        selectedAmenities.push('hospital');
    }
    if (document.getElementById('Education1').checked || document.getElementById('Education2').checked
    // || document.getElementById('Education4').checked
    ) {
        selectedAmenities.push('education');
    }
    if (document.getElementById('bank1').checked || document.getElementById('bank2').checked
    // || document.getElementById('bank4').checked
) {
        selectedAmenities.push('bank');
    }
    // Filter the data
    const filteredRoads = allFetchedData.filter(road => {
        const conditionMatch = selectedConditions.length === 0 || selectedConditions.includes(road.condition);
        const amenityMatch = selectedAmenities.every(amenity => {
            switch (amenity) {
                case 'hospital': return road.hospital === 'yes';
                case 'education': return road.educationa === 'yes';
                case 'bank': return road.bank_atm === 'yes';
                default: return true;
            }
        });
        const mainRoadMatch = !selectedMainRoad || (road.category === 'Subarterial' || road.category === 'Arterial');
        return conditionMatch && amenityMatch && mainRoadMatch;
    });
    // :no_entry_sign: If no data found, clear layer and table
    if (filteredRoads.length === 0) {
        console.warn("No roads matched the selected filters.");
        // Clear map layer
        vectorLayer_Roads.getSource().clear();
        // Clear table
        populateTableWithData([]);
        return;  // Stop here
    }
    // :white_check_mark: Data found — proceed to render
    populateTableWithData(filteredRoads);
    renderRoadsOnMap(filteredRoads);
    applyColorBasedOnSelection(filteredRoads);
}
function applyColorBasedOnSelection(filteredRoads) {
    if (!filteredRoads || filteredRoads.length === 0) {
        //  console.log("No filtered roads available. Skipping color styling.");
        return;  // :no_entry: Stop early if no data
    }
    const features = vectorLayer_Roads.getSource().getFeatures();
    // Apply color only to roads from filtered data
    features.forEach(feature => {
        const road = feature.getProperties();
        let strokeColor = '#FF0000'; // Default
        // Color based on actual data presence
        if ((document.getElementById('poor1').checked || document.getElementById('poor2').checked || document.getElementById('poor4').checked) && road.condition === 'Poor') {
            strokeColor = '#FF0000';
        } else if ((document.getElementById('moderate1').checked || document.getElementById('moderate2').checked || document.getElementById('moderate4').checked) && road.condition === 'Moderate') {
            strokeColor = '#FFFF00';
        } else if ((document.getElementById('mainRoad1').checked || document.getElementById('mainRoad2').checked || document.getElementById('mainRoad4').checked) &&
                   (road.category === 'Subarterial' || road.category === 'Arterial')) {
            strokeColor = '#FFA500';
        } else if ((document.getElementById('hospital1').checked || document.getElementById('hospital2').checked || document.getElementById('hospital4').checked) && road.hospital === 'yes') {
            strokeColor = '#00FFFF';
        } else if ((document.getElementById('Education1').checked || document.getElementById('Education2').checked || document.getElementById('Education4').checked) && road.educationa === 'yes') {
            strokeColor = '#800080';
        } else if ((document.getElementById('bank1').checked || document.getElementById('bank2').checked || document.getElementById('bank4').checked) && road.bank_atm === 'yes') {
            strokeColor = '#A52A2A';
        }
        // Set style
        feature.setStyle(new ol.style.Style({
            stroke: new ol.style.Stroke({
                color: strokeColor,
                width: 2
            })
        }));
    });
}
// ---------------------------------------- for zones and wards ----------------------------------------------
let selectedZoneNo2 = null;  // New variable for second dropdown zone
let selectedWard2 = null;
document.addEventListener("DOMContentLoaded", function() {
    // Populate the specific zone dropdown (#select-zone)
    fetchZones('select-zone');  // Pass the ID of the custom dropdown
});
// Event listener for zone dropdown change
document.getElementById('select-zone').addEventListener('change', (e) => {
    const selectedZoneNo2 = e.target.value;
   const zoneNo = e.target.value;    // :heavy_check_mark: always exists
    if (selectedZoneNo2 || zoneNo) {
        getZoneBoundary(zoneNo);
       fetchWardsForZone(selectedZoneNo2, 'select-ward');
        updateMapLayer(selectedZoneNo2);
    }
});
let currentWardLayers = [];  // Array to track current ward layers
// Function to remove current ward layers
// function removeWardLayers() {
//     currentWardLayers.forEach(layer => {
//         map.removeLayer(layer);
//     });
//     currentWardLayers = [];
// }
document.getElementById('select-ward').addEventListener('change', (event) => {
    const selectedWard2 = event.target.value;
    const selectedZoneNo2 = document.getElementById('select-zone').value;
   // //  console.log("Selected Ward No:", selectedWard2);
    if (!selectedZoneNo2 || !selectedWard2) {
        console.warn("Both Zone and Ward must be selected.");
        return;
    }
    removeCurrentLayer();
    clearVectorLayers();
    // Remove all previously added ward layers
    currentWardLayers.forEach(layer => map.removeLayer(layer));
    currentWardLayers = [];
    updateWardLayer(selectedZoneNo2, selectedWard2);
});
function updateWardLayer(zoneNo, wardNo) {
  //  //  console.log(`Fetching roads for Zone No: ${zoneNo}, Ward No: ${wardNo}`);
    fetch(`${BASE_URL}/getRoadsForWard?zone_no=${zoneNo}&ward_no=${wardNo}`)
        .then(response => {
            if (!response.ok) {
                throw new Error(`Error fetching ward roads: ${response.statusText}`);
            }
            return response.json();
        })
        .then(data => {
            if (data && data.data && Array.isArray(data.data)) {
              //  //  console.log('Fetched roads data:', data);
                const features = data.data
                    .filter(road => road.geom_wkt)
                    .map(road => new ol.Feature({
                        geometry: new ol.format.WKT().readGeometry(road.geom_wkt),
                        road_name: road.road_name,
                        road_id: road.road_id,
                        category: road.category,
                        condition: road.condition
                    }));
                const vectorSource = new ol.source.Vector({ features });
                const vectorLayerRoads = new ol.layer.Vector({
                    source: vectorSource,
                    style: new ol.style.Style({
                        stroke: new ol.style.Stroke({
                            color: '#00FF00',
                            width: 2
                        }),
                        fill: new ol.style.Fill({
                            color: 'rgba(0, 255, 0, 0.1)'
                        })
                    })
                });
                map.addLayer(vectorLayerRoads);
                // Track the newly added layer
                currentWardLayers.push(vectorLayerRoads);
                const extent = vectorSource.getExtent();
                if (extent && extent[0] !== Infinity) {
                    map.getView().fit(extent, {
                        padding: [20, 20, 20, 20],
                        duration: 1000
                    });
                } else {
                    console.warn(":warning: Invalid or empty extent for ward roads.");
                }
            } else {
                console.error('Invalid data structure:', data);
            }
        })
        .catch(error => {
            console.error('Error fetching ward roads:', error);
        });
}
function fetchRoadsGreaterThan5() {
    const mainRoadOnly = document.getElementById('mainRoad1').checked || document.getElementById('mainRoad2').checked ;
    let selectedZoneNo2 = document.getElementById('select-zone')?.value;
    if (!selectedZoneNo2) {
        alert("Please select a zone before fetching roads.");
        return;
    }
    let selectedWard2 = document.getElementById('select-ward')?.value;
    if (!selectedWard2) {
        alert("Please select a ward before fetching roads.");
        return;
    }
    // Construct API URL with zoneNo
    let apiUrl = `${BASE_URL}/filter-roads-greater-than-5?mainRoadOnly=${mainRoadOnly}&zoneNo=${selectedZoneNo2}`;
     if (selectedWard2) {
        apiUrl += `&wardNo=${selectedWard2}`;  // Add wardNo to the API URL if ward is selected
    }
    fetch(apiUrl)
        .then(response => response.json())
        .then(data => {
          //  //  console.log('Fetched data:', data);
            if (data && Array.isArray(data.data)) {
                allFetchedData = data.data;
                renderRoadsOnMap(data.data);
                populateTableWithData(data.data);
            } else {
                console.error('Invalid data structure:', data);
            }
        })
        .catch(error => {
            console.error('Error fetching data from API:', error);
        });
}
function fetchRoadsBetween1And5() {
    const mainRoadOnly = document.getElementById('mainRoad1').checked || document.getElementById('mainRoad2').checked;
    // Get selected zone number from dropdown
    let selectedZoneNo2 = document.getElementById('select-zone')?.value;
    if (!selectedZoneNo2) {
        alert("Please select a zone before fetching roads.");
        return;
    }
    let selectedWard2 = document.getElementById('select-ward')?.value;
      if (!selectedWard2) {
        alert("Please select a ward before fetching roads.");
        return;
    }
    // Construct API URL with zoneNo parameter
    let apiUrl = `${BASE_URL}/filter-roads-between-1-and-5?mainRoadOnly=${mainRoadOnly}&zoneNo=${selectedZoneNo2}`;
       if (selectedWard2) {
        apiUrl += `&wardNo=${selectedWard2}`;  // Add wardNo to the API URL if ward is selected
    }
    fetch(apiUrl)
        .then(response => response.json())
        .then(data => {
          //  //  console.log('Fetched data:', data);
            if (data && Array.isArray(data.data)) {
                allFetchedData = data.data;
                renderRoadsOnMap(data.data);
                populateTableWithData(data.data);
            } else {
                console.error('Invalid data structure:', data);
            }
        })
        .catch(error => {
            console.error('Error fetching data from API:', error);
        });
}
// function fetchRoadsAllYears() {
//     const mainRoadOnly = document.getElementById('mainRoad1').checked || document.getElementById('mainRoad2').checked || document.getElementById('mainRoad4').checked;
//     // Get selected zone number from dropdown
//     let selectedZoneNo2 = document.getElementById('select-zone')?.value;
//     if (!selectedZoneNo2) {
//         alert("Please select a zone before fetching roads.");
//         return;
//     }
//     let selectedWard2 = document.getElementById('select-ward')?.value;
//       if (!selectedWard2) {
//         alert("Please select a ward before fetching roads.");
//         return;
//     }
//     // Construct API URL with zoneNo parameter
//     let apiUrl = `${BASE_URL}/filter-roads-All-Years?mainRoadOnly=${mainRoadOnly}&zoneNo=${selectedZoneNo2}`;
//        if (selectedWard2) {
//         apiUrl += `&wardNo=${selectedWard2}`;  // Add wardNo to the API URL if ward is selected
//     }
//     fetch(apiUrl)
//         .then(response => response.json())
//         .then(data => {
//             //  console.log('Fetched data:', data);
//             if (data && Array.isArray(data.data)) {
//                 allFetchedData = data.data;
//                 renderRoadsOnMap(data.data);
//                 populateTableWithData(data.data);
//             } else {
//                 console.error('Invalid data structure:', data);
//             }
//         })
//         .catch(error => {
//             console.error('Error fetching data from API:', error);
//         });
// }
function populateTableWithData(data) {
    const tableBody = document.querySelector('#dataBody_Road_Age');
    tableBody.innerHTML = '';
    if (data.length === 0) {
        const emptyRow = document.createElement('tr');
        emptyRow.innerHTML = '<td colspan="18">No data available</td>';
        tableBody.appendChild(emptyRow);
        return;
    }
    featureToRowMap.clear(); // Clear previous feature-row mapping
    data.forEach((item, index) => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${item.gid || 'N/A'}</td>
            <td>${item.road_id || 'N/A'}</td>
            <td>${item.zone_no || 'N/A'}</td>
            <td>${item.zone_name || 'N/A'}</td>
            <td>${item.ward_no || 'N/A'}</td>
            <td>${item.ward_name || 'N/A'}</td>
            <td>${item.ownership || 'N/A'}</td>
            <td>${item.category || 'N/A'}</td>
            <td>${item.road_name || 'N/A'}</td>
            <td>${item.row_meter || 'N/A'}</td>
            <td>${item.carriage_w || 'N/A'}</td>
            <td>${item.material || 'N/A'}</td>
            <td>${item.condition || 'N/A'}</td>
            <td>${item.yoc || 'N/A'}</td>
            <td>${item.cus || 'N/A'}</td>
            <td>${item.educationa || 'N/A'}</td>
            <td>${item.hospital || 'N/A'}</td>
            <td>${item.bank_atm || 'N/A'}</td>
        `;
        const featureId = `feature-${index}-${item.gis_id}`;
        if(item.geomWKT || item.geom_wkt){
        // if (item.geom_wkt) { // :white_check_mark: Corrected property name
            const format = new ol.format.WKT();
            const feature = format.readFeature(item.geom_wkt, { // :white_check_mark: Corrected property name
                dataProjection: 'EPSG:4326',
                featureProjection: map.getView().getProjection()
            });
            feature.setId(featureId);
            featureToRowMap.set(featureId, row);
        } else {
            console.warn('geom_wkt missing for feature:', item);
        }
        row.addEventListener('click', () => {
            if (item.geom_wkt) { // :white_check_mark: Corrected property name
                zoomToRoadFeature(item.geom_wkt); // :white_check_mark: Corrected property name
                highlightAndScrollToRow(row);
            } else {
                console.warn('geom_wkt missing for zoom feature:', item);
            }
        });
        tableBody.appendChild(row);
    });
}
function closeRoadDialog() {
    document.getElementById("roadDialog").style.display = 'none';
}
let lastSelectedFeature = null;
let selectedRoadFeatures = [];
const selectedRoadStyle = new ol.style.Style({
    stroke: new ol.style.Stroke({
        color: 'green', // :white_check_mark: You can use other colors like '#00FF00'
        width: 6
    })
});

function onRoadActionClick() {
    if (!lastSelectedFeature) {
        alert("No road selected.");
        return;
    }
    const props = lastSelectedFeature.getProperties();
    const roadId = props.road_id || props.gis_id || props.gid;
    //  console.log("Selected Road Props:", props);
   // //  console.log("Sending roadId to backend:", roadId);
    selectedRoadFeatures.push(props);
    lastSelectedFeature.set('selected', true);
    lastSelectedFeature.changed();
    // fetch(`${BASE_URL}/confirmSelection?roadId=` + encodeURIComponent(roadId), {
    //     method: 'POST'
    // })
    fetch(`${BASE_URL}/confirmSelection`, {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json'
    },
    body: JSON.stringify({ roadId })
    })
    .then(res => {
        if (!res.ok) {
            throw new Error("HTTP error " + res.status);
        }
        return res.json();
    })
    .then(data => {
      //  //  console.log("Road confirmed:", data);
        if (data.alreadyConfirmed) {
            alert(`:warning: Road ID ${roadId} is already selected.`);
        } else {
            alert(`:white_check_mark: Road ID ${roadId} confirmed successfully!`);
        }
    })
    .catch(err => {
        console.error("Failed to confirm road:", err);
        alert(":x: Error confirming road. See console for details.");
    });
    closeRoadDialog();
}
function downloadSelectedRoadsAsCSV() {
    // if (selectedRoadFeatures.length === 0) {
    //     alert("No roads selected yet.");
    //     return;
    // }
    // :white_check_mark: Define only the columns you want
    const desiredKeys = ['gis_id','road_id','zone_no','zone_name', 'ward_no', 'ward_name','road_name','ownership','row_meter','carriage_m','type',
        'category','condition','year_of_co', 'cus','hospital', 'bank_atm','educationa', 'confirmed_at'];
    const csvRows = [];
    // Header row
    csvRows.push(desiredKeys.join(','));
    // Data rows
    selectedRoadFeatures.forEach(item => {
        const row = desiredKeys.map(k => `"${item[k] ?? ''}"`).join(',');
        csvRows.push(row);
    });
    const csvContent = csvRows.join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = `selected_roads_${Date.now()}.csv`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}
let confirmedRoadsLayer = null;
function showSelectedRoadsLayer() {
    clearVectorLayers();
    // Remove old layer if exists
    if (confirmedRoadsLayer) {
        map.removeLayer(confirmedRoadsLayer);
    }
 document.getElementById('tableContainer_Road_Age').style.display = 'block';
    fetch(`${BASE_URL}/confirmed-roads`)  // :repeat: Adjust if you use /api prefix
    .then(res => res.json())
   .then(data => {
  //  //  console.log(":white_check_mark: API response:", data);
    if (!Array.isArray(data)) {
        console.error(":x: Expected an array but got:", typeof data, data);
        alert("Error: Server did not return a list of roads.");
        return;
    }
         populateTableWithData(data);
        selectedRoadFeatures = data;  // :white_check_mark: This stores confirmed roads for CSV download
        const format = new ol.format.WKT();
        const features = [];
        data.forEach((item, idx) => {
          //  //  console.log(`[${idx}] WKT:`, item.geomWkt);  // :white_check_mark: check WKT
            if (item.geomWkt && item.geomWkt.startsWith("MULTILINESTRING")) {
                try {
                    const feature = format.readFeature(item.geomWkt, {
                        dataProjection: 'EPSG:4326',
                        featureProjection: map.getView().getProjection()
                    });
                    feature.setProperties(item);
                    features.push(feature);
                } catch (e) {
                    console.warn("Error parsing geometry:", e);
                }
            }
        });
        if (!features.length) {
            console.warn(":warning: No features created from confirmed roads.");
            return;
        }
        const source = new ol.source.Vector({ features });
        if (confirmedRoadsLayer) {
            map.removeLayer(confirmedRoadsLayer);
        }
        confirmedRoadsLayer = new ol.layer.Vector({
            source,
           style: function (feature) {
                return new ol.style.Style({
                    stroke: new ol.style.Stroke({
                        color: '#00FF00',
                        width: 4
                    }),
                    text: new ol.style.Text({
                        text: feature.get('road_id')?.toString() || '',  // :large_green_circle: show gis_id
                        font: '14px Calibri,sans-serif',
                        fill: new ol.style.Fill({ color: '#000000' }),
                        stroke: new ol.style.Stroke({ color: '#FFFFFF', width: 2 }),
                        overflow: true,
                        placement: 'line' // optional: try 'point' if not working well on lines
                    })
                });
            }
        });
        map.addLayer(confirmedRoadsLayer);
        // :white_check_mark: Try zooming to extent
        const extent = source.getExtent();
      //  //  console.log("Extent of confirmed roads:", extent);
        if (extent && extent[0] !== Infinity) {
            map.getView().fit(extent, {
                padding: [20, 20, 20, 20],
                duration: 1000
            });
        } else {
            alert(":warning: No valid extent found for confirmed roads.");
        }
    })
    .catch(err => {
        console.error("Failed to fetch confirmed roads:", err);
    });
    document.getElementById('downloadRoadsBtn').style.display = 'block';
  //  document.getElementById('downloadLabel').style.display = 'block';
}


function showSelectedRoadsLayer1() {
    alert("Data not available");
}

//--------------------- download and excel ------------ //
const downloadBtn = document.getElementById("downloadBtn");
const downloadMenu = document.getElementById("downloadMenu");

downloadBtn.addEventListener("click", (e) => {
  e.stopPropagation();
  downloadMenu.classList.toggle("hidden");
});

// close menu if clicked outside
document.addEventListener("click", () => {
  downloadMenu.classList.add("hidden");
});

downloadMenu.addEventListener("click", (e) => {
  const type = e.target.getAttribute("data-type");
  if (!type) return;

  downloadMenu.classList.add("hidden");

  const table = document.getElementById("dataTable_summary");

  if (type !== "print") {
    if (!table || table.rows.length === 0) {
      alert("No data in table. Please apply a filter first.");
      return;
    }
  }

  const stamp = Date.now();

  switch (type) {
    case "excel":
      downloadTableAsExcel(table, `Filtered_Table_${stamp}.xlsx`);
      break;

    case "pdf":
      downloadTableAsPDF(table, stamp);
      break;

   case "kml":
  const kmlText = downloadTableAsKML(table, stamp);
  if (kmlText) {
    openKMLInGoogleEarth(kmlText);
  }
  break;

   
  case "print": {
    document.body.classList.add("print-mode");

    const view = map.getView();

    // ---- SAVE ORIGINAL STATE ----
    const originalCenter = view.getCenter().slice();
    const originalResolution = view.getResolution();

    setTimeout(() => {
      // ---- FORCE MAP RESIZE ----
      map.updateSize();

      // ---- PRINT-ONLY ADJUSTMENT ----
      const pixelShift = 500;          // tune once (300–500 typical)
      const zoomFactor = 1.2;

      const shiftInMapUnits = pixelShift * originalResolution;

      view.setCenter([
        originalCenter[0] + shiftInMapUnits, // X shift only
        originalCenter[1]
      ]);

      view.setResolution(originalResolution * zoomFactor);

    }, 100);

    // ---- PRINT AFTER VIEW IS STABLE ----
    setTimeout(() => {
      window.print();
    }, 1000);

    // ---- RESTORE MAP AFTER PRINT ----
    setTimeout(() => {
      view.setCenter(originalCenter);
      view.setResolution(originalResolution);

      document.body.classList.remove("print-mode");
      map.updateSize();
    }, 1200);

    break;
  }

}
});
function cloneTableWithoutGeom(table) {
  const clone = table.cloneNode(true);

  const headers = Array.from(clone.querySelectorAll("thead th"))
    .map(th => th.innerText.trim().toLowerCase());

  const geomIndex = headers.indexOf("geom");
  if (geomIndex === -1) return clone;

  // remove header
  clone.querySelectorAll("thead tr").forEach(tr => {
    tr.deleteCell(geomIndex);
  });

  // remove body cells
  clone.querySelectorAll("tbody tr").forEach(tr => {
    tr.deleteCell(geomIndex);
  });

  return clone;
}

//===================Excel===================

function downloadTableAsExcel(table, filename) {
  const cleanTable = cloneTableWithoutGeom(table);

  const wb = XLSX.utils.book_new();
  const ws = XLSX.utils.table_to_sheet(cleanTable);
  XLSX.utils.book_append_sheet(wb, ws, "FilteredData");
  XLSX.writeFile(wb, filename);
}



// ================= KML =================
function downloadTableAsKML(table, stamp) {

  const headers = Array.from(table.querySelectorAll("thead th"))
    .map(th => th.innerText.trim());

  const geomIndex = headers.findIndex(h => h.toLowerCase() === "geom");
  if (geomIndex === -1) {
    alert("GEOM column not found");
    return null;
  }

  let kml = `<?xml version="1.0" encoding="UTF-8"?>\n`;
  kml += `<kml xmlns="http://www.opengis.net/kml/2.2">\n<Document>\n`;

  kml += `<Schema name="table_schema" id="table_schema">\n`;
  kml += `<SimpleField name="condition" type="string"/>\n`;
  kml += `<SimpleField name="material" type="string"/>\n`;
  kml += `<SimpleField name="ownership" type="string"/>\n`;
  kml += `<SimpleField name="cus" type="string"/>\n`;
  kml += `</Schema>\n`;

  const rows = table.querySelectorAll("tbody tr");

  rows.forEach((tr, i) => {
    const geomText = tr.children[geomIndex].innerText.trim();
    if (!geomText.startsWith("MULTILINESTRING")) return;

    const coordText = geomText
      .replace("MULTILINESTRING", "")
      .replace(/[()]/g, "")
      .split(",");

    const coordinates = coordText.map(c => {
      const [lon, lat] = c.trim().split(" ");
      return `${lon},${lat},0`;
    }).join(" ");

    kml += `<Placemark>\n`;
    kml += `<name>Feature ${i + 1}</name>\n`;

    kml += `<ExtendedData>\n<SchemaData schemaUrl="#table_schema">\n`;
    kml += `<SimpleData name="condition"> </SimpleData>\n`; // space required
    kml += `<SimpleData name="material"></SimpleData>\n`;
    kml += `<SimpleData name="ownership"></SimpleData>\n`;
    kml += `<SimpleData name="cus"></SimpleData>\n`;
    kml += `</SchemaData>\n</ExtendedData>\n`;

    kml += `<LineString>\n<tessellate>1</tessellate>\n`;
    kml += `<coordinates>${coordinates}</coordinates>\n`;
    kml += `</LineString>\n`;
    kml += `</Placemark>\n`;
  });

  kml += `</Document>\n</kml>`;

  // 🔑 RETURN the KML
  return kml;
}

// function openKMLInGoogleEarth(kmlText) {
//   const blob = new Blob([kmlText], {
//     type: "application/vnd.google-earth.kml+xml"
//   });

//   const url = URL.createObjectURL(blob);

//   window.open("https://earth.google.com/web/", "_blank");

//   setTimeout(() => {
//     window.open(url, "_blank");
//   }, 3000);
// }

function openKMLInGoogleEarth(kmlText) {
  const blob = new Blob([kmlText], {
    type: "application/vnd.google-earth.kml+xml"
  });

  const url = URL.createObjectURL(blob);

  // 🔹 FORCE DOWNLOAD
  const a = document.createElement("a");
  a.href = url;
  a.download = `roads_${Date.now()}.kml`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);

  // 🔹 OPEN GOOGLE EARTH WEB
  window.open("https://earth.google.com/web/", "_blank");

  // cleanup
  setTimeout(() => URL.revokeObjectURL(url), 5000);
}

//=================PDF===================

function downloadTableAsPDF(table, stamp) {
	const jsPDF = window.jspdf?.jsPDF || window.jsPDF;

	if (!jsPDF) {
	  alert("jsPDF library not loaded");
	  return;
	}





  const pdf = new jsPDF("l", "mm", "a4");
  pdf.text("Filtered Table Data", 14, 15);

  // ---- get headers & find GEOM index ----
  const headerCells = Array.from(table.querySelectorAll("thead th"));
  const headers = headerCells.map(th => th.innerText.trim());

  const geomIndex = headers.findIndex(h => h.toLowerCase() === "geom");

  // ---- remove GEOM from headers ----
  const cleanHeaders =
    geomIndex === -1
      ? headers
      : headers.filter((_, i) => i !== geomIndex);

  // ---- build body without GEOM column ----
  const body = Array.from(table.querySelectorAll("tbody tr")).map(tr =>
    Array.from(tr.querySelectorAll("td"))
      .filter((_, i) => i !== geomIndex)
      .map(td => td.innerText.trim())
  );

  pdf.autoTable({
    head: [cleanHeaders],
    body: body,
    startY: 20,
    styles: { fontSize: 7 },
    theme: "grid"
  });

  pdf.save(`Filtered_Table_${stamp}.pdf`);
}




document.querySelector('.back-icon').addEventListener('click', function() {
    window.history.back();
});




