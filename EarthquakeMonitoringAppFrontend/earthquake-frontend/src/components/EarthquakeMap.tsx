import { MapContainer, TileLayer, CircleMarker, Popup } from 'react-leaflet';
import type { Earthquake } from '../types/Earthquake';
import type { LatLngExpression } from 'leaflet';

interface EarthquakeMapProps {
    earthquakes: Earthquake[];
}

function EarthquakeMap({ earthquakes }: EarthquakeMapProps) {
    const validPoints = earthquakes.filter(
        (eq) => eq.latitude != null && eq.longitude != null
    );

    const center: LatLngExpression = validPoints.length > 0
        ? [validPoints[0].latitude as number, validPoints[0].longitude as number]
        : [20, 0];

    const getColor = (mag: number | null): string => {
        if (mag == null) return 'gray';
        if (mag >= 5) return 'red';
        if (mag >= 3) return 'orange';
        return 'gold';
    };

    return (
        <MapContainer center={center} zoom={2} style={{ height: '400px', width: '100%' }}>
            <TileLayer
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                attribution="&copy; OpenStreetMap contributors"
            />
            {validPoints.map((eq) => (
                <CircleMarker
                    key={eq.usgsId}
                    center={[eq.latitude as number, eq.longitude as number]}
                    radius={5 + (eq.magnitude || 0) * 2}
                    pathOptions={{ color: getColor(eq.magnitude), fillOpacity: 0.6 }}
                >
                    <Popup>
                        <strong>{eq.title}</strong><br />
                        Magnitude: {eq.magnitude?.toFixed(1)}<br />
                        Place: {eq.place}
                    </Popup>
                </CircleMarker>
            ))}
        </MapContainer>
    );
}

export default EarthquakeMap;