import type { Earthquake } from '../types/Earthquake';

interface EarthquakeTableProps {
    earthquakes: Earthquake[];
    onDelete: (usgsId: string) => void;
}

function EarthquakeTable({ earthquakes, onDelete }: EarthquakeTableProps) {
    const formatTime = (epochMillis: number | null): string => {
        if (!epochMillis) return '-';
        return new Date(epochMillis).toLocaleString();
    };

    if (!earthquakes || earthquakes.length === 0) {
        return <p className="empty-message">No earthquake data to display.</p>;
    }

    return (
        <table className="earthquake-table">
            <thead>
            <tr>
                <th>Magnitude</th>
                <th>Type</th>
                <th>Place</th>
                <th>Title</th>
                <th>Time</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            {earthquakes.map((eq) => (
                <tr key={eq.usgsId}>
                    <td>{eq.magnitude?.toFixed(1)}</td>
                    <td>{eq.magType}</td>
                    <td>{eq.place}</td>
                    <td>{eq.title}</td>
                    <td>{formatTime(eq.eventTime)}</td>
                    <td>
                        <button className="delete-btn" onClick={() => onDelete(eq.usgsId)}>
                            Delete
                        </button>
                    </td>
                </tr>
            ))}
            </tbody>
        </table>
    );
}

export default EarthquakeTable;